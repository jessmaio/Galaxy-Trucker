package it.polimi.ingsw.psp52.view.client.pages.tui;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.model.User;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import it.polimi.ingsw.psp52.view.messages.dto.UserCredentials;
import it.polimi.ingsw.psp52.util.console.ConsoleUtils;
import it.polimi.ingsw.psp52.view.messages.Message;

import java.util.HashMap;
import java.util.Map;

public class AccessPage extends TUIPage {
    public AccessPage() {
        super();
        commands.put("login", this::login);
        commands.put("signup", this::signup);
    }

    @Override
    public void renderSpecific(Map<String, Object> params) {
        ConsoleUtils.printTo("""
                GALAXY TRUCKER
                
                Log in or create a new account
                """, 1, 1);
    }

    @Override
    public void forwardMessage(Message<?> message) {
        printCommandResult(message.getDescription());
    }

    private boolean login(String[] args) {
        if (args.length != 2) {
            printCommandResult("SYNTAX: login <username> <password>");
            return false;
        }
        String nickname = args[0];
        String password = args[1];
        UserCredentials credentials = new UserCredentials(nickname, password);
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(new Message<>("users/login", credentials));
        if (response.getType().equals(ServerMessageType.USER.name())) {
            User user = (User) response.getBody();
            ClientController.getInstance().setUser(user);
            ClientController.getInstance().getPagesManager().loadPage("play", new HashMap<>());
            return true;
        }
        else {
            printCommandResult(response.getDescription());
            return false;
        }
    }

    private boolean signup(String[] args) {
        if (args.length != 2) {
            printCommandResult("SYNTAX: signup <username> <password>");
            return false;
        }
        String nickname = args[0];
        String password = args[1];
        UserCredentials credentials = new UserCredentials(nickname, password);
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(new Message<>("users/signup", credentials));
        if (response.getType().equals(ServerMessageType.USER.name())) {
            User user = (User) response.getBody();
            ClientController.getInstance().setUser(user);
            ClientController.getInstance().getPagesManager().loadPage("play", new HashMap<>());
            return true;
        }
        else {
            printCommandResult(response.getDescription());
            return false;
        }
    }
}
