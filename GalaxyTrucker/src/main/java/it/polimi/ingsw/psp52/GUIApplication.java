package it.polimi.ingsw.psp52;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.util.console.ConsoleUtils;
import it.polimi.ingsw.psp52.view.ConnectionType;
import javafx.application.Application;
import javafx.stage.Stage;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.Scanner;

public class GUIApplication extends Application {
    public static EnumMap<ConnectionType, String> defaultHosts = new EnumMap<>(ConnectionType.class);
    public static EnumMap<ConnectionType, Integer> defaultPorts = new EnumMap<>(ConnectionType.class);
    static {
        defaultHosts.put(ConnectionType.RMI, "localhost");
        defaultPorts.put(ConnectionType.RMI, 1099);

        defaultHosts.put(ConnectionType.TCP, "localhost");
        defaultPorts.put(ConnectionType.TCP, 45000);
    }

    @Override
    public void start(Stage stage) throws Exception {
        ClientController.getInstance().run(false);
        stage.setScene(ClientController.getInstance().getPagesManager().getScene());
        stage.setTitle("Galaxy Trucker");
        stage.setFullScreen(true);
        stage.setFullScreenExitHint("");
        stage.show();
    }
}