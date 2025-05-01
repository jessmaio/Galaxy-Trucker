package it.polimi.ingsw.psp52.view.client.pages.tui.game;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.model.GamePhase;
import it.polimi.ingsw.psp52.model.Player;
import it.polimi.ingsw.psp52.util.console.ConsoleColor;
import it.polimi.ingsw.psp52.util.console.ConsoleString;
import it.polimi.ingsw.psp52.util.console.ConsoleUtils;
import it.polimi.ingsw.psp52.view.client.pages.tui.TUIPage;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;

import java.util.HashMap;
import java.util.Map;

public class BeforeStartPage extends TUIPage {
    private long currentGameSerial;

    public BeforeStartPage() {
        super();
        commands.put("start", this::start);
        commands.put("exit", this::exit);
    }

    @Override
    public void renderSpecific(Map<String, Object> params) {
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

    private boolean start(String[] args) {
        Message <?> response = ClientController.getInstance().getClientView().sendMessage(new Message<>(GamePhase.BEFORE_START.name() + "/start", null));
        if (response.getType().equals(ServerMessageType.ERROR.name())) {
            printCommandResult(response.getDescription());
            return false;
        }
        return true;
    }

    private boolean exit(String[] args) {
        ClientController.getInstance().getClientView().sendMessage(new Message<>(GamePhase.BEFORE_START.name() + "/exit", null));
        ClientController.getInstance().getPagesManager().loadPage("play", new HashMap<>());
        return true;
    }

    private void updateGameStatus(Game game) {
        if (game.getSerial() <= currentGameSerial) {
            return;
        }
        if (game.getPhase() != GamePhase.BEFORE_START) {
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
            ConsoleUtils.printToAndRestore(new ConsoleString(player.getUser().getUsername(), printColor), baseIndex + i, 0);
        }
    }
}
