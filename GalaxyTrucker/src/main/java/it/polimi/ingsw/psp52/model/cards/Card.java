package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.model.GameLevel;

public abstract class Card {
    private final String name;
    private final String icon;
    private final GameLevel level;

    public Card(String name, String icon, GameLevel level) {
        this.name = name;
        this.icon = icon;
        this.level = level;
    }

    protected Card(Card card) {
        this.name = card.getName();
        this.icon = card.getIcon();
        this.level = card.getGameLevel();
    }

    public abstract Card copy();

    public String getName() {
        return name;
    }

    public String getIcon() {
        return icon;
    }

    public GameLevel getGameLevel() {
        return level;
    }

    public abstract void discover(Game game);
}
