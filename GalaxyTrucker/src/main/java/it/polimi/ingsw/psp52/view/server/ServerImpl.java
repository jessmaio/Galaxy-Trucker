package it.polimi.ingsw.psp52.view.server;

import it.polimi.ingsw.psp52.controller.server.AccessController;
import it.polimi.ingsw.psp52.view.client.network.ClientRemoteView;
import it.polimi.ingsw.psp52.view.messages.Message;

import java.rmi.RemoteException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ServerImpl implements ServerRemoteInterface {
    private final Map<ClientRemoteView, RmiView> clientViews = new ConcurrentHashMap<>();

    @Override
    public void registerClient(ClientRemoteView client) throws RemoteException {
        System.out.println("New client registered.");
        RmiView rmiView = new RmiView(client);
        rmiView.getDispatcher().registerAllHandlers(AccessController.getInstance().getDispatcher());
        clientViews.put(client, rmiView);
    }

    @Override
    public Message<?> pushMessage(Message<?> message, ClientRemoteView sender) throws RemoteException {
        System.out.println("Received message: " + message);
        RmiView view = clientViews.get(sender);
        if (view != null) {
            return view.handleMessage(message);
        }
        else {
            return null;
        }
    }
}

