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

    public void render(Map<String, Object> params) {
        ConsoleUtils.saveCursorPosition();
        for (int i = 1; i <= ConsoleUtils.getHeight() - 2; i++) {
            ConsoleUtils.moveCursorTo(i, 1);
            ConsoleUtils.clearLine();
        }
        ConsoleUtils.restoreCursorPosition();
        ConsoleUtils.saveCursorPosition();
        this.renderSpecific(params);
        ConsoleUtils.restoreCursorPosition();
        if (ClientController.getInstance().getUser() != null) {
            ConsoleUtils.saveCursorPosition();
            String printUsername = "User: " + ClientController.getInstance().getUser().getUsername();
            ConsoleUtils.printTo(printUsername, 1, ConsoleUtils.getWidth() - printUsername.length());
            ConsoleUtils.restoreCursorPosition();
        }
    }

    protected abstract void renderSpecific(Map<String, Object> params);

    protected void printCommandResult(String result) {
        ConsoleUtils.printTo(result + "\n", ConsoleUtils.getHeight() - 2, 1);
    }

    @Override
    public void stopControllerLoop() {

    }
}
