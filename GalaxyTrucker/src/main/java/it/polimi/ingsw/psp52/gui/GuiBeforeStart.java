package it.polimi.ingsw.psp52.gui;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.model.GamePhase;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class GuiBeforeStart {
    private ObservableList<String> players = FXCollections.observableArrayList();

    public ObservableList<String> getPlayers() {
        return players;
    }

    public void refreshPlayers(Game currentGame) {
        players.clear();
        if (currentGame == null) return;
        currentGame.getPlayers().forEach(p -> players.add(p.getUser().getUsername()));
    }

    public void exit(){
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(GamePhase.BEFORE_START.name() + "/exit", null));
        if (response.getType().equals(ServerMessageType.ERROR.name())) {
            throw new IllegalStateException("Error: " + response.getDescription());
        }
        // Now the server is in PLAY PAGE, not present in GUI, so skip it to Lobby
        ClientController.getInstance().getClientView().sendMessage(
                new Message<>("play", null));
    }

    public void startAdventure(){
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(GamePhase.BEFORE_START.name() + "/start", null));
        if (response.getType().equals(ServerMessageType.ERROR.name())) {
            throw new IllegalStateException("Error: " + response.getDescription());
        }
    }
}