package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.resources.Crew;
import it.polimi.ingsw.psp52.model.resources.CrewType;
import it.polimi.ingsw.psp52.model.resources.Good;

import java.util.List;

public class AbandonedStationCard extends Card {
    private final int flightDays;
    private final List<Good> goods;
    private final int crewRequired;

    public AbandonedStationCard(String icon, GameLevel level, int flightDays, int crewRequired, List<Good> goods) {
        super("AbandonedStation", icon, level);
        this.flightDays = flightDays;
        this.crewRequired = crewRequired;
        this.goods = goods;
    }

    private AbandonedStationCard(AbandonedStationCard card) {
        super(card);
        this.flightDays = card.getFlightDays();
        this.goods = card.getGoods();
        this.crewRequired = card.getCrewRequired();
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
    public void discover(Game game){
        for (Player p : game.getPlayers()){
            Crew crew = new Crew(CrewType.ANY, 1);
            if (crew.count(p) >= crewRequired) {
                if (p.getController().chooseToUse(this)) { //TODO: viene chiesto al giocatore (in ordine di rotta) se vuole la carta
                    for (Good g : goods){
                        g.grant(p,1);
                    }
                    game.changePosition(p, -flightDays);
                    break;
                }
                else {
                    System.out.println("You have not enough Crew to go to the Station !");
                }
            }
        }
    }
}
