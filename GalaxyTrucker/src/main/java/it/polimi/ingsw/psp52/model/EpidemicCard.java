package it.polimi.ingsw.psp52.model;

public class EpidemicCard extends Card{
    public EpidemicCard(String name, String icon, int level) {
        super(name, icon, level);
    }

    /*
    METODO x individuare cabine adiacenti ?

            if (cabin next.to cabin){
        System.out.println("You have been infected by the epidemic !");
        p.crew.revoke(p, 1); for each cabin next.to cabin

    */

    @Override
    public void discover(Game game){
        for (Player p : game.getPlayers()){
            //TODO:
        }

    }
}
