package it.polimi.ingsw.psp52.view.client.gui.cards;

import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.model.Player;
import it.polimi.ingsw.psp52.model.cards.Card;

public class DefaultActionCard implements CardAction {
    protected final Card card;

    public DefaultActionCard() {
        this.card = null;
    }
    public DefaultActionCard(Card card) {
        this.card = card;
    }

    @Override
    public void execute(Game g, Player p){
    }

    @Override
    public String getButtonLabel() {
        return "APPLY";
    }

    @Override
    public String getIIButtonLabel() {
        return null;
    }

    public String getCardActionBaseName() {
        return card != null ? card.getCardActionBaseName() : null;
    }
}
