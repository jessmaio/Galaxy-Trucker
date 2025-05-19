package it.polimi.ingsw.psp52.gui;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.model.GameLevel;
import it.polimi.ingsw.psp52.model.User;
import it.polimi.ingsw.psp52.view.client.network.ClientView;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import it.polimi.ingsw.psp52.view.messages.dto.GameInfo;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.ArrayList;
import java.util.List;

public class GuiLobby {

    private final ObservableList<GameInfo> games = FXCollections.observableArrayList();
    private GameLevel filterLevel = null;
    private int currentUpdate = -1;
    private final List<Game> gameList = new ArrayList<>();


    public ObservableList<GameInfo> getGames() {
        return games;
    }

    public void updateGames() {
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>("games/list", filterLevel));
        if (response.getType().equals(ServerMessageType.GAMES.name())) {
            GameInfo[] arr = (GameInfo[]) response.getBody();
            games.setAll(arr);
        } else {
            throw new IllegalStateException("Update failed: " + response.getDescription());
        }
    }

    public void applyFilter(GameLevel level) {
        this.filterLevel = level;
        updateGames();
    }

    public Game create(String[] args) {
        String name = args[0];
        String lvl = args[1];
        GameLevel level;
        try{
            level = GameLevel.valueOf(lvl.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid game level: " + lvl);
        }
        GameInfo info = new GameInfo(name, level);

        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>("games/new", info));
        if (response.getType().equals(ServerMessageType.GAME_MODEL.name())) {
            return (Game) response.getBody();
        } else {
            throw new IllegalStateException("Create failed: " + response.getDescription());
        }
    }

    public Game join(long gameId) {
        Message<?> resp = ClientController.getInstance().getClientView().sendMessage(
                new Message<>("games/join", gameId));
        if (resp.getType().equals(ServerMessageType.GAME_MODEL.name())) {
            return (Game) resp.getBody();
        }
        throw new IllegalStateException("Join failed: " + resp.getDescription());
    }
}
