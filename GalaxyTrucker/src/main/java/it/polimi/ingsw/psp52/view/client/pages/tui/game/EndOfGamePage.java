package it.polimi.ingsw.psp52.view.client.pages.tui.game;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.model.GamePhase;
import it.polimi.ingsw.psp52.util.console.ConsoleColor;
import it.polimi.ingsw.psp52.util.console.ConsoleUtils;
import it.polimi.ingsw.psp52.view.client.tui.commands.Command;
import it.polimi.ingsw.psp52.view.client.pages.tui.TUIPage;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import it.polimi.ingsw.psp52.view.messages.dto.GameResults;

import java.util.HashMap;
import java.util.Map;

public class EndOfGamePage extends TUIPage {
    private static final GamePhase gamePhase = GamePhase.END_OF_GAME;

    public EndOfGamePage() {
        super();
        commands.add(new Command("exit", "Exits the game and returns to the starting page", this::exit));
    }

    @Override
    public void loadWithParams(Map<String, Object> params) {
        if (params.containsKey("game_results")) {
            try {
                GameResults[] results = (GameResults[]) params.get("game_results");
                renderResults(results);
            }
            catch (ClassCastException e) {
                // Do nothing
            }
        }
    }

    @Override
    public void forwardMessage(Message<?> message) {
        if (message.getType().equals(ServerMessageType.GAME_RESULTS.name())) {
            try {
                GameResults[] results = (GameResults[]) message.getBody();
                renderResults(results);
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

    private void exit(String[] args) {
        ClientController.getInstance().getClientView().sendMessage(new Message<>(gamePhase.name() + "/exit", null));
        ClientController.getInstance().getPagesManager().loadPage("play", new HashMap<>());
    }

    private void renderResults(GameResults[] results) {
        int baseRow = (ConsoleUtils.getHeight() - (4 + results.length * 2 - 1 + 2)) / 2;
        int baseCol = (ConsoleUtils.getWidth() - 80) / 2;
        ConsoleUtils.saveCursorPosition();
        ConsoleUtils.saveColor();
        ConsoleUtils.printTo("               Congratulations players! You made it to the end!               ", baseRow, baseCol);
        baseRow += 2;
        ConsoleUtils.printTo("╔══════════════════════════╦════════╤═══════╤═══════════╤════════════╦═════════╗",
                baseRow++, baseCol);
        ConsoleUtils.printTo("║ Player                   ║ Finish │ Goods │ Best ship │ Components ║ Credits ║",
                baseRow++, baseCol);
        ConsoleUtils.printTo("╠══════════════════════════╬════════╪═══════╪═══════════╪════════════╬═════════╣",
                baseRow++, baseCol);
        for (int i = 0; i < results.length; i++) {
            int playerIndex = i + 1;
            ConsoleUtils.printTo("║                          ║        │       │           │            ║         ║",
                    baseRow, baseCol);
            ConsoleUtils.printTo(String.format("%d. %s",
                    playerIndex,
                    ConsoleUtils.getColoredString(
                    results[i].player().getUser().getDisplayUsername(20),
                    ConsoleColor.valueOf(results[i].player().getColor().name())
            )), baseRow, baseCol + 2);
            ConsoleUtils.printTo(String.valueOf(results[i].finishReward()), baseRow, baseCol + 29);
            ConsoleUtils.printTo(String.valueOf(results[i].goodsValue()), baseRow, baseCol + 38);
            ConsoleUtils.printTo(results[i].bestShipAward() == 0 ? "" : String.format("%s %d",
                            ConsoleUtils.getColoredString("⍟", ConsoleColor.YELLOW), results[i].bestShipAward()), baseRow, baseCol + 46);
            ConsoleUtils.printTo(String.valueOf(results[i].componentsPenalty()), baseRow, baseCol + 58);
            ConsoleUtils.printTo(String.valueOf(results[i].totalCredits()), baseRow, baseCol + 71);
            baseRow++;
            if (i < results.length - 1) {
                ConsoleUtils.printTo("╟──────────────────────────╫────────┼───────┼───────────┼────────────╫─────────╢", baseRow++, baseCol);
            }
        }
        ConsoleUtils.printTo("╚══════════════════════════╩════════╧═══════╧═══════════╧════════════╩═════════╝", baseRow, baseCol);
        ConsoleUtils.restoreCursorPosition();
        ConsoleUtils.restoreColor();
    }
}
