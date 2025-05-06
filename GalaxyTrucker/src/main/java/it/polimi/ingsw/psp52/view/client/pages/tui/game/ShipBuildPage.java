package it.polimi.ingsw.psp52.view.client.pages.tui.game;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.cards.Card;
import it.polimi.ingsw.psp52.model.components.Component;
import it.polimi.ingsw.psp52.util.console.ConsoleColor;
import it.polimi.ingsw.psp52.util.console.ConsoleString;
import it.polimi.ingsw.psp52.util.console.ConsoleUtils;
import it.polimi.ingsw.psp52.view.client.drawers.BoardDrawer;
import it.polimi.ingsw.psp52.view.client.drawers.SpaceshipDrawer;
import it.polimi.ingsw.psp52.view.client.drawers.cards.CardDrawer;
import it.polimi.ingsw.psp52.view.client.drawers.cards.CardDrawerFactory;
import it.polimi.ingsw.psp52.view.client.drawers.components.ComponentDrawer;
import it.polimi.ingsw.psp52.view.client.drawers.components.ComponentDrawerFactory;
import it.polimi.ingsw.psp52.view.client.pages.tui.TUIPage;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import it.polimi.ingsw.psp52.view.messages.dto.ComponentChoice;

import java.util.*;
import java.util.function.Consumer;

public class ShipBuildPage extends TUIPage {
    private enum PageView {
        SPACESHIP,
        COMPONENTS,
        PLAYER,
        BOARD,
        PILE
    }

    private PageView pageView;

    private final Object changingPageLock = new Object();

    private final EnumMap<PageView, Consumer<Object>> pageViewRenderersMap = new EnumMap<>(PageView.class);

    private int componentsPage = 1;
    private final int componentsPerPage = (ConsoleUtils.getHeight() / 4 - 1) * (ConsoleUtils.getWidth()) / 9;

    // TODO: we can call a server function that returns the game just when needed so it isn't saved locally
    private Game game;

    private PlayerColor watchedPlayer;

    private Card[] watchedPile;

    private final Object gameLock = new Object();

    private long currentGameSerial;

    private int hourglassTime;
    private Timer timer;

    public ShipBuildPage() {
        super();
        commands.put("look", this::lookPile);
        commands.put("take", this::takeComponent);
        commands.put("page", this::changeComponentPage);
        commands.put("return", this::returnComponent);
        commands.put("reserve", this::reserveComponent);
        commands.put("de-reserve", this::deReserveComponent);
        commands.put("rotate", this::rotateComponent);
        commands.put("place", this::placeComponent);
        commands.put("place-rocket", this::placeRocket);
        commands.put("rotate-hourglass", this::rotateHourglass);

        commands.put("switch", this::switchPage);

        pageViewRenderersMap.put(PageView.SPACESHIP, this::renderSpaceship);
        pageViewRenderersMap.put(PageView.COMPONENTS, this::renderComponents);
        pageViewRenderersMap.put(PageView.PLAYER, this::renderPlayers);
        pageViewRenderersMap.put(PageView.BOARD, this::renderBoard);
        pageViewRenderersMap.put(PageView.PILE, this::renderPile);

        hourglassTime = 60;

        watchedPlayer = null;
        watchedPile = new Card[0];
    }

    @Override
    public void renderSpecific(Map<String, Object> params) {

        pageView = PageView.SPACESHIP;
        if (params.containsKey("game")) {
            try {
                Game game = (Game) params.get("game");
                if (game.getBoard().getHourglassSlots() == null || game.getBoard().getHourglassSlots().length == 0) {
                    commands.remove("rotate-hourglass");
                }
                if (game.getLevel() == GameLevel.FIRST_FLIGHT) {
                    commands.remove("look");
                }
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
        else if (message.getType().equals(ServerMessageType.HOURGLASS.name())) {
            try {
                Integer duration = (Integer) message.getBody();
                startHourglass(duration);
            }
            catch (ClassCastException e) {
                // Do nothing
            }
        }
    }

    private boolean switchPage(String[] args) {
        if (args.length < 1 || args.length > 2) {
            printCommandResult("SYNTAX: switch [ spaceship | components | player <color> | board ]");
            return false;
        }
        String pageString = args[0];
        PageView pageView;
        try {
            pageView = PageView.valueOf(pageString.toUpperCase());
        } catch (IllegalArgumentException e) {
            printCommandResult("Invalid page. Options: spaceship, components, player, board");
            return false;
        }
        PlayerColor playerColor = null;
        if (args.length == 2) { // Only for player
            String arg = args[1];
            try {
                playerColor = PlayerColor.valueOf(arg.toUpperCase());
            } catch (IllegalArgumentException e) {
                printCommandResult("Invalid player color. Options: " + String.join(", ",
                        Arrays.stream(PlayerColor.values()).map(Enum::name).map(String::toLowerCase).toArray(String[]::new)));
                return false;
            }
            this.watchedPlayer = playerColor;
        }
        changePageView(pageView, playerColor);
        return false;
    }

    private boolean lookPile(String[] args) {
        if (args.length != 1) {
            printCommandResult("SYNTAX: look <pile_number>");
            return false;
        }
        String selected = args[0];
        int pileIndex;
        try {
            pileIndex = Integer.parseInt(selected);
        }
        catch (NumberFormatException e) {
            printCommandResult("Index must be a number between 1 and 3");
            return false;
        }
        if (pileIndex < 1 || pileIndex > 3) {
            printCommandResult("Index must be between 1 and 3");
            return false;
        }
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(GamePhase.SHIP_BUILD.name() + "/piles/look", pileIndex)
        );
        if (response.getType().equals(ServerMessageType.PILE.name())) {
            Card[] pile = (Card[]) response.getBody();
            watchedPile = pile;
            changePageView(PageView.PILE, pile);
        }
        else {
            printCommandResult(response.getDescription());
        }
        return false;
    }

    private boolean takeComponent(String[] args) {
        if (args.length != 1) {
            printCommandResult("SYNTAX: take <component_number>");
            return false;
        }
        String selected = args[0];
        int componentIndex;
        try {
            componentIndex = Integer.parseInt(selected);
        }
        catch (NumberFormatException e) {
            printCommandResult("Index must be a number between 0 and " + (game.getComponents().length - 1));
            return false;
        }
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(GamePhase.SHIP_BUILD.name() + "/components/take", componentIndex)
        );
        if (response.getType().equals(ServerMessageType.ACK.name())) {
            changePageView(PageView.SPACESHIP, null);
        }
        else {
            printCommandResult(response.getDescription());
        }
        return false;
    }

    private boolean returnComponent(String[] args) {
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(GamePhase.SHIP_BUILD.name() + "/components/return", null)
        );
        if (!response.getType().equals(ServerMessageType.ACK.name())) {
            printCommandResult(response.getDescription());
        }
        return false;
    }

    private boolean reserveComponent(String[] args) {
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(GamePhase.SHIP_BUILD.name() + "/components/reserve", null)
        );
        if (!response.getType().equals(ServerMessageType.ACK.name())) {
            printCommandResult(response.getDescription());
        }
        return false;
    }

    private boolean deReserveComponent(String[] args) {
        if (args.length != 1) {
            printCommandResult("SYNTAX: take <component_number>");
            return false;
        }
        String selected = args[0];
        int componentIndex;
        try {
            componentIndex = Integer.parseInt(selected);
        }
        catch (NumberFormatException e) {
            printCommandResult("Index must be a number between 0 and 1");
            return false;
        }
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(GamePhase.SHIP_BUILD.name() + "/components/de-reserve", componentIndex)
        );
        if (!response.getType().equals(ServerMessageType.ACK.name())) {
            printCommandResult(response.getDescription());
        }
        return false;
    }

    private boolean rotateComponent(String[] args) {
        if (args.length != 1) {
            printCommandResult("SYNTAX: rotate [ left | right ]");
            return false;
        }
        String directionString = args[0];
        Direction direction;
        try {
            direction = Direction.valueOf(directionString.toUpperCase());
        } catch (IllegalArgumentException e) {
            printCommandResult("Invalid direction. Options: left, right");
            return false;
        }
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(GamePhase.SHIP_BUILD.name() + "/components/rotate", direction)
        );
        if (!response.getType().equals(ServerMessageType.ACK.name())) {
            printCommandResult(response.getDescription());
        }
        return false;
    }

    private boolean placeComponent(String[] args) {
        if (args.length != 2) {
            printCommandResult("SYNTAX: place <row> <column>");
            return false;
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
                player = game.getPlayers().stream()
                        .filter((p) -> p.getUser().equals(ClientController.getInstance().getUser()))
                        .findFirst()
                        .orElse(null);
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
                new Message<>(GamePhase.SHIP_BUILD.name() + "/components/place", position)
        );
        if (!response.getType().equals(ServerMessageType.ACK.name())) {
            printCommandResult(response.getDescription());
        }
        return false;
    }

    private boolean placeRocket(String[] args) {
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(GamePhase.SHIP_BUILD.name() + "/board/place-rocket", null)
        );
        if (!response.getType().equals(ServerMessageType.ACK.name())) {
            printCommandResult(response.getDescription());
        }
        return false;
    }

    private boolean rotateHourglass(String[] args) {
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(GamePhase.SHIP_BUILD.name() + "/hourglass/rotate", null)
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
        if (game.getPhase() != GamePhase.SHIP_BUILD) {
            Map<String, Object> params = new HashMap<>();
            params.put("game", game);
            ClientController.getInstance().getPagesManager().loadPage("game/" + game.getPhase().name().toLowerCase(), params);
            return;
        }
        synchronized (gameLock) {
            this.game = game;
            currentGameSerial = game.getSerial();
        }
        Object argument = null;
        synchronized (changingPageLock) {
            if (pageView == PageView.PILE) {
                argument = watchedPile;
            }
            else if (pageView == PageView.PLAYER) {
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
        }
    }

    private void renderSpaceship(Object argument) {
        Player player;
        synchronized (gameLock) {
            player = game.getPlayers().stream()
                    .filter((p) -> p.getUser().equals(ClientController.getInstance().getUser()))
                    .findFirst()
                    .orElse(null);
        }
        if (player != null && player.getSpaceship() != null) {
            int baseRow = (ConsoleUtils.getHeight() - 5 - player.getSpaceship().getTiles().length * 3) / 2;
            int baseCol = (ConsoleUtils.getWidth() - player.getSpaceship().getTiles()[0].length * 5 - 17) / 2;
            SpaceshipDrawer spaceshipDrawer = new SpaceshipDrawer(player.getSpaceship());
            spaceshipDrawer.draw(baseRow, baseCol);
            int baseColAfterSpaceship = baseCol + player.getSpaceship().getTiles()[0].length * 5 + 5;
            ConsoleUtils.printToAndRestore("Reserved", baseRow + 2, baseColAfterSpaceship);
            for (int i = 0; i < player.getReservedComponents().length; i++) {
                if (player.getReservedComponents()[i] == null) {
                    ConsoleUtils.saveCursorPosition();
                    ConsoleUtils.saveColor();
                    for (int j = 0; j < 3; j++) {
                        for (int k = 0; k < 5; k++) {
                            ConsoleUtils.printTo(new ConsoleString("█", ConsoleColor.GREY),
                                    baseRow + 3 + j,
                                    baseColAfterSpaceship + i * 5 + k
                            );
                        }
                    }
                    ConsoleUtils.restoreCursorPosition();
                    ConsoleUtils.restoreColor();
                }
                else {
                    ComponentDrawer componentDrawer = ComponentDrawerFactory.factory(player.getReservedComponents()[i]);
                    componentDrawer.draw(baseRow + 3, baseColAfterSpaceship + i * 5);
                }
            }
            ConsoleUtils.printToAndRestore("Hand", baseRow + 8, baseColAfterSpaceship);
            if (player.getHand() == null) {
                ConsoleUtils.saveCursorPosition();
                ConsoleUtils.saveColor();
                for (int i = 0; i < 3; i++) {
                    for (int j = 0; j < 5; j++) {
                        ConsoleUtils.printTo(new ConsoleString("█", ConsoleColor.GREY), baseRow + 9 + i, baseColAfterSpaceship + j);
                    }
                }
                ConsoleUtils.restoreCursorPosition();
                ConsoleUtils.restoreColor();
            }
            else {
                ComponentDrawer componentDrawer = ComponentDrawerFactory.factory(player.getHand());
                componentDrawer.draw(baseRow + 9, baseColAfterSpaceship);
            }
        }
    }

    private boolean changeComponentPage(String[] args) {
        if (args.length != 1) {
            printCommandResult("SYNTAX: page <page_number>");
            return false;
        }
        String indexString = args[0];
        int pageIndex;
        int componentsSize;
        synchronized (gameLock) {
            componentsSize = game.getComponents().length;
        }
        try {
            pageIndex = Integer.parseInt(indexString);
        }
        catch (NumberFormatException e) {
            printCommandResult("Index must be a number between 1 and " + ((componentsSize - 1) / componentsPerPage + 1));
            return false;
        }
        if (pageIndex < 1 || pageIndex > (componentsSize - 1) / componentsPerPage + 1) {
            printCommandResult("Index must be a number between 1 and " + ((componentsSize - 1) / componentsPerPage + 1));
            return false;
        }
        componentsPage = pageIndex;
        changePageView(PageView.COMPONENTS, null);
        return false;
    }

    private void renderComponents(Object argument) {
        int rows = ConsoleUtils.getHeight() / 4 - 1;
        int columns = (ConsoleUtils.getWidth()) / 9;

        int componentsSize;
        int pageStartIndex = componentsPerPage * (componentsPage - 1);
        int pageEndIndex = componentsPerPage * componentsPage;
        Component[] componentsToRender;
        synchronized (gameLock) {
            componentsSize = game.getComponents().length;
            componentsToRender = Arrays.copyOfRange(game.getComponents(),
                    Math.max(0, pageStartIndex), Math.min(game.getComponents().length, pageEndIndex));
        }

        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                if (row * columns + column < componentsToRender.length) {
                    ConsoleUtils.printToAndRestore(String.format("%3d", pageStartIndex + row * columns + column), row * 4 + 3, column * 9 + 1);
                    Component component = componentsToRender[row * columns + column];
                    if (component != null) {
                        component.discover();
                        ComponentDrawer drawer = ComponentDrawerFactory.factory(component);
                        drawer.draw(row * 4 + 2, column * 9 + 4);
                    }
                }
            }
        }

        int spaceTakenByComponents = columns * 9 - 1;
        int spaceTakenByPageNumbers = (componentsSize / componentsPerPage + 1) * 2 - 1;
        int startPagePrintIndex = (spaceTakenByComponents - spaceTakenByPageNumbers) / 2;
        for (int i = 1; i <= (componentsSize / componentsPerPage) + 1; i++) {
            ConsoleString pageNumberRep;
            if (i == componentsPage) {
                pageNumberRep = new ConsoleString(String.valueOf(i), ConsoleColor.AQUA);
            }
            else {
                pageNumberRep = new ConsoleString(String.valueOf(i), ConsoleColor.WHITE);
            }
            ConsoleUtils.printToAndRestore(pageNumberRep, 1 + rows * 4, startPagePrintIndex + i * 2);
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
            int baseCol = (ConsoleUtils.getWidth() - player.getSpaceship().getTiles()[0].length * 5 - 17) / 2;
            ConsoleUtils.printToAndRestore(
                    player.getUser().getUsername(),
                    baseRow > 3 ? 2 : 1,
                    (ConsoleUtils.getWidth() - player.getUser().getUsername().length()) / 2
            );
            SpaceshipDrawer spaceshipDrawer = new SpaceshipDrawer(player.getSpaceship());
            spaceshipDrawer.draw(baseRow, baseCol);
            int baseColAfterSpaceship = baseCol + player.getSpaceship().getTiles()[0].length * 5 + 5;
            ConsoleUtils.printToAndRestore("Reserved", baseRow + 2, baseColAfterSpaceship);
            for (int i = 0; i < player.getReservedComponents().length; i++) {
                if (player.getReservedComponents()[i] == null) {
                    ConsoleUtils.saveCursorPosition();
                    ConsoleUtils.saveColor();
                    for (int j = 0; j < 3; j++) {
                        for (int k = 0; k < 5; k++) {
                            ConsoleUtils.printTo(new ConsoleString("█", ConsoleColor.GREY),
                                    baseRow + 3 + j,
                                    baseColAfterSpaceship + i * 5 + k
                            );
                        }
                    }
                    ConsoleUtils.restoreCursorPosition();
                    ConsoleUtils.restoreColor();
                }
                else {
                    ComponentDrawer componentDrawer = ComponentDrawerFactory.factory(player.getReservedComponents()[i]);
                    componentDrawer.draw(baseRow + 3, baseColAfterSpaceship + i * 5);
                }
            }
            ConsoleUtils.printToAndRestore("Hand", baseRow + 8, baseColAfterSpaceship);
            if (player.getHand() == null) {
                ConsoleUtils.saveCursorPosition();
                ConsoleUtils.saveColor();
                for (int i = 0; i < 3; i++) {
                    for (int j = 0; j < 5; j++) {
                        ConsoleUtils.printTo(new ConsoleString("█", ConsoleColor.GREY), baseRow + 9 + i, baseColAfterSpaceship + j);
                    }
                }
                ConsoleUtils.restoreCursorPosition();
                ConsoleUtils.restoreColor();
            }
            else {
                ComponentDrawer componentDrawer = ComponentDrawerFactory.factory(player.getHand());
                componentDrawer.draw(baseRow + 9, baseColAfterSpaceship);
            }
        }
    }

    private void renderBoard(Object argument) {
        BoardDrawer drawer = new BoardDrawer(game.getBoard(), game.getPlayers());
        Integer[] dimensions = drawer.getDimensions();
        int baseRow = (ConsoleUtils.getHeight() - 4 - dimensions[1]) / 2;
        int baseCol = (ConsoleUtils.getWidth() - dimensions[0] * 2) / 2;
        drawer.draw(baseRow, baseCol);
    }

    private void renderPile(Object argument) {
        Card[] pile = (Card[]) argument;
        int baseRow = (ConsoleUtils.getHeight() - 4 - 16) / 2;
        int baseCol = (ConsoleUtils.getWidth() - pile.length * 23 ) / 2;
        for (Card card : pile) {
            CardDrawer drawer = CardDrawerFactory.factory(card);
            drawer.draw(baseRow, baseCol);
            baseCol += 23;
        }
    }

    private void startHourglass(int duration) {
        timer = new Timer();
        int delay = duration / 60;
        hourglassTime = 60;
        updateHourglass();
        timer.scheduleAtFixedRate(new TimerTask() {
            public void run() {
                updateHourglass();
            }
        }, delay, delay);
    }

    private void updateHourglass() {
        ConsoleUtils.printToAndRestore(String.format("%02d", hourglassTime), 1, 1);
        if (hourglassTime == 0) {
            timer.cancel();
        }
        hourglassTime--;
    }
}
