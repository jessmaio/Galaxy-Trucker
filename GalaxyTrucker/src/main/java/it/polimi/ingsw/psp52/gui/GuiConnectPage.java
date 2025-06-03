package it.polimi.ingsw.psp52.gui;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.view.client.network.ClientView;
import it.polimi.ingsw.psp52.view.client.network.ClientViewRmi;
import it.polimi.ingsw.psp52.view.client.network.ClientViewSocket;

public class GuiConnectPage {

    public boolean connect(String connectionType, String host, Integer port) {
        ClientController.getInstance().run(false);
        ClientView clientView;
        if (connectionType.equals("rmi")) {
            clientView = new ClientViewRmi(host, port);
        }
        else if (connectionType.equals("socket")) {
            clientView = new ClientViewSocket(host, port);
        }
        else {
            System.err.println("Invalid connection type. Use 'rmi' or 'socket'.");
            return false;
        }
        try{
            ClientController.getInstance().setClientView(clientView);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }


}
