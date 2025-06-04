package it.polimi.ingsw.psp52.gui;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.model.GameLevel;

import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import it.polimi.ingsw.psp52.view.messages.dto.GameInfo;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.util.StringConverter;


public class GuiLobbyController extends GuiPageController {

    @FXML private ComboBox<GameLevel> newGameLevel;
    @FXML private TextField newGameField;
    // long selected;
    @FXML private ComboBox<GameLevel> filterGameList;
    @FXML private ListView<GameInfo> gameListView;

    @FXML private Label status_label;

    private final GuiLobby beforeStart = new GuiLobby();

    @FXML
    public void initialize() {
        super.setContentRoot(this.contentRoot);

        // ComboBox fulfillment
        newGameLevel.getItems().setAll(GameLevel.FIRST_FLIGHT, GameLevel.TWO);
        newGameLevel.setConverter(new StringConverter<>() {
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
        });

        filterGameList.getItems().setAll(GameLevel.FIRST_FLIGHT, GameLevel.TWO);
        filterGameList.getItems().add(0, null); // opzione “All”
        filterGameList.getSelectionModel().select(0);
        filterGameList.setConverter(new StringConverter<>() {
            @Override
            public String toString(GameLevel level) {
                return (level == null) ? "Filter" : level.getLabel();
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
        });

        // ListView set up: ID, name, level, players
        gameListView.setItems(beforeStart.getGames());
        gameListView.setCellFactory(lv -> new ListCell<>(){
            @Override
            protected void updateItem(GameInfo gi, boolean empty) {
                super.updateItem(gi, empty);
                if (empty || gi == null) {
                    setGraphic(null);
                } else {
                    Label idLabel = new Label(String.format("%08d", gi.getGameId()));
                    Label nameLabel = new Label(gi.getGameName());
                    Label levelLabel = new Label(gi.getLevel().getLabel());
                    Label playersLabel = new Label(gi.getPlayerCount() + "/4");

                    HBox row = new HBox(idLabel, nameLabel, levelLabel, playersLabel);
                    row.setSpacing(20);
                    row.setPadding(new Insets(10));

                    setGraphic(row);

                }
            }
        });

        // Synch filters
        filterGameList.getSelectionModel().selectedItemProperty()
                .addListener((obs, oldV, newV) -> {
                    beforeStart.applyFilter(newV);
                    status_label.setText("Filtro applicato: " +
                            (newV == null ? "TUTTI" : newV.getLabel()));
                });
        // push from Server
        ClientController.getInstance().getClientView().addGuiListener(this::onServerMessage);
        beforeStart.updateGames();

        // Aesthetic adjustments
        double comboBoxWidth = 150;
        newGameLevel.setPrefWidth(comboBoxWidth);
        filterGameList.setPrefWidth(comboBoxWidth);
    }

    private void onServerMessage(Message<?> message) {
        if (ServerMessageType.GAMES.name().equals(message.getType())) {
            GameInfo[] arg = (GameInfo[]) message.getBody();
            Platform.runLater(() -> beforeStart.getGames().setAll(arg));
        }
        else if (ServerMessageType.GAMES_UPDATE.name().equals(message.getType())) {
            // Someone created or joined a game
            Platform.runLater(beforeStart::updateGames);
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
            beforeStart.create(name, level);
            switchPage("waitingRoom");
        } catch (Exception e) {
            e.printStackTrace();
            status_label.setText("Errore creazione partita: " + e.getMessage());
        }
    }

    @FXML
    private void joinGameAction() {
        GameInfo selected = gameListView.getSelectionModel().getSelectedItem();
        //this.selected = selected.getGameId();
        if (selected == null) {
            status_label.setText("Seleziona prima una partita");
            return;
        }
        try {
            beforeStart.join(selected.getGameId());
            switchPage("waitingRoom");
        } catch (Exception e) {
            status_label.setText("Errore join: " + e.getMessage());
        }
    }
}

