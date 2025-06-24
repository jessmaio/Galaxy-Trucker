package it.polimi.ingsw.psp52.view.client.gui.cards;

import it.polimi.ingsw.psp52.model.cards.Card;

public class DefaultActionCard implements CardAction {
    protected Card card;

    public DefaultActionCard() {
        this.card = null;
    }

    public DefaultActionCard(Card card) {
        this.card = card;
    }

    @Override
    public void execute(){
    }

    @Override
    public void executeII(){
    }

    @Override
    public void executeIII(){
    }

    @Override
    public String getButtonLabel() {
        return null;
    }

    @Override
    public String getIIButtonLabel() {
        return null;
    }

    @Override
    public String getIIIButtonLabel() {
        return null;
    }

}
