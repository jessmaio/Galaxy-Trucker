package it.polimi.ingsw.psp52.view.client.gui.cards;

import it.polimi.ingsw.psp52.model.cards.Card;

public class EventActionCard extends DefaultActionCard {

    public EventActionCard(Card card) {
        super(card);
    }

    @Override
    public String getButtonLabel() {
        return "GO";
    }
    @Override
    public String getIIButtonLabel() {
        return "ACTIVATE";
    }
}
