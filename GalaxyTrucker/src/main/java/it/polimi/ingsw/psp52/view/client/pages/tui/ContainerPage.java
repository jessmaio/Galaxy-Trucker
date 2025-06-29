package it.polimi.ingsw.psp52.view.client.pages.tui;

import it.polimi.ingsw.psp52.util.console.ConsoleColor;
import it.polimi.ingsw.psp52.util.console.ConsoleUtils;
import it.polimi.ingsw.psp52.view.client.tui.commands.Command;
import it.polimi.ingsw.psp52.view.client.pages.Page;
import it.polimi.ingsw.psp52.view.messages.Message;

import java.util.*;

public class ContainerPage implements Page {
    private TUIPage currentPage;

    private Set<Command> commands = new HashSet<>();

    private final Scanner scanner = new Scanner(System.in);

    private final Thread commandListenerThread;

    public ContainerPage() {
        commandListenerThread = new Thread(this::commandListener);
        commandListenerThread.start();
    }

    public void setCommands(Set<Command> commands) {
        this.commands = commands;
    }

    public TUIPage getCurrentPage() {
        return currentPage;
    }

    public void setCurrentPage(TUIPage currentPage) {
        this.currentPage = currentPage;
    }

    @Override
    public void loadWithParams(Map<String, Object> params) {
        currentPage.loadWithParams(params);
    }

    @Override
    public void forwardMessage(Message<?> message) {
        currentPage.forwardMessage(message);
    }

    public void executeCommand(String commandName, String[] args) {
        try {
            Command command = commands.stream().filter((c) -> c.command().equals(commandName)).findFirst().orElse(null);
            if (command != null) {
                command.executor().accept(args);
            }
            else {
                currentPage.printCommandResult("Invalid command '" + commandName + "'");
            }
        }
        catch (Exception e) {
            currentPage.printCommandResult("Exception: " + e.getMessage());
        }
    }

    public void commandListener() {
        ConsoleUtils.clearScreen();
        try {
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
                        executeCommand(command, args);
                    }
                }
            }
        }
        catch (Exception e) {
            // Graceful shutdown
        }
    }
}
