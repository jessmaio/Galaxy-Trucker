package it.polimi.ingsw.psp52.view.client.gui.cards;

import it.polimi.ingsw.psp52.model.cards.Card;

public class TakeActionCard extends DefaultActionCard {

    public TakeActionCard(Card card) {
        super(card);
    }

    @Override
    public String getButtonLabel() {
        return "TAKE";
    }

    @Override
    public String getIIButtonLabel() {
        return "PASS";
    }
}
