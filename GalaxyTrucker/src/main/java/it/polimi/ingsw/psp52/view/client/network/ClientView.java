package it.polimi.ingsw.psp52.view.client.network;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.view.messages.Message;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public abstract class ClientView {
    private final ScheduledExecutorService scheduler;

    protected static final int defaultConnectionTimeout = 5;

    public ClientView() {
        this.scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(() -> {
            try {
                sendPingMessage();
            } catch (Exception e) {
                close();
                ClientController.getInstance().setClientView(null);
                Map<String, Object> params = new HashMap<>();
                params.put("disconnected", true);
                ClientController.getInstance().getPagesManager().loadPage("connect", params);
                close();
            }
        }, defaultConnectionTimeout / 2, defaultConnectionTimeout / 2, TimeUnit.SECONDS);
    }

    public abstract Message<?> sendMessage(Message<?> message);

    public void receiveMessage(Message<?> message) {
        ClientController.getInstance().pushMessage(message);
        for (Consumer<Message<?>> l : guiListeners) {
            l.accept(message);
        }
    }

    public abstract void sendPingMessage() throws Exception;

    public void close() {
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdownNow();
        }
    }
}
