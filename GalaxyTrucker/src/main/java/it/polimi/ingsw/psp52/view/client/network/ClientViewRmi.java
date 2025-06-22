package it.polimi.ingsw.psp52.view.client.network;

import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import it.polimi.ingsw.psp52.view.server.ServerRemoteInterface;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;

public class ClientViewRmi extends ClientView implements ClientRemoteView {
    private static final String defaultHost = "localhost";
    private static final int defaultRMIPort = 1099;

    ServerRemoteInterface server;
    ClientRemoteView clientStub;

    public ClientViewRmi(String host, Integer port) {
        super();
        try {
            host = host == null ? defaultHost : host;
            port = port == null ? defaultRMIPort : port;
            if (port < 0 || port > 65535) {
                throw new RuntimeException("Invalid RMI port number");
            }
            Registry registry = LocateRegistry.getRegistry(host, port);
            this.server = (ServerRemoteInterface) registry.lookup("GalaxyTruckerRMI");
            this.clientStub = (ClientRemoteView) UnicastRemoteObject.exportObject(this, 0);
            server.registerClient(clientStub);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Message<?> sendMessage(Message<?> message) {
        return pushMessage(message);
    }

    @Override
    public Message<?> pushMessage(Message<?> message) {
        try {
            return server.pushMessage(message, clientStub);
        }
        catch (RemoteException e) {
            return new Message<>(ServerMessageType.ERROR, "Error calling server: " + e.getMessage(), e.getMessage());
        }
    }

    @Override
    public void pullMessage(Message<?> message) throws RemoteException {
        new Thread(() -> receiveMessage(message)).start();
    }

    @Override
    public void sendPingMessage() throws Exception {
        ping();
    }

    @Override
    public void ping() throws RemoteException {
        server.ping(clientStub);
    }

    @Override
    public void close() {
        super.close();
        clientStub = null;
        server = null;
    }
}
