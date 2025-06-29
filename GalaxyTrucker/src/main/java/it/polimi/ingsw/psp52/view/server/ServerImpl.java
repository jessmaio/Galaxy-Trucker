package it.polimi.ingsw.psp52.view.server;

import it.polimi.ingsw.psp52.Server;
import it.polimi.ingsw.psp52.view.client.network.ClientRemoteView;
import it.polimi.ingsw.psp52.view.messages.Message;

import java.rmi.RemoteException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ServerImpl implements ServerRemoteInterface {
    private final Map<ClientRemoteView, RmiView> clientViews = new ConcurrentHashMap<>();

    private final int syncTime = 1;

    public ServerImpl() {
        // Checks for disconnects
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(() -> {
            System.out.println("Starting RMI views connection check");
            synchronized (clientViews) {
                int viewsSizeBefore = clientViews.size();
                boolean removed = clientViews.entrySet()
                        .removeIf(entry -> !entry.getValue().isActive() ||
                                System.currentTimeMillis() - entry.getValue().getLastPingTime() > Server.getTimeout()
                        );
                if (removed) {
                    System.out.printf("Removed %d inactive RMI views: \n", viewsSizeBefore - clientViews.size());
                }
            }
            System.out.println("RMI views connection check finished");
        }, syncTime, syncTime, TimeUnit.MINUTES);
    }

    @Override
    public void registerClient(ClientRemoteView client) throws RemoteException {
        System.out.println("New RMI client registered");
        RmiView rmiView = new RmiView(client);
        clientViews.put(client, rmiView);
    }

    @Override
    public Message<?> pushMessage(Message<?> message, ClientRemoteView sender) throws RemoteException {
        System.out.println("Received message: " + message);
        RmiView view;
        synchronized (clientViews){
            view = clientViews.get(sender);
        }
        if (view != null) {
            return view.handleMessage(message);
        }
        else {
            return null;
        }
    }

    @Override
    public void ping(ClientRemoteView sender) throws RemoteException {
        RmiView view;
        synchronized (clientViews) {
            view = clientViews.get(sender);
        }
        System.out.println("Ping received from user: " + (view != null ? (view.getUser() != null ? view.getUser().getUsername() : "null") : "null"));
        if (view != null) {
            view.updateLastPing();
        }
    }
}

