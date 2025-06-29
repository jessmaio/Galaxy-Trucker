package it.polimi.ingsw.psp52.view.client.pages.tui.game;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.controller.client.ClientPlayerController;
import it.polimi.ingsw.psp52.controller.strategies.ResourceTransactionsStrategy;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.resources.Resource;
import it.polimi.ingsw.psp52.util.console.ConsoleColor;
import it.polimi.ingsw.psp52.util.console.ConsoleString;
import it.polimi.ingsw.psp52.util.console.ConsoleUtils;
import it.polimi.ingsw.psp52.view.client.tui.drawers.BoardDrawer;
import it.polimi.ingsw.psp52.view.client.tui.drawers.SpaceshipDrawer;
import it.polimi.ingsw.psp52.view.client.tui.drawers.resources.ResourceDrawer;
import it.polimi.ingsw.psp52.view.client.tui.drawers.resources.ResourceDrawerFactory;
import it.polimi.ingsw.psp52.view.client.tui.commands.Command;
import it.polimi.ingsw.psp52.view.client.pages.tui.TUIPage;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import it.polimi.ingsw.psp52.view.messages.dto.ResourcePlacement;
import it.polimi.ingsw.psp52.view.messages.dto.ResourceTransaction;

import java.util.*;
import java.util.function.Consumer;

public class ShipLoadPage extends TUIPage {
    private static final GamePhase gamePhase = GamePhase.SHIP_LOAD;

    private enum PageView {
        COMMANDS,
        SPACESHIP,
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

    private final List<ResourceTransaction> transactions = new ArrayList<>();

    private boolean changingPage = false;

    public ShipLoadPage() {
        super();
        commands.add(new Command("load", "Loads the resource to the component", this::loadResource));
        commands.add(new Command("unload", "Unloads the resource from the component", this::unloadResource));
        commands.add(new Command("move", "Moves the resource from one component to another", this::moveResource));
        commands.add(new Command("autoload", "Loads and unloads the resources automatically", this::autoloadResources));
        commands.add(new Command("commit", "Commits all the resource transactions", this::commitTransactions));

        commands.add(new Command("switch", "Switches to the specified page", this::switchPage));

        pageViewRenderersMap.put(PageView.COMMANDS, this::renderHelp);
        pageViewRenderersMap.put(PageView.SPACESHIP, this::renderSpaceship);
        pageViewRenderersMap.put(PageView.BOARD, this::renderBoard);
        pageViewRenderersMap.put(PageView.PLAYER, this::renderPlayers);
    }

    @Override
    public void loadWithParams(Map<String, Object> params) {
        currentGameSerial = -1;
        changingPage = false;
        pageView = PageView.SPACESHIP;
        if (params.containsKey("game")) {
            try {
                Game game = (Game) params.get("game");
                updateGameStatus(game, false);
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
                updateGameStatus(game, false);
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
            printCommandResult("SYNTAX: switch [ spaceship | player <color> | board ]");
            return;
        }
        String pageString = args[0];
        PageView pageView;
        try {
            pageView = PageView.valueOf(pageString.toUpperCase());
        } catch (IllegalArgumentException e) {
            printCommandResult("Invalid page. Options: spaceship, player, board");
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

    private void loadResource(String[] args) {
        if (args.length != 6 || !args[2].equals("to")) {
            printCommandResult("SYNTAX: load [ granted | revoked ] <index> to <row> <column> <component_slot>");
            return;
        }
        String buffer = args[0];
        ResourcePlacement from;
        ResourcePlacement to = ResourcePlacement.COMPONENT;
        switch (buffer) {
            case "granted" -> from = ResourcePlacement.GRANTED_BUFFER;
            case "revoked" -> from = ResourcePlacement.REVOKED_BUFFER;
            default -> {
                printCommandResult("Invalid source. Valid options: granted, revoked");
                return;
            }
        }
        String selectedIndex = args[1];
        String selectedRow = args[3];
        String selectedCol = args[4];
        String selectedSlot = args[5];
        ResourceTransaction newTransaction;
        try {
            synchronized (gameLock) {
                int index = Integer.parseInt(selectedIndex) - 1;
                int row = Integer.parseInt(selectedRow) - player.getSpaceship().getStartingRow();
                int col = Integer.parseInt(selectedCol) - player.getSpaceship().getStartingCol();
                int slot = Integer.parseInt(selectedSlot) - 1;
                newTransaction = new ResourceTransaction(from, to, index, row, col, slot);
            }
        }
        catch (NumberFormatException e) {
            printCommandResult("Invalid indices");
            return;
        }
        synchronized (gameLock) {
            if (player.getController().storeResources(List.of(newTransaction))) {
                transactions.add(newTransaction);
                updateGameStatus(game, true);
            }
            else {
                printCommandResult("Transaction failed");
            }
        }
    }

    private void unloadResource(String[] args) {
        if (args.length != 5 || !args[3].equals("to")) {
            printCommandResult("SYNTAX: unload <row> <column> <component_slot> to [ granted | revoked ]");
            return;
        }
        String buffer = args[4];
        ResourcePlacement from = ResourcePlacement.COMPONENT;
        ResourcePlacement to;
        switch (buffer) {
            case "granted" -> to = ResourcePlacement.GRANTED_BUFFER;
            case "revoked" -> to = ResourcePlacement.REVOKED_BUFFER;
            default -> {
                printCommandResult("Invalid target. Valid options: granted, revoked");
                return;
            }
        }
        String selectedRow = args[0];
        String selectedCol = args[1];
        String selectedSlot = args[2];
        ResourceTransaction newTransaction;
        try {
            int row = Integer.parseInt(selectedRow) - player.getSpaceship().getStartingRow();
            int col = Integer.parseInt(selectedCol) - player.getSpaceship().getStartingCol();
            int slot = Integer.parseInt(selectedSlot) - 1;
            newTransaction = new ResourceTransaction(from, to, 0, row, col, slot);
        }
        catch (NumberFormatException e) {
            printCommandResult("Invalid indices");
            return;
        }
        synchronized (gameLock) {
            if (player.getController().storeResources(List.of(newTransaction))) {
                transactions.add(newTransaction);
                updateGameStatus(game, true);
            }
            else {
                printCommandResult("Transaction failed");
            }
        }
    }

    private void moveResource(String[] args) {
        if (args.length != 7 || !args[3].equals("to")) {
            printCommandResult("SYNTAX: move <source_row> <source_column> <source_slot> to <target_row> <target_column> <target_slot>");
            return;
        }
        ResourcePlacement from = ResourcePlacement.COMPONENT;
        ResourcePlacement to = ResourcePlacement.GRANTED_BUFFER;
        String selectedSourceRow = args[0];
        String selectedSourceCol = args[1];
        String selectedSourceSlot = args[2];
        String selectedTargetRow = args[4];
        String selectedTargetCol = args[5];
        String selectedTargetSlot = args[6];
        List<ResourceTransaction> newTransactions = new ArrayList<>();
        try {
            synchronized (gameLock) {
                int row = Integer.parseInt(selectedSourceRow) - player.getSpaceship().getStartingRow();
                int col = Integer.parseInt(selectedSourceCol) - player.getSpaceship().getStartingCol();
                int slot = Integer.parseInt(selectedSourceSlot) - 1;
                newTransactions.add(new ResourceTransaction(from, to, 0, row, col, slot));
                row = Integer.parseInt(selectedTargetRow) - player.getSpaceship().getStartingRow();
                col = Integer.parseInt(selectedTargetCol) - player.getSpaceship().getStartingCol();
                slot = Integer.parseInt(selectedTargetSlot) - 1;
                newTransactions.add(new ResourceTransaction(to, from, player.getGrantedResources().size(), row, col, slot));
            }
        }
        catch (NumberFormatException e) {
            printCommandResult("Invalid indices");
            return;
        }
        synchronized (gameLock) {
            if (player.getController().storeResources(newTransactions)) {
                transactions.addAll(newTransactions);
                updateGameStatus(game, true);
            }
            else {
                printCommandResult("Transaction failed");
            }
        }
    }

    private void autoloadResources(String[] args) {
        synchronized (gameLock) {
            List<ResourceTransaction> newTransactions = Arrays.stream((new ResourceTransactionsStrategy()).getDefault(player)).toList();
            if (player.getController().storeResources(newTransactions)) {
                transactions.addAll(newTransactions);
                updateGameStatus(game, true);
            }
            else {
                printCommandResult("Transactions failed");
            }
        }
    }

    private void commitTransactions(String[] args) {
        ResourceTransaction[] resourceTransactions;
        synchronized (gameLock) {
            resourceTransactions = transactions.toArray(ResourceTransaction[]::new);
        }
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(gamePhase.name() + "/spaceship/load", resourceTransactions)
        );
        if (!response.getType().equals(ServerMessageType.ACK.name())) {
            printCommandResult(response.getDescription());
        }
    }

    private void updateGameStatus(Game game, boolean forced) {
        synchronized (gameLock) {
            if (changingPage || (!forced && game.getSerial() <= currentGameSerial)) {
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
            new ClientPlayerController(this.player);
            this.player.getController().storeResources(transactions);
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
        synchronized (gameLock) {
            playerPhase = player.getPlayerPhase();
        }
        if (playerPhase == null) {
            return;
        }
        switch (playerPhase) {
            case LOADING -> ConsoleUtils.printToAndRestore("Load your resources onto the spaceship", 1, 1);
            case WAITING -> ConsoleUtils.printToAndRestore("Wait here! Other players are loading their spaceship", 1, 1);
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

    private void renderSpaceship(Object argument) {
        synchronized (gameLock) {
            if (player != null && player.getSpaceship() != null) {
                int baseRow = (ConsoleUtils.getHeight() - 5 - player.getSpaceship().getTiles().length * 3) / 2;
                int baseCol = (ConsoleUtils.getWidth() - player.getSpaceship().getTiles()[0].length * 5 - 22) / 2;
                SpaceshipDrawer spaceshipDrawer = new SpaceshipDrawer(player.getSpaceship());
                spaceshipDrawer.draw(baseRow, baseCol);
                int baseColAfterSpaceship = baseCol + player.getSpaceship().getTiles()[0].length * 5 + 5;
                int resourcesPerRow = 5;
                ConsoleUtils.printToAndRestore("Granted resources:", baseRow, baseColAfterSpaceship);
                baseRow++;
                for (int i = 0; i <= player.getGrantedResources().size() / resourcesPerRow; i++) {
                    for (int j = 0; j < resourcesPerRow; j++) {
                        if (i * resourcesPerRow + j < player.getGrantedResources().size()) {
                            ConsoleUtils.printToAndRestore(String.format("%2d", i * resourcesPerRow + j + 1),
                                    baseRow, baseColAfterSpaceship + j * 3);
                            Resource resource = player.getGrantedResources().get(i * resourcesPerRow + j);
                            ResourceDrawer drawer = ResourceDrawerFactory.factory(resource);
                            if (drawer != null) {
                                drawer.draw(baseRow, baseColAfterSpaceship + j * 3 + 2);
                            }
                        }
                    }
                    baseRow++;
                }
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
                            player.getUser().getUsername(),
                            ConsoleColor.valueOf(player.getColor().name())
                    ),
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
        int baseRow = (ConsoleUtils.getHeight() - 4 - dimensions[0]) / 2;
        int baseCol = (ConsoleUtils.getWidth() - dimensions[1] * 2) / 2;
        drawer.draw(baseRow, baseCol);
    }
}

