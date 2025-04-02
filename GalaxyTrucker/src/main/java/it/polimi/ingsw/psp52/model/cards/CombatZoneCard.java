package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.resources.Crew;
import it.polimi.ingsw.psp52.model.resources.CrewType;
import it.polimi.ingsw.psp52.model.resources.Good;
import it.polimi.ingsw.psp52.model.resources.GoodType;

import java.util.ArrayList;
import java.util.List;

public class CombatZoneCard extends Card {
    private final int flightDays;
    private final int resourceLoss;
    private final List<IncomingFire> incomingFire;

    public CombatZoneCard(String name, String icon, GameLevel level, int flightDays, int resourceLoss, List<IncomingFire> incomingFires) {
        super(name, icon, level);
        this.flightDays = flightDays;
        this.resourceLoss = resourceLoss;
        this.incomingFire = incomingFires;
    }

    private CombatZoneCard(CombatZoneCard card) {
        super(card);
        this.flightDays = card.getFlightDays();
        this.resourceLoss = card.getResourceLoss();
        this.incomingFire = new ArrayList<>();
        for (IncomingFire incomingFire : card.getIncomingFire()) {
            this.incomingFire.add(incomingFire.copy());
        }
    }

    @Override
    public Card copy() {
        return new CombatZoneCard(this);
    }

    public int getFlightDays() {
        return flightDays;
    }

    public int getResourceLoss() {
        return resourceLoss;
    }

    public List<IncomingFire> getIncomingFire() {
        return incomingFire;
    }

    private Player crewCriterion(List<Player> players) {
        Crew crew = new Crew(CrewType.ANY, 0);
        Player target = null;
        int min = Integer.MAX_VALUE;
        for (Player p : players) {
            int amount = crew.count(p);
            if (amount < min) {
                target = p;
                min = amount;
            }
        }
        return target;
    }

    private Player enginePowerCriterion(List<Player> players) {
        int min = Integer.MAX_VALUE;
        Player target = null;
        for (Player p : players) {
            int enginePower = p.getController().getEngines().stream().mapToInt(e -> e.getEnginePower(p)).sum();
            if (enginePower > 0) {
                Crew brownAlien = new Crew(CrewType.BROWN_ALIEN, 2);
                enginePower += brownAlien.count(p);
            }
            if (enginePower < min) {
                target = p;
                min = enginePower;
            }
        }
        return target;
    }

    private Player firepowerCriterion(List<Player> players) {
        float min = Float.MAX_VALUE;
        Player target = null;
        for (Player p : players) {
            float firepower = (float) p.getController().getCannons().stream().mapToDouble(c -> c.getFirepower(p)).sum();
            if (firepower > 0) {
                Crew purpleAlien = new Crew(CrewType.PURPLE_ALIEN, 2);
                firepower += purpleAlien.count(p);
            }
            if (firepower < min) {
                target = p;
                min = firepower;
            }
        }
        return target;
    }

    private void giveFlightDays(Game game, Player p) {
        game.changePosition(p, flightDays);
    }

    private void revokeCrew(Player p) {
        Crew c = new Crew(CrewType.ANY, 1);
        c.revoke(p, resourceLoss);
    }

    private void revokeGoods(Player p) {
        Good g = new Good(GoodType.BLUE);
        g.revoke(p, resourceLoss);
    }

    private void fireShots(Player p) {
        for (IncomingFire shot : incomingFire) {
            int fireLine = p.getController().throwDice();
            shot.setFile(fireLine);
            shot.fire(p);
        }
    }

    @Override
    public void discover(Game game) {
        if (game.getPlayers().size() == 1) {
            return;
        }
        if (getGameLevel() == GameLevel.FIRST_FLIGHT) { // Volo di prova
            Player p = crewCriterion(game.getPlayers());
            giveFlightDays(game, p);
            p = enginePowerCriterion(game.getPlayers());
            revokeCrew(p);
            p = firepowerCriterion(game.getPlayers());
            fireShots(p);
        }
        else { // Volo di livello II
            Player p = firepowerCriterion(game.getPlayers());
            giveFlightDays(game, p);
            p = enginePowerCriterion(game.getPlayers());
            revokeGoods(p);
            p = crewCriterion(game.getPlayers());
            fireShots(p);
        }
    }

}

