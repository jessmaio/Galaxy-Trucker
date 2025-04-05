package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.model.GameLevel;
import it.polimi.ingsw.psp52.model.Player;
import it.polimi.ingsw.psp52.model.components.Cabin;

import java.util.List;

public class EpidemicCard extends Card {
    public EpidemicCard(String icon, GameLevel level) {
        super("Epidemic", icon, level);
    }

    private EpidemicCard(EpidemicCard card) {
        super(card);
    }

    @Override
    public Card copy() {
        return new EpidemicCard(this);
    }

    @Override
    public void discover(Game game) {
        for (Player p : game.getPlayers()) {
            List<Cabin> cabins = p.getController().getCabins();
            while(!cabins.isEmpty()) {
                Cabin c1 = cabins.getFirst();
                if(!c1.getCrew().isEmpty()){
                    for (Cabin c2 : cabins) {
                        if (!c2.getCrew().isEmpty() && c1.isConnectedTo(c2)) {
                            c1.removeCrew(c1.getCrew().size() - 1);
                            c2.removeCrew(c2.getCrew().size() - 1);
                        }
                    }
                }
                cabins.remove(c1);
            }
        }
    }
}
