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

    public ObservableList<GameInfo> getGames() {
        return games;
    }

    public void create(String name, GameLevel level) {
        GameInfo info = new GameInfo(name, level);
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>("games/new", info));
        if (!response.getType().equals(ServerMessageType.GAME_MODEL.name())) {
            throw new IllegalStateException("Create failed: " + response.getDescription());
        }
        Game game = (Game) response.getBody();
        ClientController.getInstance().setCurrentGame(game);
    }

    public void join(long gameId) {
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>("games/join", gameId));
        if (!response.getType().equals(ServerMessageType.GAME_MODEL.name())) {
            throw new IllegalStateException("Join failed: " + response.getDescription());
        }
        Game game = (Game) response.getBody();
        ClientController.getInstance().setCurrentGame(game);
    }
    // TODO: implement auto update of games list
    // When changing with filters it updates the list of games present
    public void updateGames() {
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>("games/list", filterLevel));
        if (response.getType().equals(ServerMessageType.GAMES.name())) {
            GameInfo[] arg = (GameInfo[]) response.getBody();
            games.setAll(arg);
        } else {
            throw new IllegalStateException("Update failed: " + response.getDescription());
        }
    }

    public void applyFilter(GameLevel level) {
        this.filterLevel = level;
        updateGames();
    }
}
