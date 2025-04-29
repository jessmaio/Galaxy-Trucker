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
    public void discover(Game game) {
        super.discover(game);
        if (!getGame().getTurn().isEmpty()) {
            registerAction(getGame().getTurn().getFirst(), "take", this::chooseToTake, Boolean.class, String.class);
        }
    }

    private Message<String> chooseToTake(VirtualView virtualView, Boolean response) {
        if (response == null) {
            response = false;
        }
        Crew crew = new Crew(CrewType.ANY);
        Player p = virtualView.getUser().getPlayer();
        if (response && crew.count(p) > crewLost) {
            p.getUser().getVirtualView().getDispatcher().clear(getCardActionBaseName());
            crew.revoke(p, crewLost);
            registerAction(getGame().getTurn().getFirst(),
                    "resources-transaction",
                    this::resourcesTransaction,
                    ResourceTransaction[].class,
                    String.class
            );
            return new Message<>(ServerMessageType.ACK, "");
        }
        else {
            virtualView.getDispatcher().clear(getCardActionBaseName());
            getGame().nextTurn();
            if (!getGame().getTurn().isEmpty()) {
                registerAction(getGame().getTurn().getFirst(), "take", this::chooseToTake, Boolean.class, String.class);
            }
            else {
                getGame().getController().nextGamePhase();
            }
            return new Message<>(ServerMessageType.ACK, "");
        }
    }

    private Message<String> resourcesTransaction(VirtualView virtualView, ResourceTransaction[] resourceTransactions) {
        Player p = virtualView.getUser().getPlayer();
        if (resourceTransactions == null) {
            resourceTransactions = new ResourceTransaction[0];
        }
        if (!p.getController().storeResources(Arrays.stream(resourceTransactions).toList())) {
            return new Message<>(ServerMessageType.ERROR, "Storing resources failed");
        }
        virtualView.getDispatcher().clear(getCardActionBaseName());
        p.creditsTransaction(credits);
        getGame().changePosition(p, -flightDays);
        getGame().getController().nextGamePhase();
        return new Message<>(ServerMessageType.ACK, "");
    }
}
