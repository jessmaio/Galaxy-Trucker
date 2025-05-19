package it.polimi.ingsw.psp52.gui;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.util.console.ConsoleUtils;
import it.polimi.ingsw.psp52.view.client.network.ClientView;
import it.polimi.ingsw.psp52.view.client.network.ClientViewRmi;
import it.polimi.ingsw.psp52.view.client.network.ClientViewSocket;
import it.polimi.ingsw.psp52.view.messages.Message;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public class GuiConnectPage {

    protected final HashMap<String, Function<String[], Boolean>> commands = new HashMap<>();

    public HashMap<String, Function<String[], Boolean>> getCommands() {
        return commands;
    }
    public GuiConnectPage() {
        commands.put("connect", this::connect);
        commands.put("test", this::test);
    }

    public boolean connect(String[] args) {
        boolean rmi = args[0].equals("rmi");
        // Force RMI connection
        String host = "localhost";
        Integer port = rmi ? 1099 : 54321;
        /*
        if (args.length == 2) {
            String[] parts = args[1].split(":");
            host = parts[0];
            if (parts.length == 2) {
                port = Integer.parseInt(parts[1]);
            }
        }

         */
        ClientView clientView;
        if (rmi) {
            clientView = new ClientViewRmi(host, port);
        }
        else {
            clientView = new ClientViewSocket(host, port);
        }
        ClientController.getInstance().setClientView(clientView);
        ClientController.getInstance().getPagesManager().loadPage("access", new HashMap<>());
        return true;
    }

    private boolean test(String[] args) {
        return false;
    }
}
