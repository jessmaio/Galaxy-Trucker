package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.model.GameLevel;
import it.polimi.ingsw.psp52.model.resources.Good;
import it.polimi.ingsw.psp52.model.Player;
import it.polimi.ingsw.psp52.model.resources.transactions.ResourceTransaction;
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
        if (!getGame().getTurn().isEmpty()) {
            registerAction(game.getTurn().getFirst(), "land", this::choosePlanet);
        }
    }

    private boolean choosePlanet(VirtualView virtualView, Object body) {
        Integer choice;
        try {
            choice = (Integer) body;
        }
        catch (ClassCastException e) {
            choice = -1;
        }
        Player p = virtualView.getUser().getPlayer();
        p.getUser().getVirtualView().getDispatcher().clear(getCardActionBaseName());
        if (choice != -1 && !planets.get(choice).isOccupied()) {
            planets.get(choice).setOccupied(true);
            for (Good goods : planets.get(choice).getGoods()){
                goods.grant(p,1);
            }
            registerAction(getGame().getTurn().getFirst(), "resources-transaction", this::resourcesTransaction);
            return true;
        }
        else {
            getGame().nextTurn();
            if (!getGame().getTurn().isEmpty()) {
                registerAction(getGame().getTurn().getFirst(), "land", this::choosePlanet);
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
        getGame().changePosition(p, -flightDays);
        getGame().nextTurn();
        if (!getGame().getTurn().isEmpty()) {
            registerAction(getGame().getTurn().getFirst(), "land", this::choosePlanet);
        }
        return true;
    }
}
