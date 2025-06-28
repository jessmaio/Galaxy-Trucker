package it.polimi.ingsw.psp52.controller.client.pages.gui;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.model.User;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import it.polimi.ingsw.psp52.view.messages.dto.UserCredentials;

import java.util.HashMap;
import java.util.Map;

public class GuiAccessPage {

    public String login(UserCredentials credentials) {
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>("users/login", credentials));
        if (response.getType().equals(ServerMessageType.USER.name())) {
            User user = (User) response.getBody();
            ClientController.getInstance().setUser(user);
            return play();
        }
        else {
            return response.getDescription();
        }
    }

    public String signup(UserCredentials credentials) {
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>("users/signup", credentials));
        if (response.getType().equals(ServerMessageType.USER.name())) {
            User user = (User) response.getBody();
            ClientController.getInstance().setUser(user);
            return play();
        }
        else {
            return response.getDescription();
        }
    }

    public String play() {
        Message <?> response = ClientController.getInstance().getClientView().sendMessage(new Message<>("play", null));
        Map<String, Object> params = new HashMap<>();
        if (response.getType().equals(ServerMessageType.GAMES.name())) {
            params.put("games", response.getBody());
            ClientController.getInstance().getPagesManager().loadPage("lobby", params);
        }
        else if (response.getType().equals(ServerMessageType.GAME_MODEL.name())) {
            Game game = (Game) response.getBody();
            params.put("game", game);
            ClientController.getInstance().getPagesManager().loadPage("game/" + game.getPhase().name().toLowerCase(), params);
        }
        return null;
    }
}
