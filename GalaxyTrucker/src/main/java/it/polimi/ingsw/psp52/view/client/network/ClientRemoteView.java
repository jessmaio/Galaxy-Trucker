package it.polimi.ingsw.psp52.view.client.network;

import it.polimi.ingsw.psp52.view.messages.Message;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface ClientRemoteView extends Remote {
    Message<?> pushMessage(Message<?> message) throws RemoteException;
    void pullMessage(Message<?> message) throws RemoteException;
    void ping() throws RemoteException;
}
