package view.server;

import view.client.network.ClientRemoteView;
import view.messages.Message;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface ServerRemoteInterface extends Remote {
    void registerClient(ClientRemoteView client) throws RemoteException;

    Message<?> pushMessage(Message<?> message, ClientRemoteView sender) throws RemoteException;

    void ping(ClientRemoteView sender) throws RemoteException;
}

