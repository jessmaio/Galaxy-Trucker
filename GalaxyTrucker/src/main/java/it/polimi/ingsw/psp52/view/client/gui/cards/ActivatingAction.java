package it.polimi.ingsw.psp52.view.client.gui.cards;

import it.polimi.ingsw.psp52.model.cards.Card;

public class ActivatingAction extends DefaultActionCard {

    public ActivatingAction(Card card) {
        super(card);
    }

    @Override
    public void execute() {
        // No specific action needed for activating
    }

    @Override
    public String getButtonLabel() {
        return "ACTIVATE";
    }

    @Override
    public String getIIButtonLabel() {
        return "SKIP";
    }

}
