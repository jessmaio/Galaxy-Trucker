package it.polimi.ingsw.psp52.controller.client.pages.gui;

import it.polimi.ingsw.psp52.model.GameLevel;

import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import it.polimi.ingsw.psp52.view.messages.dto.GameInfo;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.util.StringConverter;

import java.util.Arrays;
import java.util.Map;


public class GuiLobbyPageController extends GuiPageController {

    private final ObservableList<GameInfo> observableGamesList = FXCollections.observableArrayList();

    @FXML private ComboBox<GameLevel> newGameLevel;
    @FXML private TextField newGameField;
    @FXML private ComboBox<GameLevel> filterGameList;
    @FXML private ListView<GameInfo> gameListView;

    @FXML private Label status_label;

    private final GuiLobbyPage lobby = new GuiLobbyPage();

    @FXML
    public void initialize() {
        super.setContentRoot(this.contentRoot);

        setupComboBoxes();
        setupGameListView();

        filterGameList.getSelectionModel().selectedItemProperty()
                .addListener((observable, oldValue, newValue) -> {
                    GameInfo[] games = lobby.applyFilter(newValue);
                    Platform.runLater(() -> observableGamesList.setAll(games));
                    status_label.setText("Filtro applicato: " +
                            (newValue == null ? "TUTTI" : newValue.getLabel()));
                });

        lobby.updateGames();
    }

    @Override
    public void loadWithParams(Map<String, Object> params) {
        lobby.setCurrentGamesUpdate(-1);
        if (params.containsKey("games")) {
            try {
                GameInfo[] games = (GameInfo[]) params.get("games");
                lobby.setGamesList(Arrays.asList(games));
                observableGamesList.setAll(Arrays.asList(games));
            }
            catch (ClassCastException e) {
                // Do nothing
            }
        }
    }

    @Override
    public void forwardMessage(Message<?> message) {
        if (ServerMessageType.GAMES_UPDATE.name().equals(message.getType())) {
            Long gamesUpdate;
            try {
                gamesUpdate = (Long) message.getBody();
            }
            catch (ClassCastException e) {
                return;
            }
            if (gamesUpdate != null && lobby.needsUpdate(gamesUpdate)) {
                GameInfo[] games = lobby.updateGames();
                Platform.runLater(() -> observableGamesList.setAll(games));
            }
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
        String response = lobby.create(name, level);
        // switchPage("waitingRoom");
        if (response != null) {
            status_label.setText("Errore creazione partita: " + response);
        }
    }

    @FXML
    private void joinGameAction() {
        GameInfo selected = gameListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            status_label.setText("Seleziona prima una partita");
            return;
        }
        String response = lobby.join(selected.getGameId());
        // switchPage("waitingRoom");
        if (response != null) {
            status_label.setText("Errore join: " + response);
        }
    }

    private void setupComboBoxes() {
        newGameLevel.getItems().setAll(GameLevel.FIRST_FLIGHT, GameLevel.TWO);
        newGameLevel.setConverter(new GameLevelStringConverter("Select Level"));

        filterGameList.getItems().setAll(GameLevel.FIRST_FLIGHT, GameLevel.TWO);
        filterGameList.getItems().addFirst(null);
        filterGameList.getSelectionModel().select(0);
        filterGameList.setConverter(new GameLevelStringConverter("Filter"));

        // Aesthetic adjustments
        double comboBoxWidth = 150;
        newGameLevel.setPrefWidth(comboBoxWidth);
        filterGameList.setPrefWidth(comboBoxWidth);
    }

    private void setupGameListView() {
        gameListView.setItems(observableGamesList);
        gameListView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(GameInfo gi, boolean empty) {
                super.updateItem(gi, empty);
                if (empty || gi == null) {
                    setGraphic(null);
                } else {
                    HBox row = new HBox(
                            new Label(String.format("%08d", gi.getGameId())),
                            new Label(gi.getGameName()),
                            new Label(gi.getLevel().getLabel()),
                            new Label(gi.getPlayerCount() + "/4")
                    );
                    row.setSpacing(20);
                    row.setPadding(new Insets(10));
                    setGraphic(row);
                }
            }
        });
    }

    private static class GameLevelStringConverter extends StringConverter<GameLevel> {
        private final String defaultLabel;

        public GameLevelStringConverter(String defaultLabel) {
            this.defaultLabel = defaultLabel;
        }

        @Override
        public String toString(GameLevel level) {
            return (level == null) ? defaultLabel : level.getLabel();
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
    }
}