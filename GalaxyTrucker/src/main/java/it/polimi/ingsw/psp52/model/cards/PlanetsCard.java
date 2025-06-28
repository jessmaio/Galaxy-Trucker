package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.model.GameLevel;
import it.polimi.ingsw.psp52.model.PlayerPhase;
import it.polimi.ingsw.psp52.model.resources.Good;
import it.polimi.ingsw.psp52.model.Player;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import it.polimi.ingsw.psp52.view.messages.dto.ResourceTransaction;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.server.VirtualView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class PlanetsCard extends Card {
    private final int flightDays;
    private final List<Planet> planets;

    public PlanetsCard(String icon, GameLevel level, int flightDays, List<Planet> planets) {
        super("Planets", icon, level);
        this.flightDays = flightDays;
        this.planets = planets;
        for (int i = 0; i < planets.size(); i++) {
            this.planets.get(i).setId(i);
        }

        this.setCardActionBaseName("card/planets/");
    }

    private PlanetsCard(PlanetsCard card) {
        super(card);
        this.flightDays = card.flightDays;
        this.planets = new ArrayList<>();
        for (Planet planet : card.planets) {
            this.planets.add(planet.copy());
        }

        this.setCardActionBaseName("card/planets/");
    }

    @Override
    public Card copy() {
        return new PlanetsCard(this);
    }

    public int getFlightDays() {
        return flightDays;
    }

    public List<Planet> getPlanets() {
        return planets;
    }

    @Override
    public synchronized void discover(Game game) {
        super.discover(game);
        newTurnStart();
    }

    /**
     * Starts a new turn for the current player registering the handler for the planet's selection.
     * If there are no more players or unoccupied planets, goes to the next game phase.
     */
    private synchronized void newTurnStart() {
        for (Player p : getGame().getActivePlayers()) {
            p.setPlayerPhase(PlayerPhase.WAITING);
        }
        if (getGame().getTurn().isEmpty() || getPlanets().stream().allMatch(Planet::isOccupied)) {
            getGame().getController().nextGamePhase();
        }
        else {
            Player p = getGame().getTurn().getFirst();
            p.setPlayerPhase(PlayerPhase.LANDING);
            registerAction(p, "land", this::choosePlanet, Integer.class, Void.class);
            if (!p.isConnected()) {
                actionAutoplay(p);
            }
            getGame().updateSerial();
        }
    }

    /**
     * Handles the client's decision to land on a planet.
     * If the player lands, registers the handler for the goods transaction.
     * @param virtualView   virtual view of the caller
     * @param choice        the client's chosen planet index. If -1, signifies 'pass'
     * @return              a message with type {@link ServerMessageType#ACK} if the action was successful (landed or passed),
     *                      otherwise a message with type {@link ServerMessageType#ERROR} and description of the issue
     */
    private synchronized Message<Void> choosePlanet(VirtualView virtualView, Integer choice) {
        if (choice == null) {
            choice = -1;
        }
        Player p = virtualView.getUser().getPlayer();
        if (choice < -1 || choice >= planets.size()) {
            return new Message<>(ServerMessageType.ERROR, "Invalid planet choice", null);
        }
        if (choice != -1) {
            if(planets.get(choice).isOccupied()){
                return new Message<>(ServerMessageType.ERROR, "Planet already occupied", null);
            }
            p.getUser().getVirtualView().getDispatcher().clear(getCardActionBaseName());
            planets.get(choice).setOccupied(true);
            for (Good goods : planets.get(choice).getGoods()){
                goods.grant(p,1);
            }
            p.setPlayerPhase(PlayerPhase.LOADING);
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
        else {
            p.getUser().getVirtualView().getDispatcher().clear(getCardActionBaseName());
            getGame().nextTurn();
            newTurnStart();
            return new Message<>(ServerMessageType.ACK, null);
        }
    }

    /**
     * Handles the client's goods transactions should it land on a planet.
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
        getGame().changePosition(p, -flightDays);
        getGame().nextTurn();
        newTurnStart();
        return new Message<>(ServerMessageType.ACK, null);
    }
}
