package it.polimi.ingsw.psp52.view.client.pages.tui.game;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.controller.server.PlayerController;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.resources.Resource;
import it.polimi.ingsw.psp52.util.console.ConsoleUtils;
import it.polimi.ingsw.psp52.view.client.drawers.BoardDrawer;
import it.polimi.ingsw.psp52.view.client.drawers.SpaceshipDrawer;
import it.polimi.ingsw.psp52.view.client.drawers.resources.ResourceDrawer;
import it.polimi.ingsw.psp52.view.client.drawers.resources.ResourceDrawerFactory;
import it.polimi.ingsw.psp52.view.client.pages.tui.TUIPage;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import it.polimi.ingsw.psp52.view.messages.dto.ResourcePlacement;
import it.polimi.ingsw.psp52.view.messages.dto.ResourceTransaction;

import java.util.*;
import java.util.function.Consumer;

public class ShipLoadPage extends TUIPage {
    private enum PageView {
        SPACESHIP,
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

    private final List<ResourceTransaction> transactions = new ArrayList<>();

    public ShipLoadPage() {
        super();
        commands.put("load", this::loadResource);
        commands.put("unload", this::unloadResource);
        commands.put("commit", this::commitTransactions);

        commands.put("switch", this::switchPage);

        pageViewRenderersMap.put(PageView.SPACESHIP, this::renderSpaceship);
        pageViewRenderersMap.put(PageView.BOARD, this::renderBoard);
        pageViewRenderersMap.put(PageView.PLAYER, this::renderPlayers);

        watchedPlayer = null;
    }

    @Override
    public void renderSpecific(Map<String, Object> params) {

        pageView = PageView.SPACESHIP;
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
            printCommandResult("SYNTAX: switch [ spaceship | player <color> | board ]");
            return false;
        }
        String pageString = args[0];
        PageView pageView;
        try {
            pageView = PageView.valueOf(pageString.toUpperCase());
        } catch (IllegalArgumentException e) {
            printCommandResult("Invalid page. Options: spaceship, player, board");
            return false;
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

    private boolean loadResource(String[] args) {
        if (args.length != 6 || !args[2].equals("to")) {
            printCommandResult("SYNTAX: load [ granted | revoked ] <index> to <row> <column> <component_slot>");
            return false;
        }
        String buffer = args[0];
        ResourcePlacement from;
        ResourcePlacement to = ResourcePlacement.COMPONENT;
        switch (buffer) {
            case "granted" -> from = ResourcePlacement.GRANTED_BUFFER;
            case "revoked" -> from = ResourcePlacement.REVOKED_BUFFER;
            default -> {
                printCommandResult("Invalid source target. Valid options: granted, revoked");
                return false;
            }
        }
        String selectedIndex = args[1];
        String selectedRow = args[3];
        String selectedCol = args[4];
        String selectedSlot = args[5];
        ResourceTransaction newTransaction;
        try {
            int index = Integer.parseInt(selectedIndex);
            int row = Integer.parseInt(selectedRow);
            int col = Integer.parseInt(selectedCol);
            int slot = Integer.parseInt(selectedSlot);
            newTransaction = new ResourceTransaction(from, to, index, row, col, slot);
        }
        catch (NumberFormatException e) {
            printCommandResult("Invalid indices");
            return false;
        }
        synchronized (gameLock) {
            if (player.getController().storeResources(List.of(newTransaction))) {
                transactions.add(newTransaction);
            }
            else {
                printCommandResult("Transaction failed");
            }
        }
        return false;
    }

    private boolean unloadResource(String[] args) {
        if (args.length != 5 || !args[3].equals("to")) {
            printCommandResult("SYNTAX: unload <row> <column> <component_slot> to [ granted | revoked ]");
            return false;
        }
        String buffer = args[4];
        ResourcePlacement from;
        ResourcePlacement to = ResourcePlacement.COMPONENT;
        switch (buffer) {
            case "granted" -> from = ResourcePlacement.GRANTED_BUFFER;
            case "revoked" -> from = ResourcePlacement.REVOKED_BUFFER;
            default -> {
                printCommandResult("Invalid source target. Valid options: granted, revoked");
                return false;
            }
        }
        String selectedRow = args[0];
        String selectedCol = args[1];
        String selectedSlot = args[2];
        ResourceTransaction newTransaction;
        try {
            int row = Integer.parseInt(selectedRow);
            int col = Integer.parseInt(selectedCol);
            int slot = Integer.parseInt(selectedSlot);
            newTransaction = new ResourceTransaction(from, to, 0, row, col, slot);
        }
        catch (NumberFormatException e) {
            printCommandResult("Invalid indices");
            return false;
        }
        synchronized (gameLock) {
            if (player.getController().storeResources(List.of(newTransaction))) {
                transactions.add(newTransaction);
            }
            else {
                printCommandResult("Transaction failed");
            }
        }
        return false;
    }

    private boolean commitTransactions(String[] args) {
        ResourceTransaction[] resourceTransactions;
        synchronized (gameLock) {
            resourceTransactions = transactions.toArray(ResourceTransaction[]::new);
        }
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(GamePhase.SHIP_LOAD.name() + "/spaceship/load", resourceTransactions)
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
        if (game.getPhase() != GamePhase.SHIP_LOAD) {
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
            new PlayerController(this.player);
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
                for (int i = 0; i <= player.getGrantedResources().size() / resourcesPerRow; i++) {
                    for (int j = 0; j < resourcesPerRow; j++) {
                        if (i * resourcesPerRow + j < player.getGrantedResources().size()) {
                            ConsoleUtils.printToAndRestore(String.format("%2d", i * resourcesPerRow + j), baseRow + i + 1, j * 3);
                            Resource resource = player.getGrantedResources().get(i * resourcesPerRow + j);
                            ResourceDrawer drawer = ResourceDrawerFactory.factory(resource);
                            if (drawer != null) {
                                drawer.draw(baseRow + i + 1, baseColAfterSpaceship + j * 3 + 2);
                            }
                        }
                    }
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

