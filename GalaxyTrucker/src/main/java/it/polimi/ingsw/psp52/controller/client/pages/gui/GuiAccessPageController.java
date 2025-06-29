package it.polimi.ingsw.psp52.controller.client.pages.gui;

import it.polimi.ingsw.psp52.view.messages.dto.UserCredentials;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class GuiAccessPageController extends GuiPageController {

    @FXML
    private TextField username_field;
    @FXML
    private TextField password_field;
    @FXML
    private Label status_label;

    @FXML
    public void initialize() {
        super.setContentRoot(this.contentRoot);
    }

    @FXML
    public void loginAction() {
        String username = username_field.getText();
        String password = password_field.getText();
        GuiAccessPage accessPage = new GuiAccessPage();
        UserCredentials credentials = new UserCredentials(username, password);
        String response = accessPage.login(credentials);
        if (response != null) {
            status_label.setText(response);
        }
    }

    @FXML
    public void signupAction() {
        String username = username_field.getText();
        String password = password_field.getText();
        GuiAccessPage accessPage = new GuiAccessPage();
        UserCredentials credentials = new UserCredentials(username, password);
        String response = accessPage.signup(credentials);
        if (response != null) {
            status_label.setText(response);
        }
    }
}