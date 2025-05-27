package it.polimi.ingsw.psp52.view.client.network;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.view.messages.Message;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

public abstract class ClientView {
    private final List<Consumer<Message<?>>> guiListeners = new CopyOnWriteArrayList<>();
    public abstract Message<?> sendMessage(Message<?> message);

    public void receiveMessage(Message<?> message) {
        ClientController.getInstance().pushMessage(message);
        for (Consumer<Message<?>> l : guiListeners) {
            l.accept(message);
        }
    }

    public abstract void close();

    public void addGuiListener(Consumer<Message<?>> listener) {
        guiListeners.add(listener);
    }
}
