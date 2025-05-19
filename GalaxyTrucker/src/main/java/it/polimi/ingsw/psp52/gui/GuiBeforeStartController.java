package it.polimi.ingsw.psp52.gui;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.view.messages.dto.GameInfo;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;

import java.util.HashMap;

public class GuiBeforeStartController extends GuiPageController {

    @FXML private ListView<GameInfo> gameListView;
    @FXML private Label gameName;
    @FXML private ListView<String> playersListView;
    @FXML private Label status_label;

    private GuiLobby model = new GuiLobby();
    @FXML
    public void initialize() {
        //gameName = ClientController.getInstance().getUser()getGameName();
        gameListView.setItems(model.getGames());
        gameListView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(GameInfo gi, boolean empty) {
                super.updateItem(gi, empty);
                if (empty || gi == null) {
                    setText(null);
                } else {
                    setText(String.format("%08d  %s  [%s]  %d/4",
                            gi.getGameId(),
                            gi.getGameName(),
                            gi.getLevel().name().toLowerCase(),
                            gi.getPlayerCount()));
                }
            }
        });
    }

    @FXML
    private void abandon() {
        //ClientController.getInstance().getClientView().sendMessage(new Message<>(gamePhase.name() + "/exit", null));
        try{
        ClientController.getInstance().getPagesManager().loadPage("lobby", new HashMap<>());
        switchPage("lobby");
        } catch (Exception e) {
            e.printStackTrace();
            status_label.setText("ERROR " + e.getMessage());
        }
    }

    @FXML
    private void startAdventure() {}
}
