package it.polimi.ingsw.psp52.view.client.pages.tui;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.util.console.ConsoleUtils;
import it.polimi.ingsw.psp52.view.client.commands.Command;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;

import java.util.HashMap;
import java.util.Map;

public class PlayPage extends TUIPage {
    public PlayPage() {
        super();
        commands.add(new Command("play", "Play!", this::play));
        commands.add(new Command("rules", "Shows rules", this::rules));
    }

    @Override
    public void renderSpecific(Map<String, Object> params) {
        ConsoleUtils.printToAndRestore("""
                GALAXY TRUCKER
                
                Play
                """, 1, 1);
    }

    @Override
    public void forwardMessage(Message<?> message) {

    }

    @Override
    protected void help(String[] args) {
        int commandsSize = commands.size();
        int startIndex = ConsoleUtils.getHeight() - 1 - commandsSize;
        int maxCommandLength = commands.stream().mapToInt((c) -> c.command().length()).max().orElse(0);
        for (Command c : commands) {
            int tabsNumber = (maxCommandLength - c.command().length()) / 4 + 1;
            ConsoleUtils.printToAndRestore(String.format("%s%s%s", c.command(), "\t".repeat(Math.max(0, tabsNumber)), c.description()),
                    startIndex, 1);
            startIndex++;
        }
    }

    private void play(String[] args) {
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(new Message<>("play", null));
        Map<String, Object> params = new HashMap<>();
        if (response.getType().equals(ServerMessageType.GAMES.name())) {
            params.put("games", response.getBody());
        }
        ClientController.getInstance().getPagesManager().loadPage("lobby", params);
    }

    private void rules(String[] args) {

    }
}
