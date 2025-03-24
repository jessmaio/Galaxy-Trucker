package it.polimi.ingsw.psp52.model;

public class StardustCard extends Card {
    public StardustCard(String name, String icon, int level) {
        super(name, icon, level);
    }

    @Override
    public void discover(Game game){
        for (Player p : game.getPlayers()){
            int flightDays = p.getExposedconnectors();
            game.changePosition(p, flightDays);
        }
    }

}
