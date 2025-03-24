package it.polimi.ingsw.psp52.model;

public class CombatZoneCard extends Card {
    private final int flightDays;
    private final int resourceLoss;
    private final List<IncomingFire> cannons;

    public CombatZoneCard(String name, String icon, int level, int flightDays, int resourceLoss, List<IncomingFire> cannons) {
        super(name, icon, level);
        this.flightDays = flightDays;
        this.resourceLoss = resourceLoss;
        this.cannons = cannons;
    }

    private Player crewCriterion(Game game){
        Crew crew = new Crew(CrewType.ANY, 1);
        Player target = null;
        float min = Float.MAX_VALUE;
        for (Player p : game.getPlayers()) {
            float amount = crew.count(p);
            if (amount < min) {
                target = p;
                min = amount;
            }
        }
        return target;
    }

    private Player engineCriterion(Game game){
        float min = Float.MAX_VALUE;
        Player target = null;
        for (Player p : game.getPlayers()) {
            float amount = p.getEnginepower();
            if (amount < min) {
                target = p;
                min = amount;
            }
        }
        return target;
    }

    private Player fireCriterion(Game game){
        float min = Float.MAX_VALUE;
        Player target = null;
        for (Player p : game.getPlayers()) {
            float amount = p.getFirepower();
            if (amount < min) {
                target = p;
                min = amount;
            }
        }
        return target;
    }

    private void giveFlightDays(Game game, Player p){
        game.changePosition(p, flightDays);
    }

    private void revokeCrew(Game game, Player p){
        Crew c = new Crew(CrewType.ANY, 1);
        c.revoke(p, resourceLoss);
    }

    private void revokeGoods(Game game, Player p){
        Good g = new Good(GoodType.ANY);
        g.revoke(p, resourceLoss);
    }

    private void fireShots(Game game, Player p){
        for (IncomingFire cannon : cannons) {
            int fireLine = game.rollDice(p);
            cannon.fire(fireLine, p);
        }
    }

    @Override
    public void discover(Game game){
        if (game.getPlayers().length == 1) {
            System.out.println("Zona ignorata");
            return;
        }
        if(getLevel() == 0){ //Volo di prova
            Player p = crewCriterion(game);
            giveFlightDays(game, p);
            p = engineCriterion(game);
            revokeCrew(game, p);
            p = fireCriterion(game);
            fireShots(game, p);
        }
        else{ //Volo di livello II
            Player p = fireCriterion(game);
            giveFlightDays(game, p);
            p = engineCriterion(game);
            revokeGoods(game, p);
            p = crewCriterion(game);
            fireShots(game, p);
        }
    }

}

