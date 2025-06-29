package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.controller.spaceshipvisitors.CannonVisitor;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.ComponentVisitor;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.ShieldVisitor;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.components.*;
import it.polimi.ingsw.psp52.model.resources.Battery;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import it.polimi.ingsw.psp52.view.messages.dto.ComponentChoice;
import it.polimi.ingsw.psp52.view.messages.dto.ResourceTransaction;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.server.VirtualView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MeteorsCard extends Card {
    private final List<IncomingFire> meteors;
    private int meteorsThrown;
    private transient final List<Component> componentsToActivate = new ArrayList<>();

    public MeteorsCard(String icon, GameLevel level, List<IncomingFire> meteors) {
        super("Meteors", icon, level);
        this.meteors = meteors;
        this.meteorsThrown = 0;

        this.setCardActionBaseName("card/meteors/");
    }

    private MeteorsCard(MeteorsCard card) {
        super(card);
        this.meteors = new ArrayList<>();
        for (IncomingFire incomingFire : card.meteors) {
            this.meteors.add(incomingFire.copy());
        }
        this.meteorsThrown = card.meteorsThrown;
        this.componentsToActivate.addAll(card.componentsToActivate);

        this.setCardActionBaseName("card/meteors/");
    }

    @Override
    public Card copy() {
        return new MeteorsCard(this);
    }

    public List<IncomingFire> getMeteors() {
        return meteors;
    }

    @Override
    public synchronized void discover(Game game) {
        super.discover(game);
        newTurnStart();
    }

    /**
     * Starts a new turn for the current player registering the handler for throwing dice.
     * If there are no more meteors, goes to the next game phase.
     */
    private synchronized void newTurnStart() {
        componentsToActivate.clear();
        for (Player p : getGame().getActivePlayers()) {
            p.setPlayerPhase(PlayerPhase.WAITING);
        }
        if (getGame().getTurn().isEmpty() || meteorsThrown == meteors.size()) {
            getGame().getController().nextGamePhase();
            return;
        }
        Player p = getGame().getTurn().getFirst();
        p.setPlayerPhase(PlayerPhase.THROWING);
        getGame().clearDiceValues();
        registerAction(p, "throw-dice", this::throwDice, Void.class, Void.class);
        if (!p.isConnected()) {
            actionAutoplay(p);
        }
        getGame().updateSerial();
    }

    /**
     * Throws the dice to set the meteor's file.
     * @param virtualView               virtual view of the caller
     * @param body                      needs to be null
     * @return                          a message with type {@link ServerMessageType#ACK}
     */
    private synchronized Message<Void> throwDice(VirtualView virtualView, Object body) {
        getGame().getController().throwDice();
        if (meteorsThrown >= meteors.size()) {
            // No more meteors to throw Exception
            getGame().getController().nextGamePhase();
            return new Message<>(ServerMessageType.ERROR, "No more meteors!", null);
        }
        meteors.get(meteorsThrown).setFile(Arrays.stream(getGame().getDiceValues()).mapToInt((d) -> d).sum());

        getGame().resetTurn();
        startActivation();
        return new Message<>(ServerMessageType.ACK, null);
    }

    /**
     * Registers the components' activation handler for the current player. If the turn is empty, fires meteor instead.
     */
    private synchronized void startActivation() {
        if (getGame().getTurn().isEmpty()) {
            fireMeteor();
            return;
        }
        Player current = getGame().getTurn().getFirst();
        current.getUser().getVirtualView().getDispatcher().clear(getCardActionBaseName());
        current.setPlayerPhase(PlayerPhase.ACTIVATING);
        registerAction(current,
                "activate-components",
                this::activateComponents,
                ComponentChoice[].class,
                Void.class);
        if (current.getUser().getVirtualView().isInactive()) {
            actionAutoplay(current);
        }
        getGame().updateSerial();
    }

    /**
     * Handles the client's decision to activate cannons and shields.
     * If the activations are valid and the player has enough batteries, registers the handler for the batteries' transaction.
     * If the player doesn't need to remove batteries,
     * applies directly {@link MeteorsCard#resourcesTransaction(VirtualView, ResourceTransaction[])}.
     * @param virtualView       virtual view of the caller
     * @param componentsChosen  the client's choices
     * @return                  a message with type {@link ServerMessageType#ACK} if the activations were successful,
     *                          otherwise a message with type {@link ServerMessageType#ERROR} and description of the issue
     */
    private synchronized Message<Void> activateComponents(VirtualView virtualView, ComponentChoice[] componentsChosen) {
        componentsToActivate.clear();
        Player p = virtualView.getUser().getPlayer();
        if (componentsChosen == null) {
            componentsChosen = new ComponentChoice[0];
        }
        int totalCharge = 0;
        for (ComponentChoice choice : componentsChosen) {
            if (choice.row() < 0 || choice.row() >= p.getSpaceship().getTiles().length
                    || choice.col() < 0 || choice.col() >= p.getSpaceship().getTiles()[choice.row()].length) {
                return new Message<>(ServerMessageType.ERROR, "Positions out of bounds", null);
            }
            Component component = p.getSpaceship().getTiles()[choice.row()][choice.col()].getComponent();
            if (component == null) {
                return new Message<>(ServerMessageType.ERROR, "Component not found", null);
            }
            ComponentVisitor cv = new CannonVisitor();
            ComponentVisitor sv = new ShieldVisitor();
            componentsToActivate.add(component);
            if (cv.visit(component)) {
                totalCharge += ((Cannon) component).getRequiredCharge();
            }
            else if (sv.visit(component)) {
                totalCharge += ((Shield) component).getRequiredCharge();
            }
            else{
                return new Message<>(ServerMessageType.ERROR, "Component selected is not a cannon or a shield", null);
            }
        }
        if (totalCharge == 0) {
            // Nothing to activate -> proceed
            p.setPlayerPhase(PlayerPhase.WAITING);
            getGame().nextTurn();
            startActivation();
            return new Message<>(ServerMessageType.ACK, null);
        }
        Battery battery = new Battery();
        if (totalCharge > battery.count(p)) {
            return new Message<>(ServerMessageType.ERROR, "Not enough batteries", null);
        }
        battery.revoke(p, totalCharge);
        p.setPlayerPhase(PlayerPhase.LOADING);
        if (p.getRevokedResources().isEmpty()) {
            // Nothing to activate, proceed directly to next function
            return resourcesTransaction(virtualView, null);
        }
        registerAction(p,
                "resources-transaction",
                this::resourcesTransaction,
                ResourceTransaction[].class,
                Void.class);
        if (!p.isConnected()) {
            actionAutoplay(p);
        }
        getGame().updateSerial();
        return new Message<>(ServerMessageType.ACK, null);
    }

    /**
     * Handles the client's batteries transactions, then returns to the {@link MeteorsCard#startActivation()} method.
     * @param virtualView               virtual view of the caller
     * @param resourceTransactions      the client's transactions
     * @return                          a message with type {@link ServerMessageType#ACK} if the transactions have been validated,
     *                                  otherwise a message with type {@link ServerMessageType#ERROR} and description of the issue
     */
    private synchronized Message<Void> resourcesTransaction(VirtualView virtualView, ResourceTransaction[] resourceTransactions) {
        Player p = virtualView.getUser().getPlayer();
        if (resourceTransactions == null) {
            resourceTransactions = new ResourceTransaction[0];
        }
        if (!p.getController().storeResources(Arrays.stream(resourceTransactions).toList())) {
            return new Message<>(ServerMessageType.ERROR, "Storing resources failed", null);
        }
        if (meteorsThrown < 0 || meteorsThrown >= meteors.size()) {
            return new Message<>(ServerMessageType.ERROR, "Can't perform this operation", null);
        }
        p.getSpaceship().getCannons().forEach(c -> {
            if (c.isAlwaysActive() ||
                    componentsToActivate.stream().anyMatch((x) -> c.getRow().equals(x.getRow()) && c.getColumn().equals(x.getColumn()))) {
                c.setActive(true);
            }
        });
        p.getSpaceship().getShields().forEach(s -> {
            if (s.isAlwaysActive() ||
                    componentsToActivate.stream().anyMatch((c) -> s.getRow().equals(c.getRow()) && s.getColumn().equals(c.getColumn()))) {
                s.setActive(true);
            }
        });

        p.setPlayerPhase(PlayerPhase.WAITING);
        getGame().nextTurn();
        startActivation();

        return new Message<>(ServerMessageType.ACK, null);
    }

    /**
     * Fires meteor to all players' spaceship. If the ship breaks into multiple pieces, registers handler for spaceships' selection.
     */
    private synchronized void fireMeteor() {
        if (meteorsThrown >= meteors.size()) {
            getGame().getController().nextGamePhase();
            return;
        }
        for (Player p : getGame().getActivePlayers()) {
            meteors.get(meteorsThrown).fire(p, getGame().getLevel());
            for (Cannon c : p.getSpaceship().getCannons()) {
                c.setActive(false);
            }
            for (Shield s : p.getSpaceship().getShields()) {
                s.setActive(false);
            }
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
            else {
                p.setPlayerPhase(PlayerPhase.WAITING);
            }
        }
        meteorsThrown++;
        if (getGame().getActivePlayers().stream().anyMatch((p) -> p.getSpaceshipPieces().size() > 1)) {
            getGame().updateSerial();
        }
        else {
            getGame().resetTurn();
            newTurnStart();
        }
    }

    /**
     * Handles the client's spaceship's piece choice, then goes to the next turn.
     * @param virtualView               virtual view of the caller
     * @param index                     the client's chosen spaceship's index
     * @return                          a message with type {@link ServerMessageType#ACK} if the choice was valid,
     *                                  otherwise a message with type {@link ServerMessageType#ERROR} and description of the issue
     */
    private synchronized Message<Void> chooseSpaceship(VirtualView virtualView, Integer index) {
        Player player = virtualView.getUser().getPlayer();
        List<Spaceship> spaceshipPieces = player.getSpaceshipPieces();
        if (index == null || index < 0 || index >= spaceshipPieces.size()) {
            return new Message<>(ServerMessageType.ERROR, "Invalid index", null);
        }
        player.setSpaceship(spaceshipPieces.get(index));
        player.setPlayerPhase(PlayerPhase.WAITING);
        if (getGame().getActivePlayers().stream().anyMatch((p) -> p.getSpaceshipPieces().size() > 1)) {
            getGame().updateSerial();
        }
        else {
            getGame().resetTurn();
            newTurnStart();
        }
        return new Message<>(ServerMessageType.ACK, null);
    }
}
