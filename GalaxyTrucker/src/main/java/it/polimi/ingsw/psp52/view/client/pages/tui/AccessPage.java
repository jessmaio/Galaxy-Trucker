package it.polimi.ingsw.psp52.view.client.pages.tui;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.model.User;
import it.polimi.ingsw.psp52.view.client.commands.Command;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import it.polimi.ingsw.psp52.view.messages.dto.UserCredentials;
import it.polimi.ingsw.psp52.util.console.ConsoleUtils;
import it.polimi.ingsw.psp52.view.messages.Message;

import java.util.HashMap;
import java.util.Map;

public class AccessPage extends TUIPage {
    public AccessPage() {
        super();
        commands.add(new Command("login", "Logs in to the specified account", this::login));
        commands.add(new Command("signup", "Creates a new account", this::signup));
    }

    @Override
    public void renderSpecific(Map<String, Object> params) {
        ConsoleUtils.printToAndRestore("""
                GALAXY TRUCKER
                
                Log in or sign up
                """, 1, 1);
    }

    @Override
    public void forwardMessage(Message<?> message) {
        printCommandResult(message.getDescription());
    }

    @Override
    protected void help(String[] args) {
        int commandsSize = commands.size();
        int startIndex = ConsoleUtils.getHeight() - 1 - commandsSize;
        int maxCommandLength = commands.stream().mapToInt((c) -> c.command().length()).max().orElse(0);
        for (Command c : commands) {
            int tabsNumber = (maxCommandLength - c.command().length()) / 4 + 1;
            ConsoleUtils.printToAndRestore(String.format("%s%s%s", c.command(), "\t".repeat(Math.max(0, tabsNumber)), c.description()),
                    startIndex, 1);
            startIndex++;
        }
    }

    private void login(String[] args) {
        if (args.length != 2) {
            printCommandResult("SYNTAX: login <username> <password>");
            return;
        }
        String username = args[0];
        String password = args[1];
        UserCredentials credentials = new UserCredentials(username, password);
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(new Message<>("users/login", credentials));
        if (response.getType().equals(ServerMessageType.USER.name())) {
            User user = (User) response.getBody();
            ClientController.getInstance().setUser(user);
            ClientController.getInstance().getPagesManager().loadPage("play", new HashMap<>());
        }
        else {
            printCommandResult(response.getDescription());
        }
    }

    private void signup(String[] args) {
        if (args.length != 2) {
            printCommandResult("SYNTAX: signup <username> <password>");
            return;
        }
        String username = args[0];
        String password = args[1];
        UserCredentials credentials = new UserCredentials(username, password);
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(new Message<>("users/signup", credentials));
        if (response.getType().equals(ServerMessageType.USER.name())) {
            User user = (User) response.getBody();
            ClientController.getInstance().setUser(user);
            ClientController.getInstance().getPagesManager().loadPage("play", new HashMap<>());
        }
        else {
            printCommandResult(response.getDescription());
        }
    }
}
