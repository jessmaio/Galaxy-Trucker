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

    /**
     * Starts a new turn for the current player registering the handler for the choice to take or pass the card.
     * If there are no more players, goes to the next game phase.
     */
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

    /**
     * Handles the client's decision to take the station.
     * If the spaceship is taken, registers the handler for the goods transaction.
     * @param virtualView   virtual view of the caller
     * @param response      the client's choice
     * @return              a message with type {@link ServerMessageType#ACK} if the action was successful (taken or passed),
     *                      otherwise a message with type {@link ServerMessageType#ERROR} and description of the issue
     */
    private synchronized Message<Void> chooseToTake(VirtualView virtualView, Boolean response) {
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

    /**
     * Handles the client's goods transactions should it take the station.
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
        virtualView.getDispatcher().clear(getCardActionBaseName());
        getGame().changePosition(p, -flightDays);
        getGame().getController().nextGamePhase();
        return new Message<>(ServerMessageType.ACK, null);
    }
}
