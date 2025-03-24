package it.polimi.ingsw.psp52.model;

public class AbandonedShipCard extends Card {
    private final int flightDays;
    private final int credits;
    private final int crewLoss;

    public AbandonedShipCard(String name, String icon, int level, int flightDays, int credits, int crewLoss) {
        super(name, icon, level);
        this.flightDays = flightDays;
        this.credits = credits;
        this.crewLoss = crewLoss;
    }

    private void takeShip(Game game, Player p){
        System.out.println("You have taken the Ship !");
        Crew crew = new Crew(CrewType.ANY, 1);
        crew.revoke(p, crewLoss);
        p.addCredits(credits); //TODO: metodo x aggiungere crediti in Player
        game.changePosition(p, flightDays);
    }

    @Override
    public void discover (Game game){
        for (Player p : game.getPlayers()){
            if (choice(p)) { //TODO: viene chiesto al giocatore (in ordine di rotta) se vuole la carta
                Crew crew = new Crew(CrewType.ANY, 1);
                if (crew.count(p) == crewLoss){ 
                    takeShip(game, p);
                    break;
                }
                else {
                    System.out.println("You have not enough Crew to take the Ship !");
                }
            }
        }
    }

}
