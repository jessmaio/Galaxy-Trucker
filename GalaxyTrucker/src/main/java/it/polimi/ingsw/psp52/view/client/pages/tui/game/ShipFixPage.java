package it.polimi.ingsw.psp52.view.client.pages.tui.game;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.util.console.ConsoleUtils;
import it.polimi.ingsw.psp52.view.client.drawers.BoardDrawer;
import it.polimi.ingsw.psp52.view.client.drawers.SpaceshipDrawer;
import it.polimi.ingsw.psp52.view.client.pages.tui.TUIPage;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import it.polimi.ingsw.psp52.view.messages.dto.ComponentChoice;

import java.util.*;
import java.util.function.Consumer;

public class ShipFixPage extends TUIPage {
    private enum PageView {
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

    private PlayerColor watchedPlayer;

    private final Object gameLock = new Object();

    private long currentGameSerial;

    private int spaceshipPieceIndex = 0;

    public ShipFixPage() {
        super();
        commands.put("choose", this::choose);
        commands.put("spaceship", this::changeSpaceshipPage);
        commands.put("discard", this::discardComponent);
        commands.put("place-rocket", this::placeRocket);

        commands.put("switch", this::switchPage);

        pageViewRenderersMap.put(PageView.SPACESHIP, this::renderSpaceship);
        pageViewRenderersMap.put(PageView.CHOOSE, this::renderSpaceshipChoices);
        pageViewRenderersMap.put(PageView.BOARD, this::renderBoard);
        pageViewRenderersMap.put(PageView.PLAYER, this::renderPlayers);

        watchedPlayer = null;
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

    private boolean switchPage(String[] args) {
        if (args.length < 1 || args.length > 2) {
            printCommandResult("SYNTAX: switch [ spaceship | choices | player <color> | board ]");
            return false;
        }
        String pageString = args[0];
        PageView pageView;
        try {
            pageView = PageView.valueOf(pageString.toUpperCase());
        } catch (IllegalArgumentException e) {
            printCommandResult("Invalid page. Options: spaceship, choices, player, board");
            return false;
        }
        synchronized (gameLock) {
            if (pageView != PageView.CHOOSE && this.player.getSpaceshipPieces().size() > 1) {
                printCommandResult("Choose a spaceship first");
                return false;
            }
            else if (pageView == PageView.CHOOSE && this.player.getSpaceshipPieces().size() == 1) {
                printCommandResult("Can't choose another spaceship");
                return false;
            }
        }
        PlayerColor playerColor = null;
        if (args.length == 2) { // Only for player
            String arg = args[1];
            try {
                playerColor = PlayerColor.valueOf(arg.toUpperCase());
            }
            catch (IllegalArgumentException e) {
                printCommandResult("Invalid player color. Options: " + String.join(", ",
                        Arrays.stream(PlayerColor.values()).map(Enum::name).map(String::toLowerCase).toArray(String[]::new)));
                return false;
            }
            this.watchedPlayer = playerColor;
        }
        changePageView(pageView, playerColor);
        return false;
    }

    private boolean choose(String[] args) {
        synchronized (gameLock) {
            if (player == null || player.getSpaceshipPieces().size() == 1) {
                printCommandResult("Can't choose another spaceship");
                return false;
            }
        }
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(GamePhase.SHIP_FIX.name() + "/spaceship/choose", spaceshipPieceIndex)
        );
        if (response.getType().equals(ServerMessageType.ACK.name())) {
            changePageView(PageView.SPACESHIP, null);
        }
        else {
            printCommandResult(response.getDescription());
        }
        return false;
    }

    private boolean discardComponent(String[] args) {
        if (args.length != 2) {
            printCommandResult("SYNTAX: discard <row> <column>");
            return false;
        }
        synchronized (gameLock) {
            if (player != null && player.getSpaceshipPieces().size() > 1) {
                printCommandResult("Choose a spaceship first");
                return false;
            }
        }
        String selectedRow = args[0];
        String selectedCol = args[1];
        ComponentChoice position;
        try {
            int row = Integer.parseInt(selectedRow);
            int col = Integer.parseInt(selectedCol);
            position = new ComponentChoice(row, col);
        }
        catch (NumberFormatException e) {
            Player player;
            synchronized (gameLock) {
                player = this.player;
            }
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
            return false;
        }
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(GamePhase.SHIP_FIX.name() + "/components/discard", position)
        );
        if (!response.getType().equals(ServerMessageType.ACK.name())) {
            printCommandResult(response.getDescription());
        }
        return false;
    }

    private boolean placeRocket(String[] args) {
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(GamePhase.SHIP_FIX.name() + "/board/place-rocket", null)
        );
        if (!response.getType().equals(ServerMessageType.ACK.name())) {
            printCommandResult(response.getDescription());
        }
        return false;
    }

    private void updateGameStatus(Game game) {
        synchronized (gameLock) {
            if (game.getSerial() <= currentGameSerial) {
                return;
            }
        }
        if (game.getPhase() != GamePhase.SHIP_FIX) {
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

    private boolean changeSpaceshipPage(String[] args) {
        if (args.length != 1) {
            printCommandResult("SYNTAX: spaceship <spaceship_index>");
            return false;
        }
        synchronized (gameLock) {
            if (player == null || player.getSpaceshipPieces().size() == 1) {
                printCommandResult("Can't choose another spaceship");
                return false;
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
            return false;
        }
        if (pageIndex < 1 || pageIndex > pieces.size()) {
            printCommandResult("Index must be a number between 1 and " + pieces.size());
            return false;
        }
        spaceshipPieceIndex = pageIndex - 1;
        changePageView(PageView.CHOOSE, null);
        return false;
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
                    player.getUser().getUsername(),
                    baseRow > 3 ? 2 : 1,
                    (ConsoleUtils.getWidth() - player.getUser().getUsername().length()) / 2
            );
            SpaceshipDrawer spaceshipDrawer = new SpaceshipDrawer(player.getSpaceship());
            spaceshipDrawer.draw(baseRow, baseCol);
        }
    }

    private void renderBoard(Object argument) {
        BoardDrawer drawer = new BoardDrawer(game.getBoard(), game.getPlayers());
        Integer[] dimensions = drawer.getDimensions();
        int baseRow = (ConsoleUtils.getHeight() - 4 - dimensions[1]) / 2;
        int baseCol = (ConsoleUtils.getWidth() - dimensions[0] * 2) / 2;
        drawer.draw(baseRow, baseCol);
    }
}
