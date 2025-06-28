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
    public void discover(Game game) {
        super.discover(game);
        newTurnStart();
    }

    private void newTurnStart() {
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
        getGame().updateSerial();
    }

    private Message<Void> activateCannons(VirtualView virtualView, ComponentChoice[] cannonsChosen) {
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
        registerAction(getGame().getTurn().getFirst(),
                "resources-transaction",
                this::resourcesTransactionCannons,
                ResourceTransaction[].class,
                Void.class);
        getGame().updateSerial();
        return new Message<>(ServerMessageType.ACK, null);
    }

    private Message<Void> resourcesTransactionCannons(VirtualView virtualView, ResourceTransaction[] resourceTransactions) {
        Player p = virtualView.getUser().getPlayer();
        if (resourceTransactions == null) {
            resourceTransactions = new ResourceTransaction[0];
        }
        if (!p.getController().storeResources(Arrays.stream(resourceTransactions).toList())) {
            return new Message<>(ServerMessageType.ERROR, "Storing resources failed", null);
        }
        double totalFirepower = p.getController().getCannons().stream().mapToDouble(c -> {
            if (c.isAlwaysActive() ||
                    cannonsToActivate.stream().anyMatch((c2) -> c.getRow().equals(c2.getRow()) && c.getColumn().equals(c2.getColumn()))) {
                c.setActive(true);
                float firepower = c.getFirepower();
                c.setActive(false);
                return firepower;
            }
            return 0;
        }).sum();
        cannonsToActivate.clear();
        if (totalFirepower > 0) {
            Crew purpleAlien = new Crew(CrewType.PURPLE_ALIEN);
            totalFirepower += purpleAlien.count(p) * 2;
        }
        virtualView.getDispatcher().clear(getCardActionBaseName());
        if (totalFirepower > requiredFirepower) {
            getGame().changePosition(p, -flightDays);
            p.creditsTransaction(credits);
            getGame().getController().nextGamePhase();
            return new Message<>(ServerMessageType.ACK, null);
        }
        else {
            if (totalFirepower < requiredFirepower) {
                shotsFired = 0;
                if (!getGame().getTurn().isEmpty()) {
                    getGame().clearDiceValues();
                    getGame().getTurn().getFirst().setPlayerPhase(PlayerPhase.THROWING);
                    registerAction(getGame().getTurn().getFirst(), "throw-dice", this::throwDice, Void.class, Void.class);
                    getGame().updateSerial();
                }
                return new Message<>(ServerMessageType.ACK, null);
            }
            getGame().nextTurn();
            newTurnStart();
            return new Message<>(ServerMessageType.ACK, null);
        }
    }

    private Message<Void> throwDice(VirtualView virtualView, Object body) {
        Player p = virtualView.getUser().getPlayer();
        p.getUser().getVirtualView().getDispatcher().clear(getCardActionBaseName());
        getGame().getController().throwDice();
        incomingFire.get(shotsFired).setFile(Arrays.stream(getGame().getDiceValues()).mapToInt((d) -> d).sum());
        if (!getGame().getTurn().isEmpty()) {
            getGame().getTurn().getFirst().setPlayerPhase(PlayerPhase.ACTIVATING);
            registerAction(getGame().getTurn().getFirst(),
                    "activate-components",
                    this::activateShields,
                    ComponentChoice[].class,
                    Void.class);
            getGame().updateSerial();
        }
        return new Message<>(ServerMessageType.ACK, null);
    }

    private Message<Void> activateShields(VirtualView virtualView, ComponentChoice[] shieldsChosen) {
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
        registerAction(getGame().getTurn().getFirst(),
                "resources-transaction",
                this::resourcesTransactionShields,
                ResourceTransaction[].class,
                Void.class);
        getGame().updateSerial();
        return new Message<>(ServerMessageType.ACK, null);
    }

    private Message<Void> resourcesTransactionShields(VirtualView virtualView, ResourceTransaction[] resourceTransactions) {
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

        p.getController().getShields().forEach(s -> {
            if (s.isAlwaysActive() ||
                    shieldsToActivate.stream().anyMatch((c) -> s.getRow().equals(c.getRow()) && s.getColumn().equals(c.getColumn()))) {
                s.setActive(true);
            }
        });
        incomingFire.get(shotsFired).fire(p, getGame().getLevel());
        for (Shield s : p.getController().getShields()) {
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
        }
        else if (shotsFired < incomingFire.size()) {
            if (!getGame().getTurn().isEmpty()) {
                getGame().getTurn().getFirst().setPlayerPhase(PlayerPhase.THROWING);
                getGame().clearDiceValues();
                registerAction(getGame().getTurn().getFirst(), "throw-dice", this::throwDice, Void.class, Void.class);
                getGame().updateSerial();
            }
        }
        else {
            getGame().nextTurn();
            newTurnStart();
        }
        return new Message<>(ServerMessageType.ACK, null);
    }

    private synchronized Message<Void> chooseSpaceship(VirtualView virtualView, Integer index) {
        Player player = virtualView.getUser().getPlayer();
        List<Spaceship> spaceshipPieces = player.getSpaceshipPieces();
        if (index == null || index < 0 || index >= spaceshipPieces.size()) {
            return new Message<>(ServerMessageType.ERROR, "Invalid index", null);
        }
        player.setSpaceship(spaceshipPieces.get(index));
        if (shotsFired < incomingFire.size()) {
            if (!getGame().getTurn().isEmpty()) {
                getGame().getTurn().getFirst().setPlayerPhase(PlayerPhase.THROWING);
                getGame().clearDiceValues();
                registerAction(getGame().getTurn().getFirst(), "throw-dice", this::throwDice, Void.class, Void.class);
                getGame().updateSerial();
            }
        }
        else {
            getGame().nextTurn();
            newTurnStart();
        }
        return new Message<>(ServerMessageType.ACK, null);
    }
}
