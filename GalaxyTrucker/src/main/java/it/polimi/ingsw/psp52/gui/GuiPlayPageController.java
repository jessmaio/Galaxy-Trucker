package it.polimi.ingsw.psp52.gui;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class GuiPlayPageController {

    @FXML
    private Label play_label;

    public void test(ActionEvent actionEvent) {
        play_label.setText("Game starting...");
    }
}
