package view.client.gui.cards;

import controller.client.ClientController;
import model.cards.Card;
import view.messages.Message;
import view.messages.ServerMessageType;
import view.messages.dto.ResourceTransaction;

import java.util.List;

public class LoadingAction extends DefaultAction{

    private ResourceTransaction[] resourceTransactions = null;

    public LoadingAction(Card card){
        super(card);
    }

    public void setResourceTransactions(ResourceTransaction[] resourceTransactions) {
        this.resourceTransactions = resourceTransactions;
    }

    @Override
    public void execute() {
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(card.getCardActionBaseName() + "resources-transaction", resourceTransactions));
        if (!response.getType().equals(ServerMessageType.ACK.name())) {
            throw new IllegalStateException("Error: " + response.getDescription());
        }
    }

    @Override
    public String getButtonLabel() {
        return "CONFIRM";
    }

    @Override
    public String getIIButtonLabel() {
        return "UNLOAD";
    }

}
