package it.polimi.ingsw.psp52.view.client.pages.tui;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.util.console.ConsoleColor;
import it.polimi.ingsw.psp52.util.console.ConsoleUtils;
import it.polimi.ingsw.psp52.view.client.pages.Page;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.function.Function;

public abstract class TUIPage implements Page {
    protected final HashMap<String, Function<String[], Boolean>> commands = new HashMap<>();

    private final Scanner scanner = new Scanner(System.in);

    private Thread commandListenerThread;

    protected TUIPage() {

    }

    public void render(Map<String, Object> params) {
        ConsoleUtils.clearScreen();
        this.renderSpecific(params);
        if (ClientController.getInstance().getUser() != null) {
            String printUsername = "User: " + ClientController.getInstance().getUser().getUsername();
            ConsoleUtils.printTo(printUsername, 1, ConsoleUtils.getWidth() - printUsername.length());
        }
        commandListenerThread = new Thread(this::commandListener);
        commandListenerThread.start();
    }

    protected abstract void renderSpecific(Map<String, Object> params);

    public boolean executeCommand(String command, String[] args) {
        try {
            if (commands.containsKey(command)) {
                return commands.get(command).apply(args);
            }
            else {
                printCommandResult("Invalid command");
                return false;
            }
        }
        catch (Exception e) {
            printCommandResult("Exception: " + e.getMessage());
            return false;
        }
    }

    public void commandListener() {
        boolean newPage = false;
        do {
            ConsoleUtils.moveCursorTo(ConsoleUtils.getHeight() - 1, 1);
            ConsoleUtils.clearLine();
            ConsoleUtils.printTo("> ", ConsoleUtils.getHeight() - 1, 1);
            ConsoleUtils.setColor(ConsoleColor.AQUA);
            ConsoleUtils.moveCursorTo(ConsoleUtils.getHeight() - 1, 3);
            String line = scanner.nextLine();
            if (line != null && !line.trim().isEmpty()) {
                String[] lineSplit = line.trim().split(" +");
                if (lineSplit.length >= 1) {
                    String command = lineSplit[0];
                    String[] args;
                    if (lineSplit.length >= 2) {
                        args = Arrays.copyOfRange(lineSplit, 1, lineSplit.length);
                    }
                    else {
                        args = new String[0];
                    }
                    newPage = executeCommand(command, args);
                }
            }
        } while (!newPage);
    }

    protected void printCommandResult(String result) {
        ConsoleUtils.printTo(result + "\n", ConsoleUtils.getHeight() - 2, 1);
    }

    @Override
    public void stopControllerLoop() {
        commandListenerThread.interrupt();
    }
}
