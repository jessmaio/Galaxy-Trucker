package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.controller.spaceshipvisitors.CannonVisitor;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.ComponentVisitor;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.ShieldVisitor;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.components.Cannon;
import it.polimi.ingsw.psp52.model.components.Component;
import it.polimi.ingsw.psp52.model.components.Shield;
import it.polimi.ingsw.psp52.model.resources.Battery;
import it.polimi.ingsw.psp52.model.resources.Crew;
import it.polimi.ingsw.psp52.model.resources.CrewType;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import it.polimi.ingsw.psp52.view.messages.dto.ComponentChoice;
import it.polimi.ingsw.psp52.view.messages.dto.ResourceTransaction;
import it.polimi.ingsw.psp52.view.server.VirtualView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class PiratesCard extends Card {

    private final int flightDays;
    private final int requiredFirepower;
    private final int credits;
    private final List<IncomingFire> incomingFire;
    private int shotsFired;

    private transient final List<Cannon> cannonsToActivate = new ArrayList<>();
    private transient final List<Shield> shieldsToActivate = new ArrayList<>();

    public PiratesCard(String icon, GameLevel level, int flightDays, int requiredFirepower, int credits, List<IncomingFire> incomingFire) {
        super("Pirates", icon, level);
        this.flightDays = flightDays;
        this.requiredFirepower = requiredFirepower;
        this.credits = credits;
        this.incomingFire = incomingFire;
        this.shotsFired = 0;

        this.setCardActionBaseName("card/pirates/");
    }

    private PiratesCard(PiratesCard card) {
        super(card);
        this.flightDays = card.getFlightDays();
        this.requiredFirepower = card.getRequiredFirepower();
        this.credits = card.getCredits();
        this.incomingFire = new ArrayList<>();
        for (IncomingFire fire : card.getIncomingFire()) {
            this.incomingFire.add(fire.copy());
        }
        this.shotsFired = 0;

        this.setCardActionBaseName("card/pirates/");
    }

    @Override
    public Card copy() {
        return new PiratesCard(this);
    }

    public int getFlightDays() {
        return flightDays;
    }

    public int getRequiredFirepower() {
        return requiredFirepower;
    }

    public int getCredits() {
        return credits;
    }

    public List<IncomingFire> getIncomingFire() {
        return incomingFire;
    }

    @Override
    public synchronized void discover(Game game) {
        super.discover(game);
        newTurnStart();
    }

    /**
     * Starts a new turn for the current player registering the handler for cannons' activation.
     * If there are no more players, goes to the next game phase.
     */
    private synchronized void newTurnStart() {
        shotsFired = 0;
        cannonsToActivate.clear();
        shieldsToActivate.clear();
        for (Player p : getGame().getActivePlayers()) {
            p.setPlayerPhase(PlayerPhase.WAITING);
        }
        if (getGame().getTurn().isEmpty()) {
            getGame().getController().nextGamePhase();
            return;
        }
        Player p = getGame().getTurn().getFirst();
        p.setPlayerPhase(PlayerPhase.ACTIVATING);
        registerAction(p, "activate-components", this::activateCannons, ComponentChoice[].class, Void.class);
        if (!p.isConnected()) {
            actionAutoplay(p);
        }
        getGame().updateSerial();
    }

    /**
     * Handles the client's decision to activate cannons to fight.
     * If the activations are valid and the player has enough batteries, registers the handler for the batteries' transaction.
     * If the player doesn't need to remove batteries,
     * applies directly {@link PiratesCard#resourcesTransactionCannons(VirtualView, ResourceTransaction[])} (VirtualView, ResourceTransaction[])}.
     * @param virtualView       virtual view of the caller
     * @param cannonsChosen     the client's choices
     * @return                  a message with type {@link ServerMessageType#ACK} if the activations were successful,
     *                          otherwise a message with type {@link ServerMessageType#ERROR} and description of the issue
     */
    private synchronized Message<Void> activateCannons(VirtualView virtualView, ComponentChoice[] cannonsChosen) {
        Player p = virtualView.getUser().getPlayer();
        if (cannonsChosen == null) {
            cannonsChosen = new ComponentChoice[0];
        }
        int totalCharge = 0;
        for (ComponentChoice choice : cannonsChosen) {
            if (choice.row() < 0 || choice.row() >= p.getSpaceship().getTiles().length
                    || choice.col() < 0 || choice.col() >= p.getSpaceship().getTiles()[choice.row()].length) {
                return new Message<>(ServerMessageType.ERROR, "Positions out of bounds", null);
            }
            Component component = p.getSpaceship().getTiles()[choice.row()][choice.col()].getComponent();
            if (component == null) {
                return new Message<>(ServerMessageType.ERROR, "Component not found", null);
            }
            ComponentVisitor cv = new CannonVisitor();
            if (!cv.visit(component)) {
                return new Message<>(ServerMessageType.ERROR, "Component selected is not a cannon", null);
            }
            Cannon cannon = (Cannon) component;
            cannonsToActivate.add(cannon);
            totalCharge += cannon.getRequiredCharge();
        }
        Battery battery = new Battery();
        if (totalCharge > battery.count(p)) {
            return new Message<>(ServerMessageType.ERROR, "Not enough batteries", null);
        }
        battery.revoke(p, totalCharge);
        p.setPlayerPhase(PlayerPhase.LOADING);
        if (p.getRevokedResources().isEmpty()) {
            // Nothing to activate, proceed directly to next function
            return resourcesTransactionCannons(virtualView, null);
        }
        registerAction(p,
                "resources-transaction",
                this::resourcesTransactionCannons,
                ResourceTransaction[].class,
                Void.class);
        if (!p.isConnected()) {
            actionAutoplay(p);
        }
        getGame().updateSerial();
        return new Message<>(ServerMessageType.ACK, null);
    }

    /**
     * Handles the client's batteries transactions, then decides the battle's result and registers the proper handler.
     * @param virtualView               virtual view of the caller
     * @param resourceTransactions      the client's transactions
     * @return                          a message with type {@link ServerMessageType#ACK} if the transactions have been validated,
     *                                  otherwise a message with type {@link ServerMessageType#ERROR} and description of the issue
     */
    private synchronized Message<Void> resourcesTransactionCannons(VirtualView virtualView, ResourceTransaction[] resourceTransactions) {
        Player p = virtualView.getUser().getPlayer();
        if (resourceTransactions == null) {
            resourceTransactions = new ResourceTransaction[0];
        }
        if (!p.getController().storeResources(Arrays.stream(resourceTransactions).toList())) {
            return new Message<>(ServerMessageType.ERROR, "Storing resources failed", null);
        }
        virtualView.getDispatcher().clear(getCardActionBaseName());
        double totalFirepower = p.getSpaceship().getCannons().stream().mapToDouble(c -> {
            if (c.isAlwaysActive() ||
                    cannonsToActivate.stream().anyMatch((c2) -> c.getRow().equals(c2.getRow()) && c.getColumn().equals(c2.getColumn()))) {
                c.setActive(true);
                return c.getFirepower();
            }
            return 0;
        }).sum();
        cannonsToActivate.clear();
        if (totalFirepower > 0) {
            Crew purpleAlien = new Crew(CrewType.PURPLE_ALIEN);
            totalFirepower += purpleAlien.count(p) * 2;
        }
        for (Cannon c : p.getSpaceship().getCannons()) {
            c.setActive(false);
        }
        if (totalFirepower > requiredFirepower) {
            getGame().changePosition(p, -flightDays);
            p.creditsTransaction(credits);
            getGame().updateSerial();
        }
        else if (totalFirepower < requiredFirepower) {
            shotsFired = 0;
            getGame().clearDiceValues();
            p.setPlayerPhase(PlayerPhase.THROWING);
            registerAction(p, "throw-dice", this::throwDice, Void.class, Void.class);
            if (!p.isConnected()) {
                actionAutoplay(p);
            }
            getGame().updateSerial();
        }
        else {
            getGame().nextTurn();
            newTurnStart();
        }
        return new Message<>(ServerMessageType.ACK, null);
    }

    /**
     * Throws the dice to set the shot's file.
     * @param virtualView               virtual view of the caller
     * @param body                      needs to be null
     * @return                          a message with type {@link ServerMessageType#ACK}
     */
    private synchronized Message<Void> throwDice(VirtualView virtualView, Object body) {
        Player p = virtualView.getUser().getPlayer();
        p.getUser().getVirtualView().getDispatcher().clear(getCardActionBaseName());
        getGame().getController().throwDice();
        incomingFire.get(shotsFired).setFile(Arrays.stream(getGame().getDiceValues()).mapToInt((d) -> d).sum());
        p.setPlayerPhase(PlayerPhase.ACTIVATING);
        registerAction(p,
                "activate-components",
                this::activateShields,
                ComponentChoice[].class,
                Void.class);
        if (!p.isConnected()) {
            actionAutoplay(p);
        }
        getGame().updateSerial();
        return new Message<>(ServerMessageType.ACK, null);
    }

    /**
     * Handles the client's decision to activate shields.
     * If the activations are valid and the player has enough batteries, registers the handler for the batteries' transaction.
     * If the player doesn't need to remove batteries,
     * applies directly {@link PiratesCard#resourcesTransactionShields(VirtualView, ResourceTransaction[])}.
     * @param virtualView       virtual view of the caller
     * @param shieldsChosen     the client's choices
     * @return                  a message with type {@link ServerMessageType#ACK} if the activations were successful,
     *                          otherwise a message with type {@link ServerMessageType#ERROR} and description of the issue
     */
    private synchronized Message<Void> activateShields(VirtualView virtualView, ComponentChoice[] shieldsChosen) {
        shieldsToActivate.clear();
        Player p = virtualView.getUser().getPlayer();
        if (shieldsChosen == null) {
            shieldsChosen = new ComponentChoice[0];
        }
        int totalCharge = 0;
        for (ComponentChoice choice : shieldsChosen) {
            if (choice.row() < 0 || choice.row() >= p.getSpaceship().getTiles().length
                    || choice.col() < 0 || choice.col() >= p.getSpaceship().getTiles()[choice.row()].length) {
                return new Message<>(ServerMessageType.ERROR, "Positions out of bounds", null);
            }
            Component component = p.getSpaceship().getTiles()[choice.row()][choice.col()].getComponent();
            if (component == null) {
                return new Message<>(ServerMessageType.ERROR, "Component not found", null);
            }
            ComponentVisitor cv = new ShieldVisitor();
            if (!cv.visit(component)) {
                return new Message<>(ServerMessageType.ERROR, "Component selected is not a shield", null);
            }
            Shield shield = (Shield) component;
            shieldsToActivate.add(shield);
            totalCharge += shield.getRequiredCharge();
        }
        Battery battery = new Battery();
        if (totalCharge > battery.count(p)) {
            return new Message<>(ServerMessageType.ERROR, "Not enough batteries", null);
        }
        battery.revoke(p, totalCharge);
        p.setPlayerPhase(PlayerPhase.LOADING);
        if (p.getRevokedResources().isEmpty()) {
            // Nothing to activate, proceed directly to next function
            return resourcesTransactionShields(virtualView, null);
        }
        registerAction(p,
                "resources-transaction",
                this::resourcesTransactionShields,
                ResourceTransaction[].class,
                Void.class);
        if (!p.isConnected()) {
            actionAutoplay(p);
        }
        getGame().updateSerial();
        return new Message<>(ServerMessageType.ACK, null);
    }

    /**
     * Handles the client's batteries transactions, fires the shot and registers the proper handler.
     * @param virtualView               virtual view of the caller
     * @param resourceTransactions      the client's transactions
     * @return                          a message with type {@link ServerMessageType#ACK} if the transactions have been validated,
     *                                  otherwise a message with type {@link ServerMessageType#ERROR} and description of the issue
     */
    private synchronized Message<Void> resourcesTransactionShields(VirtualView virtualView, ResourceTransaction[] resourceTransactions) {
        Player p = virtualView.getUser().getPlayer();
        if (resourceTransactions == null) {
            resourceTransactions = new ResourceTransaction[0];
        }
        if (!p.getController().storeResources(Arrays.stream(resourceTransactions).toList())) {
            return new Message<>(ServerMessageType.ERROR, "Storing resources failed", null);
        }
        if (shotsFired < 0 || shotsFired >= incomingFire.size()) {
            return new Message<>(ServerMessageType.ERROR, "Can't perform this operation", null);
        }

        p.getSpaceship().getShields().forEach(s -> {
            if (s.isAlwaysActive() ||
                    shieldsToActivate.stream().anyMatch((c) -> s.getRow().equals(c.getRow()) && s.getColumn().equals(c.getColumn()))) {
                s.setActive(true);
            }
        });
        incomingFire.get(shotsFired).fire(p, getGame().getLevel());
        for (Shield s : p.getSpaceship().getShields()) {
            s.setActive(false);
        }
        shotsFired++;
        shieldsToActivate.clear();
        virtualView.getDispatcher().clear(getCardActionBaseName());
        List<Spaceship> spaceshipPieces = p.getSpaceship().getSpaceshipPieces(p, true);
        p.setSpaceshipPieces(spaceshipPieces);
        if (spaceshipPieces.size() > 1) {
            p.setPlayerPhase(PlayerPhase.SPACESHIP);
            registerAction(p,
                    "spaceship/choose",
                    this::chooseSpaceship,
                    Integer.class,
                    Void.class);
            if (!p.isConnected()) {
                actionAutoplay(p);
            }
        }
        else if (shotsFired < incomingFire.size()) {
            p.setPlayerPhase(PlayerPhase.THROWING);
            getGame().clearDiceValues();
            registerAction(p, "throw-dice", this::throwDice, Void.class, Void.class);
            if (!p.isConnected()) {
                actionAutoplay(p);
            }
            getGame().updateSerial();
        }
        else {
            getGame().nextTurn();
            newTurnStart();
        }
        return new Message<>(ServerMessageType.ACK, null);
    }

    /**
     * Handles the client's spaceship's piece choice, then either fires the next shot or goes to the next turn.
     * @param virtualView               virtual view of the caller
     * @param index                     the client's chosen spaceship's index
     * @return                          a message with type {@link ServerMessageType#ACK} if the choice was valid,
     *                                  otherwise a message with type {@link ServerMessageType#ERROR} and description of the issue
     */
    private synchronized Message<Void> chooseSpaceship(VirtualView virtualView, Integer index) {
        Player p = virtualView.getUser().getPlayer();
        List<Spaceship> spaceshipPieces = p.getSpaceshipPieces();
        if (index == null || index < 0 || index >= spaceshipPieces.size()) {
            return new Message<>(ServerMessageType.ERROR, "Invalid index", null);
        }
        p.setSpaceship(spaceshipPieces.get(index));
        if (shotsFired < incomingFire.size()) {
            p.setPlayerPhase(PlayerPhase.THROWING);
            getGame().clearDiceValues();
            registerAction(p, "throw-dice", this::throwDice, Void.class, Void.class);
            if (!p.isConnected()) {
                actionAutoplay(p);
            }
            getGame().updateSerial();
        }
        else {
            getGame().nextTurn();
            newTurnStart();
        }
        return new Message<>(ServerMessageType.ACK, null);
    }
}
