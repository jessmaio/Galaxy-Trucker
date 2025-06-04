package it.polimi.ingsw.psp52.gui;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.model.Game;

import javafx.application.Platform;
import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class GuiBeforeStartController extends GuiPageController {

    @FXML private Label gameName;
    @FXML private VBox playersList;
    @FXML private Label status_label;
    private final ObservableList<String> players = FXCollections.observableArrayList();
    private Game currentGame;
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

        Game currentGame = ClientController.getInstance().getCurrentGame();
        if (currentGame == null) {
            status_label.setText("ERROR: No game found");
            return;
        }
        gameName.setText(currentGame.getGameName());
        beforeStart.refreshPlayers(currentGame);
        players.setAll(beforeStart.getPlayers());

        startListeningForGameUpdates(currentGame);
    }

    @Override
    protected void handleGameUpdate(Game gameUpdate) {
        this.currentGame = gameUpdate;
        gameName.setText(gameUpdate.getGameName());
        beforeStart.refreshPlayers(gameUpdate);
        Platform.runLater(() -> players.setAll(beforeStart.getPlayers()));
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
            switchPage("BuildPage_level2");
        } catch (Exception e) {
            e.printStackTrace();
            status_label.setText("ERROR " + e.getMessage());
        }
    }
}
