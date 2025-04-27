package it.polimi.ingsw.psp52.view.client.network;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.view.messages.Message;

public abstract class ClientView {
    public abstract Message<?> sendMessage(Message<?> message);

    public void receiveMessage(Message<?> message) {
        ClientController.getInstance().pushMessage(message);
    }

    public abstract void close();
}
