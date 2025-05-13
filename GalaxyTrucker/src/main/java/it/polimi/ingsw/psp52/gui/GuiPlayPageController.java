package it.polimi.ingsw.psp52.gui;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.io.IOException;

public class GuiPlayPageController extends GuiPageControllers {

    @FXML
    private Label play_label;

    @FXML
    public void initialize() {
        super.setContentRoot(this.contentRoot);
    }

    public void test() throws IOException {
        switchPage("BuildPage_level2");
        //play_label.setText("Game starting...");
    }
}
