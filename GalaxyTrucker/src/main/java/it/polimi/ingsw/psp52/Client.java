package it.polimi.ingsw.psp52;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.util.console.ConsoleUtils;
import it.polimi.ingsw.psp52.view.ConnectionType;
import javafx.application.Application;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.Scanner;

public class Client {
    public static EnumMap<ConnectionType, String> defaultHosts = new EnumMap<>(ConnectionType.class);
    public static EnumMap<ConnectionType, Integer> defaultPorts = new EnumMap<>(ConnectionType.class);
    static {
        defaultHosts.put(ConnectionType.RMI, "localhost");
        defaultPorts.put(ConnectionType.RMI, 1099);

        defaultHosts.put(ConnectionType.TCP, "localhost");
        defaultPorts.put(ConnectionType.TCP, 45000);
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
            ClientController.getInstance().run(true);
        }
        else {
            Application.launch(GUIApplication.class, args);
        }
    }

    private static boolean doRunCLI(String[] args) {
        return Arrays.asList(args).contains("--cli");
    }
}