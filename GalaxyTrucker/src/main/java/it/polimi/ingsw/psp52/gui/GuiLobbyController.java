package it.polimi.ingsw.psp52.gui;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.model.GameLevel;

import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import it.polimi.ingsw.psp52.view.messages.dto.GameInfo;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.StringConverter;


public class GuiLobbyController extends GuiPageController {

    @FXML private ChoiceBox<GameLevel> newGameLevel;
    @FXML private TextField newGameField;

    @FXML private ChoiceBox<GameLevel> filterGameList;
    @FXML private ListView<GameInfo> gameListView;

    @FXML private Label status_label;

    private final GuiLobby model = new GuiLobby();

    @FXML
    public void initialize() {
        super.setContentRoot(this.contentRoot);

        // ChoiceBox fulfillment
        newGameLevel.getItems().setAll(GameLevel.values());
        filterGameList.getItems().setAll((GameLevel[]) GameLevel.values());
        filterGameList.getItems().add(0, null); // opzione “All”
        filterGameList.getSelectionModel().select(0);
        StringConverter<GameLevel> levelConverter = new StringConverter<>() {
            @Override
            public String toString(GameLevel level) {
                return (level == null) ? "Select Level" : level.getLabel();
            }

            @Override
            public GameLevel fromString(String string) {
                for (GameLevel level : GameLevel.values()) {
                    if (level.getLabel().equals(string)) {
                        return level;
                    }
                }
                return null;
            }
        };

        newGameLevel.setConverter(levelConverter);
        filterGameList.setConverter(levelConverter);

        // ListView set up: ID, name, level, players
        gameListView.setItems(model.getGames());
        gameListView.setCellFactory(lv -> new ListCell<>(){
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
        });

        // Synch filters
        filterGameList.getSelectionModel().selectedItemProperty()
                .addListener((obs, oldV, newV) -> {
                    model.applyFilter(newV);
                    status_label.setText("Filtro applicato: " +
                            (newV == null ? "TUTTI" : newV.getLabel()));
                });
        // push from Server
        ClientController.getInstance().getClientView().addGuiListener(this::onServerMessage);
        model.updateGames();
    }

    private void onServerMessage(Message<?> message) {
        if (ServerMessageType.GAMES.name().equals(message.getType())) {
            GameInfo[] arg = (GameInfo[]) message.getBody();
            Platform.runLater(() -> model.getGames().setAll(arg));
        }
        else if (ServerMessageType.GAMES_UPDATE.name().equals(message.getType())) {
            // Someone created or joined a game
            Platform.runLater(model::updateGames);
        }

    }

    @FXML
    private void createGameAction() {
        String name = newGameField.getText().trim();
        GameLevel level = newGameLevel.getValue();
        if (name.isEmpty() || level == null) {
            status_label.setText("Completa nome e livello per creare");
            return;
        }
        try {
            model.create(name, level);
            switchPage("waitingRoom");
        } catch (Exception e) {
            e.printStackTrace();
            status_label.setText("Errore creazione partita: " + e.getMessage());
        }
    }

    @FXML
    private void joinGameAction() {
        GameInfo selected = gameListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            status_label.setText("Seleziona prima una partita");
            return;
        }
        try {
            model.join(selected.getGameId());
            switchPage("waitingRoom");
        } catch (Exception e) {
            status_label.setText("Errore join: " + e.getMessage());
        }
    }
}

