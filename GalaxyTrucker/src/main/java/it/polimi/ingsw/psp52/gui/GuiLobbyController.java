package it.polimi.ingsw.psp52.gui;

import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.model.GameLevel;

import it.polimi.ingsw.psp52.view.messages.dto.GameInfo;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.StringConverter;



public class GuiLobbyController extends GuiPageController {

    @FXML private ChoiceBox<GameLevel> newGameLevel;
    @FXML private TextField newGameField;

    @FXML private ChoiceBox<GameLevel> filterGameList;
    @FXML private ListView<GameInfo> gameListView;

    @FXML private Label status_label;

    private GuiLobby model = new GuiLobby();

    @FXML
    public void initialize() {
        super.setContentRoot(this.contentRoot);
        // ChoiceBox fulfillment
        newGameLevel.getItems().setAll(GameLevel.values());
        filterGameList.getItems().setAll((GameLevel[]) GameLevel.values());
        filterGameList.getItems().add(0, null); // opzione “All”

        StringConverter<GameLevel> levelConverter = new StringConverter<>() {
            @Override
            public String toString(GameLevel level) {
                return (level == null) ? "Tutti" : level.getLabel();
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
                            (newV == null ? "tutti" : newV.getLabel()));
                });

        model.updateGames();
    }

    @FXML
    private void createGameAction() {
        String name = newGameField.getText().trim();
        GameLevel lvl = newGameLevel.getValue();
        if (name.isEmpty() || lvl == null) {
            status_label.setText("Completa nome e livello per creare");
            return;
        }
        try {
            Game game = model.create(new String[]{name, lvl.toString()});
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
            Game game = model.join(selected.getGameId());
            switchPage("waitingRoom");
        } catch (Exception e) {
            status_label.setText("Errore join: " + e.getMessage());
        }
    }


}

