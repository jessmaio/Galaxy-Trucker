package it.polimi.ingsw.psp52.model;

public class SlaversCards extends Card {
    private final int flightDays;
    private final int requiredFirepower;
    private final int credits;
    private final int crewLoss;

    public SlaversCards(String name, String icon, int level, int flightDays, int requiredFirepower, int credits, int crewLoss) {
        super(name, icon, level);
        this.flightDays = flightDays;
        this.requiredFirepower = requiredFirepower;
        this.credits = credits;
        this.crewLoss = crewLoss;
    }

    private void victory(Player p, Game game){
        System.out.println("Hai sconfitto gli schiavisti!");
        game.changePosition(p, flightDays);
        p.addCredits(credits);
    }

    private void defeat(Player p, Game game){
        System.out.println("Hai perso la battaglia !");
        Crew crew = new Crew(CrewType.ANY, 1);
        crew.revoke(p, crewLoss);
    }

    @Override
    public void discover(Game game){
        for (Player p : game.getPlayers()){
            if (p.getFirepower() >= requiredFirepower){
                victory(p, game);
                break;
            }
            else defeat(p, game);
        }
    }

}
