package view.client.gui.cards;

import controller.client.ClientController;
import model.cards.Card;
import view.messages.Message;
import view.messages.ServerMessageType;

public class ChoosingAction extends DefaultAction{

    public ChoosingAction(Card card) {
        super(card);
    }

    @Override
    public void execute(){
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(card.getCardActionBaseName() + "take", true)
        );
        if (!response.getType().equals(ServerMessageType.ACK.name())) {
            throw new IllegalStateException("Error: " + response.getDescription());
        }
    }

    @Override
    public void executeII(){
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(card.getCardActionBaseName() + "take", false)
        );
        if (!response.getType().equals(ServerMessageType.ACK.name())) {
            throw new IllegalStateException("Error: " + response.getDescription());
        }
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
