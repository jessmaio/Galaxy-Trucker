package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.model.GameLevel;
import it.polimi.ingsw.psp52.model.Player;
import it.polimi.ingsw.psp52.model.Tile;
import it.polimi.ingsw.psp52.model.components.Component;

public class StardustCard extends Card {
    public StardustCard(String icon, GameLevel level) {
        super("Stardust", icon, level);

        this.setCardActionBaseName("card/stardust/");
    }

    private StardustCard(StardustCard card) {
        super(card);

        this.setCardActionBaseName("card/stardust/");
    }

    @Override
    public Card copy() {
        return new StardustCard(this);
    }

    @Override
    public void discover(Game game) {
        super.discover(game);
        for (int i = game.getActivePlayers().size() - 1; i >= 0; i--) {
            Player p = game.getActivePlayers().get(i);
            int flightDays = p.getController().countExposedConnectors();
            game.changePosition(p, -flightDays);
        }
        game.getController().nextGamePhase();
    }
}
