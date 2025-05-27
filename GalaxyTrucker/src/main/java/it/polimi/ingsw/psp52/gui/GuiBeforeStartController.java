package it.polimi.ingsw.psp52.gui;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.model.Game;

import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.util.Duration;

public class GuiBeforeStartController extends GuiPageController {

    @FXML private Label gameName;
    @FXML private ListView<String> playersListView;
    @FXML private Label status_label;
    private Game currentGame;
    GuiBeforeStart model = new GuiBeforeStart();

    @FXML
    public void initialize() {
        super.setContentRoot(this.contentRoot);

        gameName.setText(currentGame.getGameName());
        model.refreshPlayers(currentGame);
        playersListView.setItems(model.getPlayers());

        startListeningForGameUpdates(currentGame);
    }

    @Override
    protected void handleGameUpdate(Game gameUpdate) {
        this.currentGame = gameUpdate;
        gameName.setText(gameUpdate.getGameName());
        model.refreshPlayers(gameUpdate);
    }

    @FXML
    private void abandon() {
        try{
            model.abandon();
            switchPage("lobby");
        } catch (Exception e) {
            e.printStackTrace();
            status_label.setText("ERROR " + e.getMessage());
        }
    }

    @FXML
    private void startAdventure() {
        try{
            model.startAdventure();
            switchPage("BuildPage_level2");
        } catch (Exception e) {
            e.printStackTrace();
            status_label.setText("ERROR " + e.getMessage());
        }
    }
}
