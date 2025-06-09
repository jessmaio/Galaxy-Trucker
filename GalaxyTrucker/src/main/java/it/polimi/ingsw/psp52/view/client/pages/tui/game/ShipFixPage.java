package it.polimi.ingsw.psp52.view.client.pages.tui.game;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.util.console.ConsoleColor;
import it.polimi.ingsw.psp52.util.console.ConsoleString;
import it.polimi.ingsw.psp52.util.console.ConsoleUtils;
import it.polimi.ingsw.psp52.view.client.tui.drawers.BoardDrawer;
import it.polimi.ingsw.psp52.view.client.tui.drawers.SpaceshipDrawer;
import it.polimi.ingsw.psp52.view.client.tui.commands.Command;
import it.polimi.ingsw.psp52.view.client.pages.tui.TUIPage;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import it.polimi.ingsw.psp52.view.messages.dto.ComponentChoice;

import java.util.*;
import java.util.function.Consumer;

public class ShipFixPage extends TUIPage {
    private static final GamePhase gamePhase = GamePhase.SHIP_FIX;

    private enum PageView {
        COMMANDS,
        SPACESHIP,
        CHOOSE,
        BOARD,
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

    private int spaceshipPieceIndex = 0;

    private boolean changingPage = false;

    public ShipFixPage() {
        super();
        commands.add(new Command("choose", "Chooses the currently displayed spaceship", this::chooseSpaceship));
        commands.add(new Command("spaceship", "Displays the spaceship at the specified index", this::changeSpaceshipPage));
        commands.add(new Command("discard", "Discards the specified component", this::discardComponent));
        commands.add(new Command("place-rocket", "Places rocket on the board, only if the spaceship is valid", this::placeRocket));

        commands.add(new Command("switch", "Switches to the specified page", this::switchPage));

        pageViewRenderersMap.put(PageView.COMMANDS, this::renderHelp);
        pageViewRenderersMap.put(PageView.SPACESHIP, this::renderSpaceship);
        pageViewRenderersMap.put(PageView.CHOOSE, this::renderSpaceshipChoices);
        pageViewRenderersMap.put(PageView.BOARD, this::renderBoard);
        pageViewRenderersMap.put(PageView.PLAYER, this::renderPlayers);
    }

    @Override
    public void loadWithParams(Map<String, Object> params) {
        currentGameSerial = -1;
        changingPage = false;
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
        changePageView(PageView.COMMANDS, null);
    }

    private void switchPage(String[] args) {
        if (args.length < 1 || args.length > 2) {
            printCommandResult("SYNTAX: switch [ spaceship | choices | player <color> | board ]");
            return;
        }
        String pageString = args[0];
        PageView pageView;
        try {
            pageView = PageView.valueOf(pageString.toUpperCase());
        } catch (IllegalArgumentException e) {
            printCommandResult("Invalid page. Options: spaceship, choices, player, board");
            return;
        }
        synchronized (gameLock) {
            if (pageView != PageView.CHOOSE && this.player.getSpaceshipPieces().size() > 1) {
                printCommandResult("Choose a spaceship first");
                return;
            }
            else if (pageView == PageView.CHOOSE && this.player.getSpaceshipPieces().size() == 1) {
                printCommandResult("Can't choose another spaceship");
                return;
            }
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

    private void chooseSpaceship(String[] args) {
        synchronized (gameLock) {
            if (player == null || player.getSpaceshipPieces().size() == 1) {
                printCommandResult("Can't choose another spaceship");
                return;
            }
        }
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(gamePhase.name() + "/spaceship/choose", spaceshipPieceIndex)
        );
        if (response.getType().equals(ServerMessageType.ACK.name())) {
            changePageView(PageView.SPACESHIP, null);
        }
        else {
            printCommandResult(response.getDescription());
        }
    }

    private void discardComponent(String[] args) {
        if (args.length != 2) {
            printCommandResult("SYNTAX: discard <row> <column>");
            return;
        }
        synchronized (gameLock) {
            if (player != null && player.getSpaceshipPieces().size() > 1) {
                printCommandResult("Choose a spaceship first");
                return;
            }
        }
        String selectedRow = args[0];
        String selectedCol = args[1];
        ComponentChoice position;
        Player player;
        synchronized (gameLock) {
            player = this.player;
        }
        try {
            int row = Integer.parseInt(selectedRow) - player.getSpaceship().getStartingRow();
            int col = Integer.parseInt(selectedCol) - player.getSpaceship().getStartingCol();
            position = new ComponentChoice(row, col);
        }
        catch (NumberFormatException e) {
            if (player != null && player.getSpaceship() != null) {
                Spaceship spaceship = player.getSpaceship();
                printCommandResult("Row must be a number between " +
                        spaceship.getStartingRow() +
                        " and " +
                        spaceship.getStartingRow() + spaceship.getTiles().length +
                        ", and column must be a number between" +
                        spaceship.getStartingCol() +
                        " and " +
                        spaceship.getStartingCol() + spaceship.getTiles()[0].length);
            }
            return;
        }
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(gamePhase.name() + "/components/discard", position)
        );
        if (!response.getType().equals(ServerMessageType.ACK.name())) {
            printCommandResult(response.getDescription());
        }
    }

    private void placeRocket(String[] args) {
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(gamePhase.name() + "/board/place-rocket", null)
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
            if (spaceshipPieceIndex >= this.player.getSpaceshipPieces().size()) {
                spaceshipPieceIndex = this.player.getSpaceshipPieces().size() - 1;
            }
            currentGameSerial = game.getSerial();
        }
        Object argument = null;
        synchronized (changingPageLock) {
            if (pageView == null) {
                pageView = PageView.SPACESHIP;
            }
            if (pageView == PageView.PLAYER) {
                argument = watchedPlayer;
            }
            synchronized (gameLock) {
                if (player != null && player.getSpaceshipPieces().size() > 1) {
                    pageView = PageView.CHOOSE;
                }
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
        synchronized (gameLock) {
            playerPhase = player.getPlayerPhase();
        }
        if (playerPhase == null) {
            return;
        }
        switch (playerPhase) {
            case IDLE -> ConsoleUtils.printToAndRestore("Fix your spaceship!", 1, 1);
            case SPACESHIP -> ConsoleUtils.printToAndRestore("Choose your spaceship!", 1, 1);
            case WAITING -> ConsoleUtils.printToAndRestore("Wait here! Other players are fixing their spaceship", 1, 1);
            default -> {
                // Prints nothing
            }
        }
    }

    private void renderHelp(Object argument) {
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

    private void renderSpaceship(Object argument) {
        Player player;
        synchronized (gameLock) {
            player = this.player;
        }
        if (player != null && player.getSpaceship() != null) {
            int baseRow = (ConsoleUtils.getHeight() - 5 - player.getSpaceship().getTiles().length * 3) / 2;
            int baseCol = (ConsoleUtils.getWidth() - player.getSpaceship().getTiles()[0].length * 5 - 2) / 2;
            SpaceshipDrawer spaceshipDrawer = new SpaceshipDrawer(player.getSpaceship());
            spaceshipDrawer.draw(baseRow, baseCol);
        }
    }

    private void changeSpaceshipPage(String[] args) {
        if (args.length != 1) {
            printCommandResult("SYNTAX: spaceship <spaceship_index>");
            return;
        }
        synchronized (gameLock) {
            if (player == null || player.getSpaceshipPieces().size() == 1) {
                printCommandResult("Can't choose another spaceship");
                return;
            }
        }
        String indexString = args[0];
        int pageIndex;
        List<Spaceship> pieces = new ArrayList<>();
        synchronized (gameLock) {
            Player player = this.player;
            if (player != null && player.getSpaceship() != null) {
                pieces.addAll(player.getSpaceshipPieces());
            }
        }
        try {
            pageIndex = Integer.parseInt(indexString);
        }
        catch (NumberFormatException e) {
            printCommandResult("Index must be a number between 1 and " + pieces.size());
            return;
        }
        if (pageIndex < 1 || pageIndex > pieces.size()) {
            printCommandResult("Index must be a number between 1 and " + pieces.size());
            return;
        }
        spaceshipPieceIndex = pageIndex - 1;
        changePageView(PageView.CHOOSE, null);
    }

    private void renderSpaceshipChoices(Object argument) {
        Spaceship spaceship = null;
        synchronized (gameLock) {
            Player player = this.player;
            if (player != null && player.getSpaceship() != null) {
                spaceship = player.getSpaceshipPieces().get(spaceshipPieceIndex);
            }
        }
        if (spaceship != null) {
            int baseRow = (ConsoleUtils.getHeight() - 5 - spaceship.getTiles().length * 3) / 2;
            int baseCol = (ConsoleUtils.getWidth() - spaceship.getTiles()[0].length * 5 - 2) / 2;
            int printedIndex = spaceshipPieceIndex + 1;
            ConsoleUtils.printToAndRestore(
                    "Spaceship " + printedIndex,
                    baseRow > 3 ? 2 : 1,
                    (ConsoleUtils.getWidth() - ("Spaceship " + printedIndex).length()) / 2
            );
            SpaceshipDrawer spaceshipDrawer = new SpaceshipDrawer(spaceship);
            spaceshipDrawer.draw(baseRow, baseCol);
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

    private void renderBoard(Object argument) {
        BoardDrawer drawer = new BoardDrawer(game.getBoard(), game.getPlayers());
        Integer[] dimensions = drawer.getDimensions();
        int baseRow = (ConsoleUtils.getHeight() - 4 - dimensions[0]) / 2;
        int baseCol = (ConsoleUtils.getWidth() - dimensions[1] * 2) / 2;
        drawer.draw(baseRow, baseCol);
    }
}
