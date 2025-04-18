package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.resources.*;
import it.polimi.ingsw.psp52.model.resources.transactions.ResourceTransaction;
import it.polimi.ingsw.psp52.view.server.VirtualView;

import java.util.Arrays;
import java.util.List;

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
            registerAction(getGame().getTurn().getFirst(), "take", this::chooseToTake);
        }
    }

    private boolean chooseToTake(VirtualView virtualView, Object body) {
        Boolean response;
        try {
            response = (Boolean) body;
        }
        catch (ClassCastException e) {
            response = false;
        }
        Crew crew = new Crew(CrewType.ANY);
        Player p = virtualView.getUser().getPlayer();
        p.getUser().getVirtualView().getDispatcher().clear(getCardActionBaseName());
        if (response && crew.count(p) > crewLost) {
            crew.revoke(p, crewLost);
            registerAction(getGame().getTurn().getFirst(), "resources-transaction", this::resourcesTransaction);
            return true;
        }
        else {
            virtualView.getDispatcher().clear(getCardActionBaseName());
            getGame().nextTurn();
            if (!getGame().getTurn().isEmpty()) {
                registerAction(getGame().getTurn().getFirst(), "take", this::chooseToTake);
            }
            else {
                getGame().getController().nextGamePhase();
            }
            return false;
        }
    }

    private boolean resourcesTransaction(VirtualView virtualView, Object body) {
        Player p = virtualView.getUser().getPlayer();
        if (p == null) {
            return false;
        }
        List<ResourceTransaction> resourceTransaction;
        try {
            resourceTransaction = Arrays.stream(((ResourceTransaction[]) body)).toList();
        }
        catch (ClassCastException e) {
            return false;
        }
        if (!p.getController().storeResources(resourceTransaction)) {
            return false;
        }
        virtualView.getDispatcher().clear(getCardActionBaseName());
        p.creditsTransaction(credits);
        getGame().changePosition(p, -flightDays);
        getGame().getController().nextGamePhase();
        return true;
    }
}
