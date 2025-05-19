package it.polimi.ingsw.psp52.gui;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import it.polimi.ingsw.psp52.view.messages.dto.GameInfo;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.awt.*;

public class GuiBeforeStart {
    private final ObservableList<GameInfo> games = FXCollections.observableArrayList();
    private final ObservableList<String> players = FXCollections.observableArrayList();

    public ObservableList<GameInfo> getGames() {
        return games;
    }
    public ObservableList<String> getPlayers() {
        return players;
    }

    public void refreshPlayers(Game currentGame) {
        players.clear();
        if (currentGame == null) return;
        currentGame.getPlayers().forEach(p -> players.add(p.getUser().getUsername()));
    }

    public void abandon(){
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>("/exit", null));
        if (response.getType().equals(ServerMessageType.ERROR.name())) {
            throw new IllegalStateException("Error: " + response.getDescription());
        }
    }

    public void startAdventure(){
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>("/start", null));
        if (response.getType().equals(ServerMessageType.ERROR.name())) {
            throw new IllegalStateException("Error: " + response.getDescription());
        }
    }
}