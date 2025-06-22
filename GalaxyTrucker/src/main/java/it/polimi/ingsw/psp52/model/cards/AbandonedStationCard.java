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

    private synchronized Message<Void> chooseToTake(VirtualView virtualView, Object body) {
        Boolean response;
        try {
            response = (Boolean) body;
        }
        catch (ClassCastException e) {
            response = false;
        }
        Crew crew = new Crew(CrewType.ANY);
        Player p = virtualView.getUser().getPlayer();
        if (response && crew.count(p) < crewRequired) {
            return new Message<>(ServerMessageType.ERROR, "You don't have enough crew", null);
        }
        else if (response) {
            p.getUser().getVirtualView().getDispatcher().clear(getCardActionBaseName());
            for (Good g : goods){
                g.grant(p,1);
            }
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
        getGame().changePosition(p, -flightDays);
        getGame().getController().nextGamePhase();
        return new Message<>(ServerMessageType.ACK, null);
    }
}
