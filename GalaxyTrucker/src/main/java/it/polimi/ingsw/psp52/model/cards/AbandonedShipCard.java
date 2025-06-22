package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.resources.*;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import it.polimi.ingsw.psp52.view.messages.dto.ResourceTransaction;
import it.polimi.ingsw.psp52.view.server.VirtualView;
import it.polimi.ingsw.psp52.view.messages.Message;

import java.util.Arrays;

public class AbandonedShipCard extends Card {

    private final int flightDays;
    private final int credits;
    private final int crewLost;

    public AbandonedShipCard(String icon, GameLevel level, int flightDays, int credits, int crewLost) {
        super("Abandoned Ship", icon, level);
        this.flightDays = flightDays;
        this.credits = credits;
        this.crewLost = crewLost;

        this.setCardActionBaseName("card/abandoned-ship/");
    }

    private AbandonedShipCard(AbandonedShipCard card) {
        super(card);
        this.flightDays = card.flightDays;
        this.credits = card.credits;
        this.crewLost = card.crewLost;

        this.setCardActionBaseName("card/abandoned-ship/");
    }

    @Override
    public Card copy() {
        return new AbandonedShipCard(this);
    }

    public int getFlightDays() {
        return flightDays;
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

    private synchronized void newTurnStart() {
        for (Player p : getGame().getActivePlayers()) {
            p.setPlayerPhase(PlayerPhase.WAITING);
        }
        if (!getGame().getTurn().isEmpty()) {
            Player p = getGame().getTurn().getFirst();
            p.setPlayerPhase(PlayerPhase.CHOOSING);
            registerAction(p, "take", this::chooseToTake, Boolean.class, Void.class);
            if (!p.isConnected()) {
                actionAutoplay(p);
            }
            getGame().updateSerial();
        }
        else {
            getGame().getController().nextGamePhase();
        }
    }

    private synchronized Message<Void> chooseToTake(VirtualView virtualView, Boolean response) {
        if (response == null) {
            response = false;
        }
        Crew crew = new Crew(CrewType.ANY);
        Player p = virtualView.getUser().getPlayer();
        if (response && crew.count(p) <= crewLost) {
            return new Message<>(ServerMessageType.ERROR, "You don't have enough crew", null);
        }
        else if (response) {
            p.getUser().getVirtualView().getDispatcher().clear(getCardActionBaseName());
            crew.revoke(p, crewLost);
            p.setPlayerPhase(PlayerPhase.LOADING);
            registerAction(p,
                    "resources-transaction",
                    this::resourcesTransaction,
                    ResourceTransaction[].class,
                    Void.class
            );
            if (!p.isConnected()) {
                actionAutoplay(p);
            }
            getGame().updateSerial();
            return new Message<>(ServerMessageType.ACK, null);
        }
        else {
            virtualView.getDispatcher().clear(getCardActionBaseName());
            getGame().nextTurn();
            newTurnStart();
            return new Message<>(ServerMessageType.ACK, null);
        }
    }

    private synchronized Message<Void> resourcesTransaction(VirtualView virtualView, ResourceTransaction[] resourceTransactions) {
        Player p = virtualView.getUser().getPlayer();
        if (resourceTransactions == null) {
            resourceTransactions = new ResourceTransaction[0];
        }
        if (!p.getController().storeResources(Arrays.stream(resourceTransactions).toList())) {
            return new Message<>(ServerMessageType.ERROR, "Storing resources failed", null);
        }
        virtualView.getDispatcher().clear(getCardActionBaseName());
        p.creditsTransaction(credits);
        getGame().changePosition(p, -flightDays);
        getGame().getController().nextGamePhase();
        return new Message<>(ServerMessageType.ACK, null);
    }
}
