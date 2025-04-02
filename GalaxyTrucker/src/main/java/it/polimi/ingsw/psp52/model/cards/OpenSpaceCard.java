package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.model.GameLevel;
import it.polimi.ingsw.psp52.model.Player;
import it.polimi.ingsw.psp52.model.resources.Crew;
import it.polimi.ingsw.psp52.model.resources.CrewType;

public class OpenSpaceCard extends Card {
    public OpenSpaceCard(String name, String icon, GameLevel level) {
        super(name, icon, level);
    }

    private OpenSpaceCard(OpenSpaceCard card) {
        super(card);
    }

    @Override
    public Card copy() {
        return new OpenSpaceCard(this);
    }

    @Override
    public void discover(Game game){
        for (Player p : game.getPlayers()){
            int enginePower = p.getController().getEngines().stream().mapToInt(e -> e.getEnginePower(p)).sum();
            if (enginePower > 0) {
                Crew brownAlien = new Crew(CrewType.BROWN_ALIEN, 2);
                enginePower += brownAlien.count(p);
            }
            if (enginePower == 0) {
                p.abandonTrip();
            }
            else {
                game.changePosition(p, enginePower);
            }
        }
    }
}
