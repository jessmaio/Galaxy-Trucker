package it.polimi.ingsw.psp52;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.util.console.ConsoleUtils;
import it.polimi.ingsw.psp52.view.ConnectionType;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.Objects;
import java.util.Scanner;

public class Client extends Application {
    public static EnumMap<ConnectionType, String> defaultHosts = new EnumMap<>(ConnectionType.class);
    public static EnumMap<ConnectionType, Integer> defaultPorts = new EnumMap<>(ConnectionType.class);
    static {
        defaultHosts.put(ConnectionType.RMI, "localhost");
        defaultPorts.put(ConnectionType.RMI, 1099);

        defaultHosts.put(ConnectionType.TCP, "localhost");
        defaultPorts.put(ConnectionType.TCP, 45000);
    }

    private static Stage appStage;

    public static Stage getStage() {
        return appStage;
    }

    @Override
    public void start(Stage stage) throws Exception {
        appStage = stage;
        Client.getStage().setScene(ClientController.getInstance().getPagesManager().getScene());
        Client.getStage().setTitle("Galaxy Trucker");
        Client.getStage().setFullScreen(true);
        Client.getStage().setFullScreenExitHint("");
        Client.getStage().show();
    }

    public static void main(String[] args) {
        if (doRunCLI(args)) {
            ConsoleUtils.clearScreen();
            Scanner scanner = new Scanner(System.in);
            ConsoleUtils.printTo("Resize the terminal if you want, then press ENTER", 10, 20);
            scanner.nextLine();
            ConsoleUtils.clearScreen();
            ConsoleUtils.printTo("Press ENTER to continue...", 10, 20);
            ConsoleUtils.updateConsoleSize();
        }
        ClientController.getInstance().run(doRunCLI(args));
        if (!doRunCLI(args)) {
            launch(args);
        }
    }

    private static boolean doRunCLI(String[] args) {
        return Arrays.asList(args).contains("--cli");
    }
}