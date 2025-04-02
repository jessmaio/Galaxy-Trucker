package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.resources.Crew;
import it.polimi.ingsw.psp52.model.resources.CrewType;

public class AbandonedShipCard extends Card {
    private final int flightDays;
    private final int credits;
    private final int crewLost;

    public AbandonedShipCard(String name, String icon, GameLevel level, int flightDays, int credits, int crewLost) {
        super(name, icon, level);
        this.flightDays = flightDays;
        this.credits = credits;
        this.crewLost = crewLost;
    }

    private AbandonedShipCard(AbandonedShipCard card) {
        super(card);
        this.flightDays = card.flightDays;
        this.credits = card.credits;
        this.crewLost = card.crewLost;
    }

    @Override
    public Card copy() {
        return new AbandonedShipCard(this);
    }

    public int getFlightDays() {
        return flightDays;
    }

    public int getCredits() {
        return credits;
    }

    public int getCrewLost() {
        return crewLost;
    }

    @Override
    public void discover (Game game) {
        for (Player p : game.getPlayers()) {
            Crew crew = new Crew(CrewType.ANY, 0);
            if (crew.count(p) > crewLost) {
                if (p.getController().chooseToUse(this)) { //TODO: viene chiesto al giocatore (in ordine di rotta) se vuole la carta
                    crew.revoke(p, crewLost);
                    p.creditsTransaction(credits);
                    game.changePosition(p, -flightDays);
                    break;
                }
            }
            else {
                System.out.println("You have not enough Crew to take the Ship!");
            }
        }
    }
}
