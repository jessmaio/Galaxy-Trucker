package it.polimi.ingsw.psp52.view.server;

import it.polimi.ingsw.psp52.controller.MessageDispatcher;
import it.polimi.ingsw.psp52.model.User;
import it.polimi.ingsw.psp52.view.server.messages.Message;

public class VirtualView {
    private User user;

    private final MessageDispatcher dispatcher = new MessageDispatcher();

    public VirtualView() {

    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        if (this.user == null) {
            this.user = user;
            user.setVirtualView(this);
        }
    }

    public MessageDispatcher getDispatcher() {
        return dispatcher;
    }

    public void receiveMessage(Message message) {
        dispatcher.handle(this, message);
    }

    public void sendMessage(Message message) {
        // TODO: send message
    }
}
