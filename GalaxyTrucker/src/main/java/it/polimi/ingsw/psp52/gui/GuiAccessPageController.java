package it.polimi.ingsw.psp52.gui;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.io.IOException;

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
    public void loginAction() throws IOException {
        String username = username_field.getText();
        String password = password_field.getText();
        GuiAccessPage accessPage = new GuiAccessPage();
        String[] loginCredentials = {username, password};
        if(accessPage.login(loginCredentials)){
            switchPage("lobby");
        }else{
            status_label.setText("Wrong nickname or password");
        }
    }

    @FXML
    public void signupAction() throws IOException {
        String username = username_field.getText();
        String password = password_field.getText();
        GuiAccessPage accessPage = new GuiAccessPage();
        String[] loginCredentials = {username, password};
        if(accessPage.signup(loginCredentials)){
            switchPage("lobby");
        }else{
            status_label.setText("Signup Failed");
        }
    }
}