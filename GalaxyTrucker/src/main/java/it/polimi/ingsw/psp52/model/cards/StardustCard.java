package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.model.GameLevel;
import it.polimi.ingsw.psp52.model.Player;
import it.polimi.ingsw.psp52.model.Tile;
import it.polimi.ingsw.psp52.model.components.Component;

public class StardustCard extends Card {
    public StardustCard(String icon, GameLevel level) {
        super("Stardust", icon, level);
    }

    private StardustCard(StardustCard card) {
        super(card);
    }

    @Override
    public Card copy() {
        return new StardustCard(this);
    }

    @Override
    public void discover(Game game) {
        for (int i = game.getPlayers().size() - 1; i >= 0; i--) {
            Player p = game.getPlayers().get(i);
            int flightDays = 0;
            for (Tile[] tileRow : p.getSpaceship().getTiles()) {
                for (Tile tile : tileRow) {
                    Component component = tile.getComponent();
                    if (component != null) {
                        flightDays += component.getConnectors().values().stream()
                                .filter((c) -> c != null && c.isExposed())
                                .toList().size();
                    }
                }
            }
            game.changePosition(p, -flightDays);
        }
    }
}
