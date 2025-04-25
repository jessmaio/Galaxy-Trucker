package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.model.GameLevel;
import it.polimi.ingsw.psp52.model.Player;
import it.polimi.ingsw.psp52.view.server.VirtualView;
import it.polimi.ingsw.psp52.view.messages.Message;

import java.io.Serializable;
import java.util.function.BiFunction;

public abstract class Card implements Serializable {
    private transient String cardActionBaseName;

    private final String name;
    private final String icon;
    private final GameLevel level;

    // Only set when card is being used
    private transient Game game;

    public Card(String name, String icon, GameLevel level) {
        this.cardActionBaseName = "card/";

        this.name = name;
        this.icon = icon;
        this.level = level;
        this.game = null;
    }

    protected Card(Card card) {
        this.cardActionBaseName = card.getCardActionBaseName();

        this.name = card.getName();
        this.icon = card.getIcon();
        this.level = card.getLevel();
        this.game = null;
    }

    public abstract Card copy();

    public String getCardActionBaseName() {
        return cardActionBaseName;
    }

    public void setCardActionBaseName(String cardActionBaseName) {
        this.cardActionBaseName = cardActionBaseName;
    }

    public String getName() {
        return name;
    }

    public String getIcon() {
        return icon;
    }

    public GameLevel getLevel() {
        return level;
    }

    protected Game getGame() {
        return game;
    }

    public void discover(Game game) {
        this.game = game;
    }

    protected <Req, Res> void registerAction(Player player,
                                             String name,
                                             BiFunction<VirtualView, Req, Message<Res>> handler,
                                             Class<Req> requestType,
                                             Class<Res> responseType) {
        player.getUser().getVirtualView()
                .getDispatcher().registerHandler(cardActionBaseName + name, handler, requestType, responseType);
    }
}
