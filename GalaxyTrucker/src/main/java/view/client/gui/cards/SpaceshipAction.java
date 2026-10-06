package view.client.gui.cards;

import model.cards.Card;

public class SpaceshipAction extends DefaultAction {

    public SpaceshipAction(Card card) {
        super(card);
    }

    @Override
    public String getButtonLabel() {
        return "CHOOSE";
    }
}
