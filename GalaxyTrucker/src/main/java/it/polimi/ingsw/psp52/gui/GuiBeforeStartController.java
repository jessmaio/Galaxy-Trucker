package it.polimi.ingsw.psp52.gui;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.model.Game;

import it.polimi.ingsw.psp52.view.messages.dto.GameInfo;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.util.Duration;

public class GuiBeforeStartController extends GuiPageController {

    @FXML private ListView<GameInfo> gameListView;
    @FXML private Label gameName;
    @FXML private ListView<String> playersListView;
    @FXML private Label status_label;

    GuiBeforeStart model = new GuiBeforeStart();

    @FXML
    public void initialize() {
        super.setContentRoot(this.contentRoot);

        Game currentGame = ClientController.getInstance().getCurrentGame();
        if (currentGame == null) {
            status_label.setText("ERROR: No game found");
            return;
        }
        //ClientController.getInstance().getClientView().addMessageListener(this::onServerMessage);

        gameName.setText(currentGame.getGameName());
        model.refreshPlayers(currentGame);
        playersListView.setItems(model.getPlayers());
        //Games List, for now doesn't update (problem with server handler)
        gameListView.setItems(model.getGames());
        //TODO: All games present in the server, worth it ?
        /*
        gameListView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(GameInfo gi, boolean empty) {
                super.updateItem(gi, empty);
                if (empty || gi == null) {
                    setText(null);
                } else {
                    setText(String.format("%08d  %s  %s  %d/4",
                            gi.getGameId(),
                            gi.getGameName(),
                            gi.getLevel().getLabel(),
                            gi.getPlayerCount()));
                }
            }
        });*/
        //TODO: Game is not updated, I need to ask the Server
        //Every 2 seconds, refresh the players list
        Timeline polling = new Timeline(new KeyFrame( Duration.seconds(1), e -> {
                new Thread(() -> {
                    model.refreshPlayers(ClientController.getInstance().getCurrentGame());
                    javafx.application.Platform.runLater(() -> {
                        playersListView.setItems(model.getPlayers());
                    });
                }).start();
                }));
        polling.setCycleCount(Animation.INDEFINITE);
        polling.play();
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
/*
* public void onServerMessage(Message<?> message) {
        if (message.getType().equals(ServerMessageType.GAME_MODEL.name())) {
            Game updatedGame = (Game) message.getBody();
            ClientController.getInstance().setCurrentGame(updatedGame);

            Platform.runLater(() -> {
                model.refreshPlayers(updatedGame);
                playersListView.setItems(model.getPlayers());
            });
        }
    }
* */
