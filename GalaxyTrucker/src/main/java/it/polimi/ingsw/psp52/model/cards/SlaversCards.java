package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.resources.Crew;
import it.polimi.ingsw.psp52.model.resources.CrewType;

public class SlaversCards extends Card {
    private final int flightDays;
    private final int requiredFirepower;
    private final int credits;
    private final int crewLost;

    public SlaversCards(String name, String icon, GameLevel level, int flightDays, int requiredFirepower, int credits, int crewLost) {
        super(name, icon, level);
        this.flightDays = flightDays;
        this.requiredFirepower = requiredFirepower;
        this.credits = credits;
        this.crewLost = crewLost;
    }

    private SlaversCards(SlaversCards card) {
        super(card);
        this.flightDays = card.flightDays;
        this.requiredFirepower = card.requiredFirepower;
        this.credits = card.credits;
        this.crewLost = card.crewLost;
    }

    @Override
    public Card copy() {
        return new SlaversCards(this);
    }

    public int getFlightDays() {
        return flightDays;
    }

    public int getRequiredFirepower() {
        return requiredFirepower;
    }

    public int getCredits() {
        return credits;
    }

    public int getCrewLost() {
        return crewLost;
    }

    @Override
    public void discover(Game game){
        for (Player p : game.getPlayers()){
            double firepower = p.getController().getCannons().stream().mapToDouble(c -> c.getFirepower(p)).sum();
            if (firepower > 0) {
                Crew purpleAlien = new Crew(CrewType.PURPLE_ALIEN, 2);
                firepower += purpleAlien.count(p);
            }
            if (firepower > requiredFirepower) {
                game.changePosition(p, flightDays);
                p.creditsTransaction(credits);
                break;
            }
            else if (firepower < requiredFirepower) {
                Crew crew = new Crew(CrewType.ANY, 0);
                crew.revoke(p, crewLost);
            }
            else {
                // Nothing happens
            }
        }
    }

}
