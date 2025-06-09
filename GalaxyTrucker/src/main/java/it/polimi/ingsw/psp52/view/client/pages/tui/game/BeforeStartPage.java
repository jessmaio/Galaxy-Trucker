package it.polimi.ingsw.psp52.view.client.pages.tui.game;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.model.GamePhase;
import it.polimi.ingsw.psp52.model.Player;
import it.polimi.ingsw.psp52.util.console.ConsoleColor;
import it.polimi.ingsw.psp52.util.console.ConsoleString;
import it.polimi.ingsw.psp52.util.console.ConsoleUtils;
import it.polimi.ingsw.psp52.view.client.tui.commands.Command;
import it.polimi.ingsw.psp52.view.client.pages.tui.TUIPage;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;

import java.util.HashMap;
import java.util.Map;

public class BeforeStartPage extends TUIPage {
    private static final GamePhase gamePhase = GamePhase.BEFORE_START;
    
    private long currentGameSerial;

    public BeforeStartPage() {
        super();
        commands.add(new Command("start", "Starts the game (only for the creator)", this::start));
        commands.add(new Command("exit", "Exits the game and returns to the starting page", this::exit));
    }

    @Override
    public void loadWithParams(Map<String, Object> params) {
        currentGameSerial = -1;
        if (params.containsKey("game")) {
            try {
                Game game = (Game) params.get("game");
                updateGameStatus(game);
            }
            catch (ClassCastException e) {
                // Do nothing
            }
        }
    }

    @Override
    public void forwardMessage(Message<?> message) {
        if (message.getType().equals(ServerMessageType.GAME_MODEL.name())) {
            try {
                Game game = (Game) message.getBody();
                updateGameStatus(game);
            }
            catch (ClassCastException e) {
                // Do nothing
            }
        }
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

    private void start(String[] args) {
        Message <?> response = ClientController.getInstance().getClientView().sendMessage(new Message<>(gamePhase.name() + "/start", null));
        if (response.getType().equals(ServerMessageType.ERROR.name())) {
            printCommandResult(response.getDescription());
        }
    }

    private void exit(String[] args) {
        ClientController.getInstance().getClientView().sendMessage(new Message<>(gamePhase.name() + "/exit", null));
        ClientController.getInstance().getPagesManager().loadPage("play", new HashMap<>());
    }

    private void updateGameStatus(Game game) {
        if (game.getSerial() <= currentGameSerial) {
            return;
        }
        if (game.getPhase() != gamePhase) {
            Map<String, Object> params = new HashMap<>();
            params.put("game", game);
            ClientController.getInstance().getPagesManager().loadPage("game/" + game.getPhase().name().toLowerCase(), params);
            return;
        }
        currentGameSerial = game.getSerial();
        ConsoleUtils.printToAndRestore(game.getGameName(), 1, 1);
        ConsoleUtils.printToAndRestore(String.format("ID: %08d", game.getGameId()), 3, 1);
        ConsoleUtils.printToAndRestore(String.format("Level: %s", game.getLevel().name().toLowerCase()), 5, 1);
        ConsoleUtils.printToAndRestore("Players", 7, 1);
        int baseIndex = 8;

        ConsoleUtils.saveCursorPosition();
        ConsoleUtils.saveColor();
        for (int i = baseIndex; i < ConsoleUtils.getHeight() - 2; i++) {
            ConsoleUtils.moveCursorTo(i, 1);
            ConsoleUtils.clearLine();
        }
        ConsoleUtils.restoreCursorPosition();
        ConsoleUtils.restoreColor();
        
        for (int i = 0; i < game.getPlayers().size(); i++) {
            Player player = game.getPlayers().get(i);
            ConsoleColor printColor = ConsoleColor.WHITE;
            if (!game.getActivePlayers().contains(player)) {
                printColor = ConsoleColor.GREY;
            }
            ConsoleUtils.printToAndRestore(new ConsoleString(player.getUser().getDisplayUsername(32), printColor), baseIndex + i, 0);
        }
    }
}
