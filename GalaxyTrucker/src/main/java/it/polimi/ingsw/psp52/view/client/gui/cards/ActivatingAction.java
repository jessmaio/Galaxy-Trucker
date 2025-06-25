package it.polimi.ingsw.psp52.view.client.gui.cards;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.model.cards.Card;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;

public class ActivatingAction extends DefaultActionCard {

    public ActivatingAction(Card card) {
        super(card);
    }

    @Override
    public void execute() {
        // No specific action needed for activating
    }

    @Override
    public void executeII() {
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(card.getCardActionBaseName() + "activate-components", null)
        );
        if (!response.getType().equals(ServerMessageType.ACK.name())) {
            throw new IllegalStateException("Error: " + response.getDescription());
        }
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
