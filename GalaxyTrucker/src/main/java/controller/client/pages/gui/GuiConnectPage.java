package controller.client.pages.gui;

import controller.client.ClientController;
import view.ConnectionType;
import view.client.network.ClientView;
import view.client.network.ClientViewRmi;
import view.client.network.ClientViewSocket;

import java.util.HashMap;

public class GuiConnectPage {

    public String connect(ConnectionType connectionType, String host, Integer port) {
        ClientView clientView;
        try {
            if (connectionType == ConnectionType.RMI) {
                clientView = new ClientViewRmi(host, port);
            }
            else if (connectionType == ConnectionType.TCP) {
                clientView = new ClientViewSocket(host, port);
            }
            else {
                return "Invalid connection method: choose RMI or TCP";
            }
            ClientController.getInstance().setClientView(clientView);
            ClientController.getInstance().getPagesManager().loadPage("access", new HashMap<>());
            return null;
        }
        catch (Exception e) {
            return "Error connecting to server: " + e.getMessage();
        }
    }

}
