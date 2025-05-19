package it.polimi.ingsw.psp52.gui;

import it.polimi.ingsw.psp52.model.*;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class GameModel {
    private final StringProperty gameName = new SimpleStringProperty();
    private final ObjectProperty<GamePhase> phase = new SimpleObjectProperty<>();
    private final ObservableList<Player> players = FXCollections.observableArrayList();

    public StringProperty nameProperty() {
        return gameName;
    }
    public ObjectProperty<GamePhase> phaseProperty() {
        return phase;
    }
    public ObservableList<Player> getPlayers() {
        return players;
    }
    public void updateFrom(Game game){
        gameName.set(game.getGameName());
        phase.set(game.getPhase());
        players.setAll(game.getPlayers());
    }
}
