package it.polimi.ingsw.psp52.gui;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class GuiConnectPageController extends GuiPageController {
    @FXML private Label status_label;
    @FXML private ComboBox<String> connectionType;
    @FXML private TextField host;
    @FXML private TextField port;

    @FXML
    public void initialize() {
        super.setContentRoot(this.contentRoot);
        updateBackgroundForScene("serverConnection");

        connectionType.getItems().addAll("RMI", "Socket");
        // Default selection
        connectionType.getSelectionModel().selectFirst();

        // Default host & port
        host.setText("localhost");
        port.setText("1099");

        connectionType.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if ("RMI".equals(newVal)) {
                host.setText("localhost");
                port.setText("1099");
            } else if ("Socket".equals(newVal)) {
                host.setText("localhost");
                port.setText("45000");
            }
        });

        // Aesthetic adjustments (choice box width)
        double comboBoxWidth = 150;
        connectionType.setPrefWidth(comboBoxWidth);

    }

    public void connectAction() {
        String selectedConnectionType = connectionType.getValue().toLowerCase();
        String hostValue = host.getText();
        String portText = port.getText();
        Integer portValue;
        if (selectedConnectionType == null || hostValue.isEmpty() || portText.isEmpty()) {
            status_label.setText("Please fill in all fields.");
            return;
        }
        try{
            portValue = Integer.parseInt(portText);
        } catch (NumberFormatException e) {
            status_label.setText("Port must be a valid number.");
            return;
        }
        try{
            GuiConnectPage connectPage = new GuiConnectPage();
            if (connectPage.connect(selectedConnectionType, hostValue, portValue)) {
                try{
                    switchPage("login");
                }catch (Exception e) {
                    status_label.setText("Failed to switch to login page: " + e.getMessage());
                    return;
                }
            } else {
                status_label.setText("Connection failed. Please check your details.");
            }
        } catch (NumberFormatException e) {
            status_label.setText("Port must be a valid number.");
        }
    }
}
