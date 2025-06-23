package it.polimi.ingsw.psp52.view.client.gui.cards;

import it.polimi.ingsw.psp52.model.cards.Card;

public class FightActionCard extends DefaultActionCard {

    public FightActionCard(Card card) {
        super(card);
    }

    @Override
    public String getButtonLabel() {
        return "FIGHT";
    }

    @Override
    public String getIIButtonLabel() {
        return "ACTIVATE";
    }
}
