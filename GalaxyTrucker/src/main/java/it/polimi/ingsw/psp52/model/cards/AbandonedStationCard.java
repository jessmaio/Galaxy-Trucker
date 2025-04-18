package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.resources.*;
import it.polimi.ingsw.psp52.model.resources.transactions.ResourceTransaction;
import it.polimi.ingsw.psp52.view.server.VirtualView;

import java.util.Arrays;
import java.util.List;

public class AbandonedStationCard extends Card {

    private final int flightDays;
    private final List<Good> goods;
    private final int crewRequired;

    public AbandonedStationCard(String icon, GameLevel level, int flightDays, int crewRequired, List<Good> goods) {
        super("Abandoned Station", icon, level);
        this.flightDays = flightDays;
        this.crewRequired = crewRequired;
        this.goods = goods;

        this.setCardActionBaseName("card/abandoned-station/");
    }

    private AbandonedStationCard(AbandonedStationCard card) {
        super(card);
        this.flightDays = card.getFlightDays();
        this.goods = card.getGoods();
        this.crewRequired = card.getCrewRequired();

        this.setCardActionBaseName("card/abandoned-station/");
    }

    @Override
    public Card copy() {
        return new AbandonedStationCard(this);
    }

    public int getFlightDays() {
        return flightDays;
    }

    public List<Good> getGoods() {
        return goods;
    }

    public int getCrewRequired() {
        return crewRequired;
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
        if (response && crew.count(p) >= crewRequired) {
            for (Good g : goods){
                g.grant(p,1);
            }
            registerAction(getGame().getTurn().getFirst(), "resources-transaction", this::resourcesTransaction);
            return true;
        }
        else {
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
        getGame().changePosition(p, -flightDays);
        getGame().getController().nextGamePhase();
        return true;
    }
}
