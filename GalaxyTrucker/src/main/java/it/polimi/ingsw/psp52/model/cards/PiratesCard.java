package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.model.GameLevel;
import it.polimi.ingsw.psp52.model.Player;
import it.polimi.ingsw.psp52.model.resources.Crew;
import it.polimi.ingsw.psp52.model.resources.CrewType;

import java.util.ArrayList;
import java.util.List;

public class PiratesCard extends Card {
    private final int flightDays;
    private final int requiredFirepower;
    private final int credits;
    private final List<IncomingFire> incomingFire;

    public PiratesCard(String name, String icon, GameLevel level, int flightDays, int requiredFirepower, int credits, List<IncomingFire> incomingFire) {
        super(name, icon, level);
        this.flightDays = flightDays;
        this.requiredFirepower = requiredFirepower;
        this.credits = credits;
        this.incomingFire = incomingFire;
    }

    private PiratesCard(PiratesCard card) {
        super(card);
        this.flightDays = card.getFlightDays();
        this.requiredFirepower = card.getRequiredFirepower();
        this.credits = card.getCredits();
        this.incomingFire = new ArrayList<>();
        for (IncomingFire fire : card.getIncomingFire()) {
            this.incomingFire.add(fire.copy());
        }
    }

    @Override
    public Card copy() {
        return new PiratesCard(this);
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

    public List<IncomingFire> getIncomingFire() {
        return incomingFire;
    }

    @Override
    public void discover(Game game) {
        for (Player p : game.getPlayers()) {
            double firepower = p.getController().getCannons().stream().mapToDouble(c -> c.getFirepower(p)).sum();
            if (firepower > 0) {
                Crew purpleAlien = new Crew(CrewType.PURPLE_ALIEN, 2);
                firepower += purpleAlien.count(p);
            }
            if (firepower > requiredFirepower) {
                game.changePosition(p, -flightDays);
                p.creditsTransaction(credits);
                break;
            }
            else if (firepower < requiredFirepower) {
                for (IncomingFire shot : incomingFire) {
                    shot.setFile(p.getController().throwDice());
                    shot.fire(p);
                }
            }
            else {
                // Nothing happens
            }
        }
    }
}
