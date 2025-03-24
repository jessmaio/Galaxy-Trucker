package it.polimi.ingsw.psp52.model;

public class AbandonedStationCard extends Card {
    private final int flightDays;
    private final List<Good> goods;
    private final int crewRequired;

    public AbandonedStationCard(String name, String icon, int level, int flightDays, int crewRequired, List<Good> goods) {
        super(name, icon, level);
        this.flightDays = flightDays;
        this.crewRequired = crewRequired;
        this.goods = goods;
    }

    private void takeStation(Game game, Player p){
        System.out.println("You have taken the Station !");
        for (Good g : goods){
            g.grant(p,1);
        }
        game.changePosition(p, flightDays);
    }

    @Override
    public void discover(Game game){
        for (Player p : game.getPlayers()){
            if (choice(p)) { //Viene chiesto al giocatore se vuole la carta
                Crew crew = new Crew(CrewType.ANY, 1);
                if (crewRequired <= crew.count(p)){
                    takeStation(game, p);
                    break;
                }
                else {
                    System.out.println("You have not enough Crew to go to the Station !");
                }
            }
        }
    }
}
