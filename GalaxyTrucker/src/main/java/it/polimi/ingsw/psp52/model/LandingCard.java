package it.polimi.ingsw.psp52.model;

import java.util.List;

public class LandingCard extends Card {
    private final int flightDays;
    private final List<Planet> planets;

    public LandingCard(String name, String icon, int level, int flightDays, List<Planet> planets) {
        super(name, icon, level);
        this.flightDays = flightDays;
        this.planets = planets;
    }

    @Override
    public void discover(Game game) {
        for (Player p : game.getPlayers()) {
            for (Planet planet : planets) {
                if (!planet.isOccupied()) {
                    if (choice(p)) { //Se il giocatore sceglie il pianeta
                        for (Good goods : planet.getGoods()){
                            goods.grant(p,1);
                        }
                        game.changePosition(p, flightDays);
                        planet.setOccupied(true);
                        break;
                    }
                }
            }
        }
    }


}
