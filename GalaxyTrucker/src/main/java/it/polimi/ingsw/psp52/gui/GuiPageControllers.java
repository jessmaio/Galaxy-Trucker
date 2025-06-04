package it.polimi.ingsw.psp52.gui;

import it.polimi.ingsw.psp52.model.Game;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.BorderPane;

import java.io.IOException;
import java.util.Objects;

public abstract class GuiPageControllers {

    @FXML
    protected BorderPane contentRoot;

    public void setContentRoot(BorderPane root) {
        this.contentRoot = root;
    }

    public void switchPage(String sceneFileName) throws IOException {
        if(contentRoot != null) {
            Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/it/polimi/ingsw/psp52/" + sceneFileName + ".fxml")));
            BorderPane newPage = (BorderPane) root;
            contentRoot.setCenter(newPage);
        }
    }

    public void switchPage(String sceneFileName, Game game) throws IOException {
        if(contentRoot != null) {
            Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/it/polimi/ingsw/psp52/" + sceneFileName + ".fxml")));
            BorderPane newPage = (BorderPane) root;
            contentRoot.setCenter(newPage);
        }
    }
}
