package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.model.GameLevel;
import it.polimi.ingsw.psp52.model.resources.Good;
import it.polimi.ingsw.psp52.model.Player;

import java.util.ArrayList;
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
    }

    private PlanetsCard(PlanetsCard card) {
        super(card);
        this.flightDays = card.flightDays;
        this.planets = new ArrayList<>();
        for (Planet planet : card.planets) {
            this.planets.add(planet.copy());
        }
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
        for (Player p : game.getPlayers()) {
            int choice = p.getController().chooseOne(planets.stream()
                    .filter(pl -> !pl.isOccupied())
                    .map(Planet::getIcon)
                    .toArray(String[]::new));
            if (choice != -1 && !planets.get(choice).isOccupied()) {
                planets.get(choice).setOccupied(true);
                for (Good goods : planets.get(choice).getGoods()){
                    goods.grant(p,1);
                }
                game.changePosition(p, -flightDays);
            }
        }
    }

    // choosePlanet
}
