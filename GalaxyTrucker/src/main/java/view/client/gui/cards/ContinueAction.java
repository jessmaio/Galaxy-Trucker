package view.client.gui.cards;

import controller.client.ClientController;
import model.cards.Card;
import view.messages.Message;
import view.messages.ServerMessageType;

public class ContinueAction extends DefaultAction{

    public ContinueAction(Card card) {
        super(card);
    }

    @Override
    public void execute(){
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(card.getCardActionBaseName() + "continue", null)
        );
        if (!response.getType().equals(ServerMessageType.ACK.name())) {
            throw new IllegalStateException("Error: " + response.getDescription());
        }
    }

    @Override
    public String getButtonLabel() {
        return "CONTINUE";
    }
}
