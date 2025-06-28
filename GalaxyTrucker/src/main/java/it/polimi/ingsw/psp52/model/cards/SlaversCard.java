package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.controller.spaceshipvisitors.CannonVisitor;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.ComponentVisitor;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.components.Cannon;
import it.polimi.ingsw.psp52.model.components.Component;
import it.polimi.ingsw.psp52.model.resources.*;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import it.polimi.ingsw.psp52.view.messages.dto.ComponentChoice;
import it.polimi.ingsw.psp52.view.messages.dto.ResourceTransaction;
import it.polimi.ingsw.psp52.view.server.VirtualView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SlaversCard extends Card {

    private final int flightDays;
    private final int requiredFirepower;
    private final int credits;
    private final int crewLost;

    private transient final List<Cannon> cannonsToActivate = new ArrayList<>();

    public SlaversCard(String icon, GameLevel level, int flightDays, int requiredFirepower, int credits, int crewLost) {
        super("Slavers", icon, level);
        this.flightDays = flightDays;
        this.requiredFirepower = requiredFirepower;
        this.credits = credits;
        this.crewLost = crewLost;

        this.setCardActionBaseName("card/slavers/");
    }

    private SlaversCard(SlaversCard card) {
        super(card);
        this.flightDays = card.flightDays;
        this.requiredFirepower = card.requiredFirepower;
        this.credits = card.credits;
        this.crewLost = card.crewLost;
        this.cannonsToActivate.addAll(card.cannonsToActivate);

        this.setCardActionBaseName("card/slavers/");
    }

    @Override
    public Card copy() {
        return new SlaversCard(this);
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

    public int getCrewLost() {
        return crewLost;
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
        cannonsToActivate.clear();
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
     * applies directly {@link SlaversCard#resourcesTransactionCannons(VirtualView, ResourceTransaction[])}.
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
            Crew crew = new Crew(CrewType.ANY); // Type doesn't matter
            crew.revoke(p, crewLost);
            registerAction(p,
                    "resources-transaction",
                    this::resourcesTransactionCrew,
                    ResourceTransaction[].class,
                    Void.class);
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
     * Handles the client's crew transactions if the player lost. Then passes on to the next player's turn.
     * @param virtualView               virtual view of the caller
     * @param resourceTransactions      the client's transactions
     * @return                          a message with type {@link ServerMessageType#ACK} if the transactions have been validated,
     *                                  otherwise a message with type {@link ServerMessageType#ERROR} and description of the issue
     */
    private synchronized Message<Void> resourcesTransactionCrew(VirtualView virtualView, ResourceTransaction[] resourceTransactions) {
        Player p = virtualView.getUser().getPlayer();
        if (resourceTransactions == null) {
            resourceTransactions = new ResourceTransaction[0];
        }
        if (!p.getController().storeResources(Arrays.stream(resourceTransactions).toList())) {
            return new Message<>(ServerMessageType.ERROR, "Storing resources failed", null);
        }
        if (new Crew(CrewType.HUMAN).count(p) == 0) {
            p.abandonTrip();
        }
        virtualView.getDispatcher().clear(getCardActionBaseName());
        getGame().nextTurn();
        newTurnStart();
        return new Message<>(ServerMessageType.ACK, null);
    }
}
