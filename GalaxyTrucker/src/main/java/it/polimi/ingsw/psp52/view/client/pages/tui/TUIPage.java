package it.polimi.ingsw.psp52.view.client.pages.tui;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.util.console.ConsoleUtils;
import it.polimi.ingsw.psp52.view.client.pages.Page;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public abstract class TUIPage implements Page {
    protected final HashMap<String, Function<String[], Boolean>> commands = new HashMap<>();

    public TUIPage() {

    }

    public HashMap<String, Function<String[], Boolean>> getCommands() {
        return commands;
    }

    public static void printUser() {
        if (ClientController.getInstance().getUser() != null) {
            String printUsername = "User: " + ClientController.getInstance().getUser().getUsername();
            ConsoleUtils.printToAndRestore(printUsername, 1, ConsoleUtils.getWidth() - printUsername.length());
        }
    }

    public void render(Map<String, Object> params) {
        ConsoleUtils.saveCursorPosition();
        ConsoleUtils.moveCursorTo(ConsoleUtils.getHeight() - 2, ConsoleUtils.getWidth());
        ConsoleUtils.clearScreen(1);
        ConsoleUtils.restoreCursorPosition();
        this.renderSpecific(params);
        printUser();
    }

    protected abstract void renderSpecific(Map<String, Object> params);

    protected void printCommandResult(String result) {
        ConsoleUtils.printToAndRestore(result + "\n", ConsoleUtils.getHeight() - 2, 1);
    }

    @Override
    public void stopControllerLoop() {

    }
}
