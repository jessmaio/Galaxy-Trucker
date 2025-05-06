package it.polimi.ingsw.psp52.view.client.pages.tui;

import it.polimi.ingsw.psp52.util.console.ConsoleColor;
import it.polimi.ingsw.psp52.util.console.ConsoleUtils;
import it.polimi.ingsw.psp52.view.client.pages.Page;
import it.polimi.ingsw.psp52.view.messages.Message;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Scanner;
import java.util.function.Function;

public class ContainerPage implements Page {
    private TUIPage currentPage;

    private HashMap<String, Function<String[], Boolean>> commands = new HashMap<>();

    private final Scanner scanner = new Scanner(System.in);

    private final Thread commandListenerThread;

    public ContainerPage() {
        commandListenerThread = new Thread(this::commandListener);
        commandListenerThread.start();
    }

    public void setCommands(HashMap<String, Function<String[], Boolean>> commands) {
        this.commands = commands;
    }

    public TUIPage getCurrentPage() {
        return currentPage;
    }

    public void setCurrentPage(TUIPage currentPage) {
        this.currentPage = currentPage;
    }

    @Override
    public void forwardMessage(Message<?> message) {
        currentPage.forwardMessage(message);
    }

    public boolean executeCommand(String command, String[] args) {
        try {
            if (commands.containsKey(command)) {
                return commands.get(command).apply(args);
            }
            else {
                currentPage.printCommandResult("Invalid command");
                return false;
            }
        }
        catch (Exception e) {
            e.printStackTrace();
            currentPage.printCommandResult("Exception: " + e.getMessage());
            return false;
        }
    }

    public void commandListener() {
        ConsoleUtils.clearScreen();
        try {
            boolean changingPage = false;
            while (true) {
                synchronized (ConsoleUtils.lock) {
                    ConsoleUtils.moveCursorTo(ConsoleUtils.getHeight() - 1, 1);
                    ConsoleUtils.clearLine();
                    ConsoleUtils.printTo("> ", ConsoleUtils.getHeight() - 1, 1);
                    ConsoleUtils.setColor(ConsoleColor.AQUA);
                    ConsoleUtils.moveCursorTo(ConsoleUtils.getHeight() - 1, 3);
                }
                String line = scanner.nextLine();
                synchronized (ConsoleUtils.lock) {
                    ConsoleUtils.moveCursorTo(ConsoleUtils.getHeight() - 2, 1);
                    ConsoleUtils.clearLine();
                    ConsoleUtils.moveCursorTo(ConsoleUtils.getHeight() - 1, 1);
                    ConsoleUtils.clearLine();
                    ConsoleUtils.printTo("> ", ConsoleUtils.getHeight() - 1, 1);
                    ConsoleUtils.setColor(ConsoleColor.AQUA);
                    ConsoleUtils.moveCursorTo(ConsoleUtils.getHeight() - 1, 3);
                }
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
                        changingPage = executeCommand(command, args);
                    }
                }
            }
        }
        catch (Exception e) {
            // Graceful shutdown
        }
    }

    @Override
    public void stopControllerLoop() {
        commandListenerThread.interrupt();
    }
}
