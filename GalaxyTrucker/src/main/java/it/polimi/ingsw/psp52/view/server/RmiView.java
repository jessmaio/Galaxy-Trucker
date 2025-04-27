package it.polimi.ingsw.psp52.view.server;

import it.polimi.ingsw.psp52.view.client.network.ClientRemoteView;
import it.polimi.ingsw.psp52.view.messages.Message;

import java.io.IOException;
import java.rmi.RemoteException;

public class RmiView extends VirtualView {
    private final ClientRemoteView client;

    public RmiView(ClientRemoteView client) {
        super();
        this.client = client;
    }

    @Override
    public boolean sendMessage(Message<?> message) {
        try {
            client.pullMessage(message);
            return true;
        } catch (RemoteException e) {
            return false;
        }
    }

    @Override
    public void reset() {
        // Do nothing
    }
}
