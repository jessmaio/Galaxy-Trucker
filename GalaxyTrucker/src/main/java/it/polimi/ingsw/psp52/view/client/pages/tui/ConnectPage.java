package it.polimi.ingsw.psp52.view.client.pages.tui;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.util.console.ConsoleUtils;
import it.polimi.ingsw.psp52.view.client.network.ClientView;
import it.polimi.ingsw.psp52.view.client.network.ClientViewRmi;
import it.polimi.ingsw.psp52.view.client.network.ClientViewSocket;
import it.polimi.ingsw.psp52.view.messages.Message;

import java.util.HashMap;
import java.util.Map;

public class ConnectPage extends TUIPage {
    public ConnectPage() {
        super();
        commands.put("connect", this::connect);
        commands.put("test", this::test);
    }

    @Override
    public void renderSpecific(Map<String, Object> params) {
        ConsoleUtils.printToAndRestore("""
                GALAXY TRUCKER
                
                Connect to the server
                """, 1, 1);
    }

    @Override
    public void forwardMessage(Message<?> message) {

    }

    // Commands
    private boolean connect(String[] args) {
        if (args.length == 0) {
            printCommandResult("SYNTAX: connect [ rmi | tcp ] [ host:port ]");
            return false;
        }
        boolean rmi = args[0].equals("rmi");
        String host = null;
        Integer port = null;
        if (args.length == 2) {
            String[] parts = args[1].split(":");
            host = parts[0];
            if (parts.length == 2) {
                port = Integer.parseInt(parts[1]);
            }
        }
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
        printCommandResult("OK");
        return false;
    }
}
