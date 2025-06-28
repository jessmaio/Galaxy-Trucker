package it.polimi.ingsw.psp52.view.client.pages.tui.game;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.components.Cannon;
import it.polimi.ingsw.psp52.model.components.Engine;
import it.polimi.ingsw.psp52.model.resources.Crew;
import it.polimi.ingsw.psp52.model.resources.CrewType;
import it.polimi.ingsw.psp52.util.console.ConsoleColor;
import it.polimi.ingsw.psp52.util.console.ConsoleString;
import it.polimi.ingsw.psp52.util.console.ConsoleUtils;
import it.polimi.ingsw.psp52.view.client.tui.drawers.BoardDrawer;
import it.polimi.ingsw.psp52.view.client.tui.drawers.DeckDrawer;
import it.polimi.ingsw.psp52.view.client.tui.drawers.SpaceshipDrawer;
import it.polimi.ingsw.psp52.view.client.tui.commands.Command;
import it.polimi.ingsw.psp52.view.client.pages.tui.TUIPage;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import it.polimi.ingsw.psp52.view.messages.dto.GameResults;

import java.util.*;
import java.util.function.Consumer;

public class AdventureIdlePage extends TUIPage {
    private static final GamePhase gamePhase = GamePhase.ADVENTURE_IDLE;

    private enum PageView {
        COMMANDS,
        MAIN,
        PLAYER
    }

    private PageView pageView;

    private final Object changingPageLock = new Object();

    private final EnumMap<PageView, Consumer<Object>> pageViewRenderersMap = new EnumMap<>(PageView.class);

    private Game game;

    private Player player;

    private PlayerColor watchedPlayer = null;

    private final Object gameLock = new Object();

    private long currentGameSerial;

    private boolean changingPage = false;

    public AdventureIdlePage() {
        super();
        commands.add(new Command("abandon", "Abandons the trip: see the rules", this::abandonTrip));
        commands.add(new Command("draw", "Draws from the deck, starting next turn (only the leader)", this::drawCard));

        commands.add(new Command("switch", "Switches to the specified page", this::switchPage));

        pageViewRenderersMap.put(PageView.COMMANDS, this::renderHelp);
        pageViewRenderersMap.put(PageView.MAIN, this::renderMain);
        pageViewRenderersMap.put(PageView.PLAYER, this::renderPlayers);
    }

    @Override
    public void loadWithParams(Map<String, Object> params) {
        currentGameSerial = -1;
        changingPage = false;
        pageView = PageView.MAIN;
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
        else if (message.getType().equals(ServerMessageType.GAME_RESULTS.name())) {
            try {
                GameResults[] results = (GameResults[]) message.getBody();
                Map<String, Object> params = new HashMap<>();
                params.put("game_results", results);
                ClientController.getInstance().getPagesManager().loadPage("game/" + GamePhase.END_OF_GAME.name().toLowerCase(), params);
            }
            catch (ClassCastException e) {
                // Do nothing
            }
        }
    }

    @Override
    protected void help(String[] args) {
        changePageView(PageView.COMMANDS, null);
    }

    private void switchPage(String[] args) {
        if (args.length < 1 || args.length > 2) {
            printCommandResult("SYNTAX: switch [ main | player <color> ]");
            return;
        }
        String pageString = args[0];
        PageView pageView;
        try {
            pageView = PageView.valueOf(pageString.toUpperCase());
        } catch (IllegalArgumentException e) {
            printCommandResult("Invalid page. Options: main, player");
            return;
        }
        PlayerColor playerColor = null;
        Set<PlayerColor> availableColors = new HashSet<>(3);
        synchronized (gameLock) {
            availableColors.addAll(game.getPlayers().stream()
                    .map(Player::getColor)
                    .filter(color -> color != player.getColor())
                    .toList());
        }
        if (args.length == 2) { // Only for player
            String arg = args[1];
            try {
                playerColor = PlayerColor.valueOf(arg.toUpperCase());
                if (!availableColors.contains(playerColor)) {
                    printCommandResult("Invalid player color. Options: " + String.join(", ",
                            availableColors.stream().map(Enum::name).map(String::toLowerCase).toArray(String[]::new)));
                    return;
                }
            } catch (IllegalArgumentException e) {
                printCommandResult("Invalid player color. Options: " + String.join(", ",
                        availableColors.stream().map(Enum::name).map(String::toLowerCase).toArray(String[]::new)));
                return;
            }
            this.watchedPlayer = playerColor;
        }
        changePageView(pageView, playerColor);
    }

    private void abandonTrip(String[] args) {
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(gamePhase.name() + "/abandon", null)
        );
        if (!response.getType().equals(ServerMessageType.ACK.name())) {
            printCommandResult(response.getDescription());
        }
    }

    private void drawCard(String[] args) {
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(gamePhase.name() + "/draw-card", null)
        );
        if (!response.getType().equals(ServerMessageType.ACK.name())) {
            printCommandResult(response.getDescription());
        }
    }

    private void updateGameStatus(Game game) {
        synchronized (gameLock) {
            if (changingPage || game.getSerial() <= currentGameSerial) {
                return;
            }
        }
        if (game.getPhase() != gamePhase) {
            synchronized (gameLock) {
                changingPage = true;
            }
            Map<String, Object> params = new HashMap<>();
            params.put("game", game);
            ClientController.getInstance().getPagesManager().loadPage("game/" + game.getPhase().name().toLowerCase(), params);
            return;
        }
        synchronized (gameLock) {
            this.game = game;
            game.getPlayers().stream()
                    .filter((p) -> p.getUser().equals(ClientController.getInstance().getUser()))
                    .findFirst().ifPresent((p) -> this.player = p);
            currentGameSerial = game.getSerial();
        }
        Object argument = null;
        synchronized (changingPageLock) {
            if (pageView == PageView.PLAYER) {
                argument = watchedPlayer;
            }
        }
        changePageView(pageView, argument);
    }

    private void changePageView(PageView pageView, Object argument) {
        synchronized (changingPageLock) {
            ConsoleUtils.saveCursorPosition();
            ConsoleUtils.saveColor();
            ConsoleUtils.moveCursorTo(ConsoleUtils.getHeight() - 2, ConsoleUtils.getWidth());
            ConsoleUtils.clearScreen(1);
            ConsoleUtils.restoreCursorPosition();
            ConsoleUtils.restoreColor();
            TUIPage.printUser();
            this.pageView = pageView;
            pageViewRenderersMap.get(pageView).accept(argument);
            printPlayerPhase();
        }
    }

    private void printPlayerPhase() {
        PlayerPhase playerPhase;
        boolean hasAbandoned;
        synchronized (gameLock) {
            playerPhase = player.getPlayerPhase();
            hasAbandoned = player.hasAbandoned();
        }
        if (hasAbandoned) {
            ConsoleUtils.printToAndRestore("You abandoned the trip: wait until it's finished", 1, 1);
            return;
        }
        if (playerPhase == null) {
            return;
        }
        switch (playerPhase) {
            case IDLE -> ConsoleUtils.printToAndRestore("Draw from the deck", 1, 1);
            case WAITING -> ConsoleUtils.printToAndRestore("Wait for the leader to draw", 1, 1);
            default -> {
                // Prints nothing
            }
        }
    }

    private void renderHelp(Object argument) {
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

    private void renderMain(Object argument) {
        synchronized (gameLock) {
            if (player != null && player.getSpaceship() != null) {
                BoardDrawer drawer = new BoardDrawer(game.getBoard(), game.getPlayers());
                Integer[] dimensions = drawer.getDimensions();
                int baseRow = (ConsoleUtils.getHeight() - 5 - player.getSpaceship().getTiles().length * 3) / 2;
                int colsGap = (ConsoleUtils.getWidth() - player.getSpaceship().getTiles()[0].length * 5 - 2 - 21 - dimensions[1]) / 4;
                int baseCol = colsGap;
                SpaceshipDrawer spaceshipDrawer = new SpaceshipDrawer(player.getSpaceship());
                spaceshipDrawer.draw(baseRow, baseCol);
                baseRow = (ConsoleUtils.getHeight() - 5 - 16) / 2;
                baseCol += player.getSpaceship().getTiles()[0].length * 5 + 2 + colsGap;
                DeckDrawer deckDrawer = new DeckDrawer(game.getPiles().getFirst());
                deckDrawer.draw(baseRow, baseCol);
                baseRow = 3;
                baseCol += 21 + colsGap;
                BoardDrawer boardDrawer = new BoardDrawer(game.getBoard(), game.getPlayers());
                boardDrawer.draw(baseRow, baseCol);
                baseRow += (dimensions[0] + 3);
                ConsoleUtils.printToAndRestore(String.format("Credits: %d ¢", player.getCredits()), baseRow, baseCol);
                baseRow += 3;
                renderSpaceshipsStats(baseRow, baseCol);
            }
        }
    }

    private void renderPlayers(Object argument) {
        PlayerColor playerColor = (PlayerColor) argument;
        Player player;
        synchronized (gameLock) {
            player = game.getPlayers().stream()
                    .filter((p) -> !p.getUser().equals(ClientController.getInstance().getUser()) && p.getColor() == playerColor)
                    .findFirst()
                    .orElse(null);
        }
        if (player != null && player.getSpaceship() != null) {
            int baseRow = (ConsoleUtils.getHeight() - 5 - player.getSpaceship().getTiles().length * 3) / 2;
            int baseCol = (ConsoleUtils.getWidth() - player.getSpaceship().getTiles()[0].length * 5 - 2) / 2;
            ConsoleUtils.printToAndRestore(
                    new ConsoleString(
                            player.getUser().getDisplayUsername(32),
                            ConsoleColor.valueOf(player.getColor().name())
                    ),
                    baseRow > 3 ? 2 : 1,
                    (ConsoleUtils.getWidth() - player.getUser().getDisplayUsername(32).length()) / 2
            );
            SpaceshipDrawer spaceshipDrawer = new SpaceshipDrawer(player.getSpaceship());
            spaceshipDrawer.draw(baseRow, baseCol);
        }
    }

    private void renderSpaceshipsStats(int baseRow, int baseCol) {
        ConsoleUtils.saveCursorPosition();
        ConsoleUtils.saveColor();
        ConsoleUtils.printTo("Spaceship stats", baseRow++, baseCol);
        ConsoleUtils.printTo(new ConsoleString("║", ConsoleColor.FUCHSIA), baseRow, baseCol + 2);
        ConsoleUtils.printTo(new ConsoleString("█", ConsoleColor.GREY), baseRow, baseCol + 7);
        baseRow++;
        ConsoleUtils.printTo(new ConsoleString("█", ConsoleColor.FUCHSIA), baseRow, baseCol + 2);
        ConsoleUtils.printTo(new ConsoleString("▲", ConsoleColor.OLIVE), baseRow, baseCol + 7);
        ConsoleUtils.printTo(new ConsoleString("◉", ConsoleColor.WHITE), baseRow, baseCol + 10);
        baseRow++;
        for (Player p : game.getActivePlayers()) {
            double firepower = p.getSpaceship().getCannons().stream().mapToDouble(Cannon::getFirepower).sum();
            if (firepower > 0) {
                Crew purpleAlien = new Crew(CrewType.PURPLE_ALIEN);
                firepower += purpleAlien.count(p) * 2;
            }
            int enginePower = p.getSpaceship().getEngines().stream().mapToInt(Engine::getEnginePower).sum();
            if (enginePower > 0) {
                Crew brownAlien = new Crew(CrewType.BROWN_ALIEN);
                enginePower += brownAlien.count(p) * 2;
            }
            int crew = p.getSpaceship().getCabins().stream().mapToInt(c -> c.getCrew().size()).sum();
            ConsoleUtils.printTo(new ConsoleString("■", ConsoleColor.valueOf(p.getColor().name())), baseRow, baseCol);
            ConsoleUtils.printTo(String.format("%-5.1f%-3d%-3d", firepower, enginePower, crew), baseRow++, baseCol + 2);
        }
        ConsoleUtils.restoreCursorPosition();
        ConsoleUtils.restoreColor();
    }
}

