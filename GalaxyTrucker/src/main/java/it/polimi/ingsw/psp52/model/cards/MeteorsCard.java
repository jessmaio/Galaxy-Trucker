package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.model.GameLevel;
import it.polimi.ingsw.psp52.model.Player;

import java.util.ArrayList;
import java.util.List;

public class MeteorsCard extends Card {
    private final List<IncomingFire> meteors;

    public MeteorsCard(String name, String icon, GameLevel level, List<IncomingFire> meteors) {
        super(name, icon, level);
        this.meteors = meteors;
    }

    private MeteorsCard(MeteorsCard card) {
        super(card);
        this.meteors = new ArrayList<>();
        for (IncomingFire incomingFire : card.meteors) {
            this.meteors.add(incomingFire.copy());
        }
    }

    @Override
    public Card copy() {
        return new MeteorsCard(this);
    }

    private List<IncomingFire> getMeteors() {
        return meteors;
    }

    @Override
    public void discover(Game game) {
        for (IncomingFire meteor : meteors) {
            int fireLine = game.getPlayers().getFirst().getController().throwDice();
            meteor.setFile(fireLine);
            for (Player p : game.getPlayers()){
                meteor.fire(p);
            }
        }
    }
}
