package it.polimi.ingsw.psp52.gui;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.model.User;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import it.polimi.ingsw.psp52.view.messages.dto.UserCredentials;


public class GuiAccessPage {

    public boolean login(String[] args) {
        String username = args[0];
        String password = args[1];
        UserCredentials credentials = new UserCredentials(username, password);
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>("users/login", credentials));
        if (response.getType().equals(ServerMessageType.USER.name())) {
            User user = (User) response.getBody();
            ClientController.getInstance().setUser(user);
            ClientController.getInstance().getClientView().sendMessage(
                    new Message<>("play", null));
            return true;
        }
        else {
            System.out.println("Login failed: " + response.getDescription());
            return false;
        }
    }

    public boolean signup(String[] args) {
        String username = args[0];
        String password = args[1];
        UserCredentials credentials = new UserCredentials(username, password);
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>("users/signup", credentials));
        if (response.getType().equals(ServerMessageType.USER.name())) {
            User user = (User) response.getBody();
            ClientController.getInstance().setUser(user);
            ClientController.getInstance().getClientView().sendMessage(
                    new Message<>("play", null));
            return true;
        }
        else {
            return false;
        }
    }
}
