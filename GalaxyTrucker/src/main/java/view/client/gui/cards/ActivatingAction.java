package view.client.gui.cards;

import controller.client.ClientController;
import model.cards.Card;
import view.messages.Message;
import view.messages.ServerMessageType;
import view.messages.dto.ComponentChoice;

public class ActivatingAction extends DefaultAction {
    private ComponentChoice[] componentToActivate = null;

    public ActivatingAction(Card card) {
        super(card);
    }

    public void setComponentToActivate(ComponentChoice[] componentToActivate) {
        this.componentToActivate = componentToActivate;
    }

    @Override
    public void execute() {
        if (componentToActivate != null) {
            Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                    new Message<>(card.getCardActionBaseName() + "activate-components", componentToActivate)
            );
            if (!response.getType().equals(ServerMessageType.ACK.name())) {
                System.out.println(response.getDescription());
                throw new IllegalStateException("Error: " + response.getDescription());
            }
        }
    }

    @Override
    public void executeII() {
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(card.getCardActionBaseName() + "activate-components", new ComponentChoice[0])
        );
        if (!response.getType().equals(ServerMessageType.ACK.name())) {
            System.out.println(response.getDescription());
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
