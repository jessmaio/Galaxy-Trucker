package view.client.pages.tui;

import controller.client.ClientController;
import model.Game;
import util.console.ConsoleUtils;
import view.client.tui.commands.Command;
import view.messages.Message;
import view.messages.ServerMessageType;

import java.util.HashMap;
import java.util.Map;

public class PlayPage extends TUIPage {
    public PlayPage() {
        super();
        commands.add(new Command("play", "Play!", this::play));
        commands.add(new Command("rules", "Shows rules", this::rules));
    }

    @Override
    public void loadWithParams(Map<String, Object> params) {
        ConsoleUtils.printToAndRestore("""
                GALAXY TRUCKER
                
                Play
                """, 1, 1);
    }

    @Override
    protected void help(String[] args) {
        int commandsSize = commands.size();
        int startIndex = ConsoleUtils.getHeight() - 1 - commandsSize;
        int maxCommandLength = commands.stream().mapToInt(c -> c.command().length()).max().orElse(0);
        int padding = maxCommandLength + 4;
        for (Command c : commands) {
            String line = String.format("%-" + padding + "s%s", c.command(), c.description());
            ConsoleUtils.printToAndRestore(line, startIndex, 1);
            startIndex++;
        }
    }

    private void play(String[] args) {
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(new Message<>("play", null));
        Map<String, Object> params = new HashMap<>();
        if (response.getType().equals(ServerMessageType.GAMES.name())) {
            params.put("games", response.getBody());
            ClientController.getInstance().getPagesManager().loadPage("lobby", params);
        }
        else if (response.getType().equals(ServerMessageType.GAME_MODEL.name())) {
            Game game = (Game) response.getBody();
            params.put("game", game);
            ClientController.getInstance().getPagesManager().loadPage( game.getPhase().name().toLowerCase(), params);
        }
    }

    private void rules(String[] args) {

    }
}
