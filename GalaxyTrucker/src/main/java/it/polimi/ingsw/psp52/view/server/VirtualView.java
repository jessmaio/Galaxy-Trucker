package it.polimi.ingsw.psp52.view.server;

import it.polimi.ingsw.psp52.controller.server.MessageDispatcher;
import it.polimi.ingsw.psp52.controller.server.AccessController;
import it.polimi.ingsw.psp52.model.User;
import it.polimi.ingsw.psp52.view.messages.Message;

public abstract class VirtualView {
    private User user;

    private final MessageDispatcher dispatcher = new MessageDispatcher();

    private long lastPingTime;

    private boolean active;

    public VirtualView() {
        dispatcher.registerAllHandlers(AccessController.getInstance().getDispatcher());
        active = true;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public MessageDispatcher getDispatcher() {
        return dispatcher;
    }

    public long getLastPingTime() {
        return lastPingTime;
    }

    public boolean isActive() {
        return active;
    }

    public boolean isInactive() {
        return !active;
    }

    public Message<?> handleMessage(Message<?> message) {
        return dispatcher.handleIncoming(this, message);
    }

    public abstract boolean sendMessage(Message<?> message);

    public void updateLastPing() {
        this.lastPingTime = System.currentTimeMillis();
    }

    public void handleDisconnect() {
        active = false;
        if (user != null && user.getPlayer() != null) {
            user.getPlayer().setConnected(false);
        }
    }

    public abstract void reset();
}
