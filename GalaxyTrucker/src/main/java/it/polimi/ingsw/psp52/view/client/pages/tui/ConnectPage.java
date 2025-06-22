package it.polimi.ingsw.psp52.view.client.pages.tui;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.util.console.ConsoleUtils;
import it.polimi.ingsw.psp52.view.client.commands.Command;
import it.polimi.ingsw.psp52.view.client.network.ClientView;
import it.polimi.ingsw.psp52.view.client.network.ClientViewRmi;
import it.polimi.ingsw.psp52.view.client.network.ClientViewSocket;
import it.polimi.ingsw.psp52.view.messages.Message;

import java.util.HashMap;
import java.util.Map;

public class ConnectPage extends TUIPage {
    public ConnectPage() {
        super();
        commands.add(new Command("connect", "Connects to the server using the specified protocol", this::connect));
    }

    @Override
    public void renderSpecific(Map<String, Object> params) {
        if (params != null && params.containsKey("disconnected")) {
            ConsoleUtils.printToAndRestore("""
                GALAXY TRUCKER
                
                Lost server connection: reconnect or change server
                """, 1, 1);
        }
        else {
            ConsoleUtils.printToAndRestore("""
                GALAXY TRUCKER
                
                Connect to the server
                """, 1, 1);
        }
    }

    @Override
    public void forwardMessage(Message<?> message) {

    }

    // Commands
    @Override
    protected void help(String[] args) {
        int commandsSize = commands.size();
        int startIndex = ConsoleUtils.getHeight() - 1 - commandsSize;
        int maxCommandLength = commands.stream().mapToInt(c -> c.command().length()).max().orElse(0);
        int padding = maxCommandLength + 4;
        for (Command c : commands) {
            String line = String.format("%-" + padding + "s%s", c.command(), c.description());
            ConsoleUtils.printToAndRestore(line, startIndex, 1);
            startIndex++;
        }
    }

    private void connect(String[] args) {
        if (args.length == 0) {
            printCommandResult("SYNTAX: connect [ rmi | tcp ] [ host:port ]");
            return;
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
    }
}
