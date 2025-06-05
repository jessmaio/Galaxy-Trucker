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
    @FXML private ComboBox<GameLevel> filterGameList;
    @FXML private ListView<GameInfo> gameListView;

    @FXML private Label status_label;

    private final GuiLobby lobby = new GuiLobby();

    @FXML
    public void initialize() {
        super.setContentRoot(this.contentRoot);

        setupComboBoxes();
        setupGameListView();

        filterGameList.getSelectionModel().selectedItemProperty()
                .addListener((observable, oldValue, newValue) -> {
                    lobby.applyFilter(newValue);
                    status_label.setText("Filtro applicato: " +
                            (newValue == null ? "TUTTI" : newValue.getLabel()));
                });

        ClientController.getInstance().getClientView().addGuiListener(this::onServerMessage);

        lobby.updateGames();
    }

    // TODO: remove this method and add handleGameUpdate instead
    //       Must add GAMES and GAMES_UPDATE messages to the method in GuiPageController
    private void onServerMessage(Message<?> message) {
        if (ServerMessageType.GAMES.name().equals(message.getType())) {
            GameInfo[] arg = (GameInfo[]) message.getBody();
            Platform.runLater(() -> lobby.getGames().setAll(arg));
        }
        else if (ServerMessageType.GAMES_UPDATE.name().equals(message.getType())) {
            // Someone created or joined a game
            Platform.runLater(lobby::updateGames);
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
            lobby.create(name, level);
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
            lobby.join(selected.getGameId());
            switchPage("waitingRoom");
        } catch (Exception e) {
            status_label.setText("Errore join: " + e.getMessage());
        }
    }

    private void setupComboBoxes() {
        newGameLevel.getItems().setAll(GameLevel.FIRST_FLIGHT, GameLevel.TWO);
        newGameLevel.setConverter(new GameLevelStringConverter("Select Level"));

        filterGameList.getItems().setAll(GameLevel.FIRST_FLIGHT, GameLevel.TWO);
        filterGameList.getItems().add(0, null);
        filterGameList.getSelectionModel().select(0);
        filterGameList.setConverter(new GameLevelStringConverter("Filter"));

        // Aesthetic adjustments
        double comboBoxWidth = 150;
        newGameLevel.setPrefWidth(comboBoxWidth);
        filterGameList.setPrefWidth(comboBoxWidth);
    }

    private void setupGameListView() {
        gameListView.setItems(lobby.getGames());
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