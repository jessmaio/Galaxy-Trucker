package it.polimi.ingsw.psp52.controller.client.pages.gui;

import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.model.Player;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import javafx.application.Platform;
import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.util.Map;

public class GuiBeforeStartPageController extends GuiPageController {

    @FXML private Label gameName;
    @FXML private VBox playersList;
    @FXML private Label status_label;
    @FXML private Button startGame;
    private final ObservableList<Player> players = FXCollections.observableArrayList();
    GuiBeforeStartPage beforeStart = new GuiBeforeStartPage();

    @FXML
    public void initialize() {
        super.setContentRoot(this.contentRoot);

        players.addListener((ListChangeListener<Player>) change -> {
            playersList.getChildren().clear();
            for (Player player : players) {
                Label playerLabel = new Label(player.getUser().getUsername());
                playersList.getChildren().add(playerLabel);
            }
        });
    }

    @Override
    public void loadWithParams(Map<String, Object> params) {
        beforeStart.setCurrentGameSerial(-1);
        if (params.containsKey("game")) {
            Game game;
            try {
                game = (Game) params.get("game");
            }
            catch (ClassCastException e) {
                return;
            }
            beforeStart.setGame(game);
            startGame.setDisable(true);
            if (!beforeStart.isHost()) {
                status_label.setText("Waiting for " + beforeStart.getHost().getUsername() + " to start the game...");
            }
            gameName.setText(beforeStart.getGame().getGameName());
            players.setAll(beforeStart.getGame().getPlayers());
        }
    }

    @Override
    public void forwardMessage(Message<?> message) {
        if (message.getType().equals(ServerMessageType.GAME_MODEL.name())) {
            Game game;
            try {
                game = (Game) message.getBody();
            }
            catch (ClassCastException e) {
                return;
            }
            if (game != null && beforeStart.needsUpdate(game.getSerial())) {
                Platform.runLater(() -> {
                    beforeStart.setGame(game);
                    players.setAll(beforeStart.getGame().getPlayers());
                    if (beforeStart.isHost()) {
                        int n = beforeStart.getGame().getActivePlayers().size();
                        startGame.setDisable(n < 2);
                        if (n < 2) {
                            status_label.setText("Waiting for at least 2 players to start the game...");
                        }
                        else {
                            status_label.setText("Click 'Start' to begin!");
                        }
                    }
                });
            }
        }
    }

    @FXML
    private void exitAction() {
        try {
            beforeStart.exit();
        }
        catch (Exception e) {
            status_label.setText(e.getMessage());
        }
    }

    @FXML
    private void startAdventure() {
        try {
            beforeStart.startAdventure();
        }
        catch (Exception e) {
            status_label.setText(e.getMessage());
        }
    }
}
