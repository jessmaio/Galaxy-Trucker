package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.model.GameLevel;
import it.polimi.ingsw.psp52.model.resources.Good;
import it.polimi.ingsw.psp52.model.Player;

import java.util.List;

public class PlanetsCard extends Card {
    private final int flightDays;
    private final List<Planet> planets;

    public PlanetsCard(String name, String icon, GameLevel level, int flightDays, List<Planet> planets) {
        super(name, icon, level);
        this.flightDays = flightDays;
        this.planets = planets;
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
}
