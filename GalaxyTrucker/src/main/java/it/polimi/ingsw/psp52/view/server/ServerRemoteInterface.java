package it.polimi.ingsw.psp52.view.server;

import it.polimi.ingsw.psp52.view.client.network.ClientRemoteView;
import it.polimi.ingsw.psp52.view.messages.Message;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface ServerRemoteInterface extends Remote {
    void registerClient(ClientRemoteView client) throws RemoteException;

    Message<?> pushMessage(Message<?> message, ClientRemoteView sender) throws RemoteException;

    void ping(ClientRemoteView sender) throws RemoteException;
}

