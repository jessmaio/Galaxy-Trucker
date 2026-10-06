package view.client.gui.cards;

import model.cards.Card;

public class DefaultAction implements CardAction {
    protected Card card;

    public DefaultAction() {}

    public DefaultAction(Card card) {
        this.card = card;
    }

    @Override
    public void execute(){}

    @Override
    public void executeII(){}

    @Override
    public String getButtonLabel() {
        return null;
    }

    @Override
    public String getIIButtonLabel() {
        return null;
    }
}
