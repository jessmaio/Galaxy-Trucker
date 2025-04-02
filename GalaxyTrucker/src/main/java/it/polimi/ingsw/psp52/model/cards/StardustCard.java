package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.model.GameLevel;
import it.polimi.ingsw.psp52.model.Player;
import it.polimi.ingsw.psp52.model.Tile;
import it.polimi.ingsw.psp52.model.components.Component;

public class StardustCard extends Card {
    public StardustCard(String name, String icon, GameLevel level) {
        super(name, icon, level);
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
        for (Player p : game.getPlayers()) {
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
