package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.model.GameLevel;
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
    public void discover(Game game) {
        super.discover(game);
        newTurnStart();
    }

    private void newTurnStart() {
        if (getGame().getTurn().isEmpty() || getPlanets().stream().allMatch(Planet::isOccupied)) {
            getGame().getController().nextGamePhase();
        }
        else {
            registerAction(getGame().getTurn().getFirst(), "land", this::choosePlanet, Integer.class, String.class);
        }
    }

    private Message<String> choosePlanet(VirtualView virtualView, Integer choice) {
        if (choice == null) {
            choice = -1;
        }
        Player p = virtualView.getUser().getPlayer();
        if (choice < -1 || choice >= planets.size()) {
            return new Message<>(ServerMessageType.ERROR, "Invalid planet choice");
        }
        if (choice != -1) {
            if(planets.get(choice).isOccupied()){
                return new Message<>(ServerMessageType.ERROR, "Planet already occupied");
            }
            p.getUser().getVirtualView().getDispatcher().clear(getCardActionBaseName());
            planets.get(choice).setOccupied(true);
            for (Good goods : planets.get(choice).getGoods()){
                goods.grant(p,1);
            }
            registerAction(getGame().getTurn().getFirst(),
                    "resources-transaction",
                    this::resourcesTransaction,
                    ResourceTransaction[].class,
                    String.class);
            return new Message<>(ServerMessageType.ACK, "");
        }
        else {
            p.getUser().getVirtualView().getDispatcher().clear(getCardActionBaseName());
            getGame().nextTurn();
            newTurnStart();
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
        getGame().changePosition(p, -flightDays);
        getGame().nextTurn();
        newTurnStart();
        return new Message<>(ServerMessageType.ACK, "");
    }
}
