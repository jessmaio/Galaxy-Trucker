package it.polimi.ingsw.psp52.gui;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.model.Game;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

public class GuiBeforeStartController extends GuiPageController {

    @FXML private Label gameName;
    @FXML private ListView<String> playersListView;
    @FXML private Label status_label;
    private Game currentGame;
    GuiBeforeStart model = new GuiBeforeStart();

    @FXML
    public void initialize() {
        super.setContentRoot(this.contentRoot);
        Game currentGame = ClientController.getInstance().getCurrentGame();
        if (currentGame == null) {
            status_label.setText("ERROR: No game found");
            return;
        }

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
