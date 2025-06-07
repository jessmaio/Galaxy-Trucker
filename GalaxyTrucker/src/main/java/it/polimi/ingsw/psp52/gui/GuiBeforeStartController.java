package it.polimi.ingsw.psp52.gui;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.model.Game;

import it.polimi.ingsw.psp52.model.GamePhase;
import it.polimi.ingsw.psp52.model.User;
import javafx.application.Platform;
import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.io.IOException;

public class GuiBeforeStartController extends GuiPageController {

    @FXML private Label gameName;
    @FXML private VBox playersList;
    @FXML private Label status_label;
    @FXML private Button startAdventure;
    private final ObservableList<String> players = FXCollections.observableArrayList();
    private Game currentGame;
    private boolean gameStarted = false;
    private boolean isHost = false;
    GuiBeforeStart beforeStart = new GuiBeforeStart();

    @FXML
    public void initialize() {
        super.setContentRoot(this.contentRoot);

        players.addListener((ListChangeListener<String>) change -> {
            playersList.getChildren().clear();
            for (String player : players) {
                Label playerLabel = new Label(player);
                playersList.getChildren().add(playerLabel);
            }
        });

        currentGame = ClientController.getInstance().getCurrentGame();
        if (currentGame == null) {
            status_label.setText("ERROR: No game found");
            return;
        }
        startAdventure.setDisable(true);
        User host = currentGame.getActivePlayers().getFirst().getUser();
        isHost = host.equals(ClientController.getInstance().getUser());
        if (!isHost) {
            status_label.setText("Waiting for " + host.getUsername() + " to start the game...");
        }
        gameName.setText(currentGame.getGameName());
        beforeStart.refreshPlayers(currentGame);
        players.setAll(beforeStart.getPlayers());

        startListeningForGameUpdates(currentGame);
    }

    @Override
    protected void handleGameUpdate(Game gameUpdate) {
        ClientController.getInstance().setCurrentGame(gameUpdate);
        this.currentGame = gameUpdate;
        if (gameUpdate.getPhase() != GamePhase.BEFORE_START && !gameStarted) {
            Platform.runLater(() -> {
                try {
                    gameStarted = true;
                    switchPage("BuildPage");
                } catch (IOException e) {
                    e.printStackTrace();
                    status_label.setText("ERROR switching to BuildPage: " + e.getMessage());
                }
            });
        }else{
            beforeStart.refreshPlayers(gameUpdate);
            Platform.runLater(() -> {
                players.setAll(beforeStart.getPlayers());
                if (isHost) {
                    int n = gameUpdate.getActivePlayers().size();
                    startAdventure.setDisable(n < 2);
                    if (n < 2) {
                        status_label.setText("Waiting for at least 2 players to start the game...");
                    } else {
                        status_label.setText("Click 'Start' to begin!");
                    }
                }
            });
        }
    }

    @FXML
    private void exitAction() {
        try{
            beforeStart.exit();
            switchPage("lobby");
        } catch (Exception e) {
            e.printStackTrace();
            status_label.setText("ERROR " + e.getMessage());
        }
    }

    @FXML
    private void startAdventure() {
        try{
            beforeStart.startAdventure();
        } catch (Exception e) {
            e.printStackTrace();
            status_label.setText("ERROR " + e.getMessage());
        }
    }
}
