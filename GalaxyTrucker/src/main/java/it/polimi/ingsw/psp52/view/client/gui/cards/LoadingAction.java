package it.polimi.ingsw.psp52.view.client.gui.cards;

import it.polimi.ingsw.psp52.model.cards.Card;

public class LoadingAction extends DefaultActionCard{

    public LoadingAction(Card card){
        super(card);
    }

    @Override
    public void execute() {
        // No specific action needed for activating
    }

    @Override
    public String getButtonLabel() {
        return "COMFIRM";
    }

    @Override
    public String getIIButtonLabel() {
        return "UNLOAD ";
    }

}
