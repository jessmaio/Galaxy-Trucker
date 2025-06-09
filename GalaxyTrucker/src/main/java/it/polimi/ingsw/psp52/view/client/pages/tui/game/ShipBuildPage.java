package it.polimi.ingsw.psp52.view.client.pages.tui.game;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.cards.Card;
import it.polimi.ingsw.psp52.model.components.Component;
import it.polimi.ingsw.psp52.util.console.ConsoleColor;
import it.polimi.ingsw.psp52.util.console.ConsoleString;
import it.polimi.ingsw.psp52.util.console.ConsoleUtils;
import it.polimi.ingsw.psp52.view.client.tui.drawers.BoardDrawer;
import it.polimi.ingsw.psp52.view.client.tui.drawers.SpaceshipDrawer;
import it.polimi.ingsw.psp52.view.client.tui.drawers.cards.CardDrawer;
import it.polimi.ingsw.psp52.view.client.tui.drawers.cards.CardDrawerFactory;
import it.polimi.ingsw.psp52.view.client.tui.drawers.components.ComponentDrawer;
import it.polimi.ingsw.psp52.view.client.tui.drawers.components.ComponentDrawerFactory;
import it.polimi.ingsw.psp52.view.client.tui.commands.Command;
import it.polimi.ingsw.psp52.view.client.pages.tui.TUIPage;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import it.polimi.ingsw.psp52.view.messages.dto.ComponentChoice;

import java.util.*;
import java.util.function.Consumer;

public class ShipBuildPage extends TUIPage {
    private static final GamePhase gamePhase = GamePhase.SHIP_BUILD;

    private enum PageView {
        COMMANDS,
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

    private Game game;

    private Player player;

    private PlayerColor watchedPlayer = null;

    private Card[] watchedPile = new Card[0];

    private final Object gameLock = new Object();

    private long currentGameSerial;

    private int hourglassTime = 60;
    private Timer timer;

    private boolean changingPage = false;

    public ShipBuildPage() {
        super();
        commands.add(new Command("look", "Looks at the specified cards pile", this::lookPile));
        commands.add(new Command("take", "Takes the specified component", this::takeComponent));
        commands.add(new Command("page", "Switches components page", this::changeComponentPage));
        commands.add(new Command("return", "Returns the component in hand to the pile", this::returnComponent));
        commands.add(new Command("reserve", "Reserves the component in hand", this::reserveComponent));
        commands.add(new Command("de-reserve", "Takes the reserved component", this::deReserveComponent));
        commands.add(new Command("rotate", "Rotates the component in hand in the specified direction", this::rotateComponent));
        commands.add(new Command("place", "Connects the component in hand to the spaceship", this::placeComponent));
        commands.add(new Command("place-rocket", "Places rocket on the board, terminating build phase", this::placeRocket));
        commands.add(new Command("rotate-hourglass", "Rotates the hourglass", this::rotateHourglass));

        // TODO: remove in final version
        commands.add(new Command("fastship", "Instantly build a spaceship", this::fastship));


        commands.add(new Command("switch", "Switches to the specified page", this::switchPage));

        pageViewRenderersMap.put(PageView.COMMANDS, this::renderHelp);
        pageViewRenderersMap.put(PageView.SPACESHIP, this::renderSpaceship);
        pageViewRenderersMap.put(PageView.COMPONENTS, this::renderComponents);
        pageViewRenderersMap.put(PageView.PLAYER, this::renderPlayers);
        pageViewRenderersMap.put(PageView.BOARD, this::renderBoard);
        pageViewRenderersMap.put(PageView.PILE, this::renderPile);
    }

    @Override
    public void loadWithParams(Map<String, Object> params) {
        currentGameSerial = -1;
        changingPage = false;
        pageView = PageView.SPACESHIP;
        if (params.containsKey("game")) {
            try {
                Game game = (Game) params.get("game");
                if (game.getBoard().getHourglassSlots() == null || game.getBoard().getHourglassSlots().length == 0) {
                    commands.remove(new Command("rotate-hourglass", "", null));
                }
                if (game.getLevel() == GameLevel.FIRST_FLIGHT) {
                    commands.remove(new Command("look", "", null));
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

    @Override
    protected void help(String[] args) {
        changePageView(PageView.COMMANDS, null);
    }

    private void switchPage(String[] args) {
        if (args.length < 1 || args.length > 2) {
            printCommandResult("SYNTAX: switch [ spaceship | components | player <color> | board ]");
            return;
        }
        String pageString = args[0];
        PageView pageView;
        try {
            pageView = PageView.valueOf(pageString.toUpperCase());
        } catch (IllegalArgumentException e) {
            printCommandResult("Invalid page. Options: spaceship, components, player, board");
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

    private void lookPile(String[] args) {
        if (args.length != 1) {
            printCommandResult("SYNTAX: look <pile_number>");
            return;
        }
        String selected = args[0];
        int pileIndex;
        try {
            pileIndex = Integer.parseInt(selected);
        }
        catch (NumberFormatException e) {
            printCommandResult("Index must be a number between 1 and 3");
            return;
        }
        if (pileIndex < 1 || pileIndex > 3) {
            printCommandResult("Index must be between 1 and 3");
            return;
        }
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(gamePhase.name() + "/piles/look", pileIndex)
        );
        if (response.getType().equals(ServerMessageType.PILE.name())) {
            Card[] pile = (Card[]) response.getBody();
            watchedPile = pile;
            changePageView(PageView.PILE, pile);
        }
        else {
            printCommandResult(response.getDescription());
        }
    }

    private void takeComponent(String[] args) {
        if (args.length != 1) {
            printCommandResult("SYNTAX: take <component_number>");
            return;
        }
        String selected = args[0];
        int componentIndex;
        int componentsSize;
        synchronized (gameLock) {
            componentsSize = game.getComponents().length;
        }
        try {
            componentIndex = Integer.parseInt(selected) - 1;
            if (componentIndex < 0 || componentIndex >= componentsSize) {
                printCommandResult("Index must be a number between 1 and " + (componentsSize));
                return;
            }
        }
        catch (NumberFormatException e) {
            printCommandResult("Index must be a number between 1 and " + (componentsSize));
            return;
        }
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(gamePhase.name() + "/components/take", componentIndex)
        );
        if (response.getType().equals(ServerMessageType.ACK.name())) {
            changePageView(PageView.SPACESHIP, null);
        }
        else {
            printCommandResult(response.getDescription());
        }
    }

    private void returnComponent(String[] args) {
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(gamePhase.name() + "/components/return", null)
        );
        if (!response.getType().equals(ServerMessageType.ACK.name())) {
            printCommandResult(response.getDescription());
        }
    }

    private void reserveComponent(String[] args) {
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(gamePhase.name() + "/components/reserve", null)
        );
        if (!response.getType().equals(ServerMessageType.ACK.name())) {
            printCommandResult(response.getDescription());
        }
    }

    private void deReserveComponent(String[] args) {
        if (args.length != 1) {
            printCommandResult("SYNTAX: de-reserve <component_number>");
            return;
        }
        String selected = args[0];
        int componentIndex;
        try {
            componentIndex = Integer.parseInt(selected) - 1;
            if (componentIndex < 0 || componentIndex > 1) {
                printCommandResult("Index must be a number between 1 and 2");
                return;
            }
        }
        catch (NumberFormatException e) {
            printCommandResult("Index must be a number between 1 and 2");
            return;
        }
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(gamePhase.name() + "/components/de-reserve", componentIndex)
        );
        if (!response.getType().equals(ServerMessageType.ACK.name())) {
            printCommandResult(response.getDescription());
        }
    }

    private void rotateComponent(String[] args) {
        if (args.length != 1) {
            printCommandResult("SYNTAX: rotate [ l(eft) | r(ight) ]");
            return;
        }
        String directionString = args[0];
        Direction direction;
        try {
            if (directionString.equals("l")) {
                direction = Direction.LEFT;
            }
            else if (directionString.equals("r")) {
                direction = Direction.RIGHT;
            }
            else {
                direction = Direction.valueOf(directionString.toUpperCase());
            }
        } catch (IllegalArgumentException e) {
            printCommandResult("Invalid direction. Options: l(eft), r(ight)");
            return;
        }
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(gamePhase.name() + "/components/rotate", direction)
        );
        if (!response.getType().equals(ServerMessageType.ACK.name())) {
            printCommandResult(response.getDescription());
        }
    }

    private void placeComponent(String[] args) {
        if (args.length != 2) {
            printCommandResult("SYNTAX: place <row> <column>");
            return;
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
                new Message<>(gamePhase.name() + "/components/place", position)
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

    private void rotateHourglass(String[] args) {
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(gamePhase.name() + "/hourglass/rotate", null)
        );
        if (!response.getType().equals(ServerMessageType.ACK.name())) {
            printCommandResult(response.getDescription());
        }
    }

    // TODO: remove in final version
    private void fastship(String[] args) {
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(gamePhase.name() + "/board/fastship", null)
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
            this.player = game.getPlayers().stream()
                    .filter((p) -> p.getUser().equals(ClientController.getInstance().getUser()))
                    .findFirst()
                    .orElse(null);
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
            case IDLE -> ConsoleUtils.printToAndRestore("Build your spaceship!", 1, 1);
            case WAITING -> ConsoleUtils.printToAndRestore("Wait here! Other players are finishing building", 1, 1);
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
            int baseCol = (ConsoleUtils.getWidth() - player.getSpaceship().getTiles()[0].length * 5 - 17) / 2;
            SpaceshipDrawer spaceshipDrawer = new SpaceshipDrawer(player.getSpaceship(), true);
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

    private void changeComponentPage(String[] args) {
        if (args.length != 1) {
            printCommandResult("SYNTAX: page <page_number>");
            return;
        }
        if (pageView != PageView.COMPONENTS) {
            printCommandResult("Switch to components page first");
            return;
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
            return;
        }
        if (pageIndex < 1 || pageIndex > (componentsSize - 1) / componentsPerPage + 1) {
            printCommandResult("Index must be a number between 1 and " + ((componentsSize - 1) / componentsPerPage + 1));
            return;
        }
        componentsPage = pageIndex;
        changePageView(PageView.COMPONENTS, null);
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
                    ConsoleUtils.printToAndRestore(String.format("%3d", pageStartIndex + row * columns + column + 1), row * 4 + 3, column * 9 + 1);
                    Component component = componentsToRender[row * columns + column];
                    if (component != null) {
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
                    new ConsoleString(
                            player.getUser().getDisplayUsername(32),
                            ConsoleColor.valueOf(player.getColor().name())
                    ),
                    baseRow > 3 ? 2 : 1,
                    (ConsoleUtils.getWidth() - player.getUser().getDisplayUsername(32).length()) / 2
            );
            SpaceshipDrawer spaceshipDrawer = new SpaceshipDrawer(player.getSpaceship(), true);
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
        int baseRow = (ConsoleUtils.getHeight() - 4 - dimensions[0]) / 2;
        int baseCol = (ConsoleUtils.getWidth() - dimensions[1] * 2) / 2;
        drawer.draw(baseRow, baseCol);
    }

    private void renderPile(Object argument) {
        Card[] pile = (Card[]) argument;
        int baseRow = (ConsoleUtils.getHeight() - 5 - 16) / 2;
        int baseCol = (ConsoleUtils.getWidth() - pile.length * 23 ) / 2;
        for (Card card : pile) {
            CardDrawer drawer = CardDrawerFactory.factory(card);
            drawer.draw(baseRow, baseCol);
            baseCol += 23;
        }
    }

    private void startHourglass(int duration) {
        timer = new Timer();
        int delay = 1000;
        hourglassTime = duration;
        updateHourglass();
        timer.scheduleAtFixedRate(new TimerTask() {
            public void run() {
                updateHourglass();
            }
        }, delay, delay);
    }

    private void updateHourglass() {
        ConsoleUtils.printToAndRestore(String.format("%-2d", hourglassTime), 2, 1);
        if (hourglassTime == 0) {
            timer.cancel();
        }
        hourglassTime--;
    }
}
