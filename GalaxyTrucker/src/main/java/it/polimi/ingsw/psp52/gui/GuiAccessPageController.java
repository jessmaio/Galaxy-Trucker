package it.polimi.ingsw.psp52.gui;
import it.polimi.ingsw.psp52.controller.client.ClientController;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public class GuiAccessPageController extends GuiPageControllers {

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

    private void rmiConnection() {
        GuiConnectPage connectPage = new GuiConnectPage();
        String[] connectString = {"rmi"};
        connectPage.connect(connectString);
    }

    @FXML
    public void loginAction() throws IOException {
        String username = username_field.getText();
        String password = password_field.getText();
        ClientController clientController = ClientController.getInstance();
        clientController.run(false);
        rmiConnection();
        GuiAccessPage accessPage = new GuiAccessPage();
        String[] loginCredentials = {username, password};
        if(accessPage.login(loginCredentials)){
            switchPage("BuildPage_level2");
        }else{
            status_label.setText("Wrong nickname or password");
        }
    }

    @FXML
    public void signupAction() throws IOException {
        String username = username_field.getText();
        String password = password_field.getText();
        ClientController clientController = ClientController.getInstance();
        clientController.run(false);
        rmiConnection();
        GuiAccessPage accessPage = new GuiAccessPage();
        String[] loginCredentials = {username, password};
        if(accessPage.signup(loginCredentials)){
            switchPage("BuildPage_level2");
        }else{
            status_label.setText("Signup Failed");
        }
    }
}