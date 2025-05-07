package it.polimi.ingsw.psp52.gui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public abstract class GuiPageControllers {

    @FXML
    private VBox contentRoot;

    public void switchPage(String sceneFileName) throws IOException {
        Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/it/polimi/ingsw/psp52/" + sceneFileName + ".fxml")));
        contentRoot.getChildren().setAll(root);
    }
}
