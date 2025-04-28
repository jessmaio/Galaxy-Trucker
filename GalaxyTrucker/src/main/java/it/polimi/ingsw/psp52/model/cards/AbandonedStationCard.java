package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.resources.*;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import it.polimi.ingsw.psp52.view.messages.dto.ResourceTransaction;
import it.polimi.ingsw.psp52.view.server.VirtualView;
import it.polimi.ingsw.psp52.view.messages.Message;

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
            registerAction(getGame().getTurn().getFirst(), "take", this::chooseToTake, Boolean.class, String.class);
        }
    }

    private Message<String> chooseToTake(VirtualView virtualView, Object body) {
        Boolean response;
        try {
            response = (Boolean) body;
        }
        catch (ClassCastException e) {
            response = false;
        }
        Crew crew = new Crew(CrewType.ANY);
        Player p = virtualView.getUser().getPlayer();
        if (response && crew.count(p) >= crewRequired) {
            p.getUser().getVirtualView().getDispatcher().clear(getCardActionBaseName());
            for (Good g : goods){
                g.grant(p,1);
            }
            registerAction(getGame().getTurn().getFirst(),
                    "resources-transaction",
                    this::resourcesTransaction,
                    ResourceTransaction[].class,
                    String.class
            );
            return new Message<>(ServerMessageType.ACK, "");
        }
        else {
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
        getGame().changePosition(p, -flightDays);
        getGame().getController().nextGamePhase();
        return new Message<>(ServerMessageType.ACK, "");
    }
}
