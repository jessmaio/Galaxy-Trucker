package it.polimi.ingsw.psp52.model;

public class OpenSpaceCard extends Card {
    public OpenSpaceCard(String name, String icon, int level) {
        super(name, icon, level);
    }

    @Override
    public void discover(Game game){
        for (Player p : game.getPlayers()){
            if (p.getEnginepower == 0) p.abandonTrip();
            else{
                int flightDays = p.getEnginepower();
                game.changePosition(p, -flightDays);
            }
        }
    }
}
