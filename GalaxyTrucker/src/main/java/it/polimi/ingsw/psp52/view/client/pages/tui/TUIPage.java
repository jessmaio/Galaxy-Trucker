package it.polimi.ingsw.psp52.view.client.pages.tui;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.util.console.ConsoleUtils;
import it.polimi.ingsw.psp52.view.client.tui.commands.Command;
import it.polimi.ingsw.psp52.view.client.pages.Page;
import it.polimi.ingsw.psp52.view.messages.Message;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public abstract class TUIPage implements Page {
    protected final Set<Command> commands = new HashSet<>();

    public TUIPage() {
        commands.add(new Command("help", "Shows help page", this::help));
    }

    public Set<Command> getCommands() {
        return commands;
    }

    @Override
    public void loadWithParams(Map<String, Object> params) {
        // Default implementation does nothing
    }

    @Override
    public void forwardMessage(Message<?> message) {
        // Default implementation does nothing
    }

    public void render(Map<String, Object> params) {
        ConsoleUtils.saveCursorPosition();
        ConsoleUtils.moveCursorTo(ConsoleUtils.getHeight() - 2, ConsoleUtils.getWidth());
        ConsoleUtils.clearScreen(1);
        ConsoleUtils.restoreCursorPosition();
        this.loadWithParams(params);
        printUser();
    }

    protected abstract void help(String[] args);

    public static void printUser() {
        if (ClientController.getInstance().getUser() != null) {
            String printUsername = "User: " + ClientController.getInstance().getUser().getDisplayUsername(32);
            ConsoleUtils.printToAndRestore(printUsername, 1, ConsoleUtils.getWidth() - printUsername.length());
        }
    }

    protected void printCommandResult(String result) {
        ConsoleUtils.printToAndRestore(result, ConsoleUtils.getHeight() - 2, 1);
    }
}
