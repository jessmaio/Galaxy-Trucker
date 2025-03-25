package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.model.GameLevel;
import it.polimi.ingsw.psp52.model.Player;

public class OpenSpaceCard extends Card {
    public OpenSpaceCard(String name, String icon, GameLevel level) {
        super(name, icon, level);
    }

    @Override
    public void discover(Game game){
        for (Player p : game.getPlayers()){
            int enginePower = p.getController().getEngines().stream().mapToInt(e -> e.getEnginePower(p)).sum();
            if (enginePower == 0) {
                p.abandonTrip();
            }
            else {
                game.changePosition(p, enginePower);
            }
        }
    }
}
