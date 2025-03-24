package it.polimi.ingsw.psp52.model;

public class PiratsCard extends Card {
    private final int flightDays;
    private final int requiredFirepower;
    private final int credits;
    private final List<IncomingFire> cannons;

    public PiratsCard(String name, String icon, int level, int flightDays, int requiredFirepower, int credits, List<IncomingFire> cannons) {
        super(name, icon, level);
        this.flightDays = flightDays;
        this.requiredFirepower = requiredFirepower;
        this.credits = credits;
        this.cannons = cannons;
    }

    private void victory(Player p, Game game){
        System.out.println("Hai sconfitto i Pirati !");
        game.changePosition(p, flightDays);
        p.addCredits(credits);
    }

    private void defeat(Player p, Game game){
        System.out.println("Hai perso la battaglia !");
        for (IncomingFire cannon : cannons) {
            int fireLine = game.rollDice(p);
            cannon.fire(fireLine, p);
        }
    }

    @Override
    public void discover(Game game){
        for (Player p : game.getPlayers()){
            if (p.getFirepower() >= requiredFirepower){
                victory(p, game);
                break;
            }
            else{
                defeat(p, game);
            }
        }
    }

}
