package it.polimi.ingsw.psp52.controller.client.pages.gui;

import it.polimi.ingsw.psp52.Client;
import it.polimi.ingsw.psp52.view.ConnectionType;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.util.Map;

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

        connectionType.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if ("RMI".equals(newVal)) {
                host.setText(Client.defaultHosts.get(ConnectionType.RMI));
                port.setText(String.valueOf(Client.defaultPorts.get(ConnectionType.RMI)));
            }
            else if ("Socket".equals(newVal)) {
                host.setText(Client.defaultHosts.get(ConnectionType.TCP));
                port.setText(String.valueOf(Client.defaultPorts.get(ConnectionType.TCP)));
            }
        });

        // Default selection
        connectionType.getSelectionModel().selectFirst();

        // Aesthetic adjustments (choice box width)
        double comboBoxWidth = 150;
        connectionType.setPrefWidth(comboBoxWidth);

    }

    // Needed after for reconnect
    @Override
    public void loadWithParams(Map<String, Object> params) {
        super.loadWithParams(params);
    }

    public void connectAction() {
        String selectedConnectionTypeString = connectionType.getValue().toLowerCase();
        String hostValue = host.getText();
        String portText = port.getText();
        int portValue;
        if (selectedConnectionTypeString.isBlank() || hostValue.isEmpty() || portText.isEmpty()) {
            status_label.setText("Please fill in all fields.");
            return;
        }
        ConnectionType selectedConnectionType = ConnectionType.fromString(selectedConnectionTypeString);
        if (selectedConnectionType == null) {
            status_label.setText("Invalid connection type");
            return;
        }
        try {
            portValue = Integer.parseInt(portText);
        }
        catch (NumberFormatException e) {
            status_label.setText("Port must be a valid number.");
            return;
        }
        GuiConnectPage connectPage = new GuiConnectPage();
        String message = connectPage.connect(selectedConnectionType, hostValue, portValue);
        if (message != null) {
            status_label.setText("Connection failed: " + message);
        }
    }
}
