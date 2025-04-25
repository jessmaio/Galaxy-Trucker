package it.polimi.ingsw.psp52.view.server;

import it.polimi.ingsw.psp52.controller.MessageDispatcher;
import it.polimi.ingsw.psp52.model.User;
import it.polimi.ingsw.psp52.view.messages.Message;

public abstract class VirtualView {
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

    public Message<?> handleMessage(Message<?> message) {
        return dispatcher.handleIncoming(this, message);
    }

    public abstract boolean sendMessage(Message<?> message);
}
