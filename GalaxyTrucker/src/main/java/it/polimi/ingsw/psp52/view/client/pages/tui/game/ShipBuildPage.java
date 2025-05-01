package it.polimi.ingsw.psp52.view.client.pages.tui.game;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.cards.Card;
import it.polimi.ingsw.psp52.model.components.Component;
import it.polimi.ingsw.psp52.util.console.ConsoleColor;
import it.polimi.ingsw.psp52.util.console.ConsoleString;
import it.polimi.ingsw.psp52.util.console.ConsoleUtils;
import it.polimi.ingsw.psp52.view.client.drawers.cards.CardDrawer;
import it.polimi.ingsw.psp52.view.client.drawers.cards.CardDrawerFactory;
import it.polimi.ingsw.psp52.view.client.drawers.components.ComponentDrawer;
import it.polimi.ingsw.psp52.view.client.drawers.components.ComponentDrawerFactory;
import it.polimi.ingsw.psp52.view.client.pages.tui.TUIPage;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;

import java.util.*;
import java.util.function.Consumer;

public class ShipBuildPage extends TUIPage {
    private enum PageView {
        SPACESHIP,
        COMPONENTS,
        PLAYERS,
        PILE
    }

    private PageView pageView;

    private final EnumMap<PageView, Consumer<Object>> pageViewRenderersMap = new EnumMap<>(PageView.class);

    private int componentsPage = 1;
    private final int componentsPerPage = (ConsoleUtils.getHeight() / 4 - 1) * (ConsoleUtils.getWidth()) / 9;

    // TODO: we can call a server function that returns the game just when needed so it isn't saved locally
    private Game game;

    private Card[] watchedPile;

    private final Object gameLock = new Object();

    private long currentGameSerial;

    public ShipBuildPage() {
        super();
        commands.put("look", this::look);
        commands.put("take", this::take);
        commands.put("page", this::changeComponentPage);
        commands.put("return", this::exit);
        commands.put("reserve", this::exit);
        commands.put("de-reserve", this::exit);
        commands.put("rotate", this::exit);
        commands.put("place", this::exit);
        commands.put("place-rocket", this::exit);
        commands.put("rotate-hourglass", this::exit);

        pageViewRenderersMap.put(PageView.SPACESHIP, this::renderSpaceship);
        pageViewRenderersMap.put(PageView.COMPONENTS, this::renderComponents);
        pageViewRenderersMap.put(PageView.PLAYERS, this::renderPlayers);
        pageViewRenderersMap.put(PageView.PILE, this::renderPile);
    }

    @Override
    public void renderSpecific(Map<String, Object> params) {

        pageView = PageView.COMPONENTS;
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
    }

    private boolean look(String[] args) {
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



    private boolean take(String[] args) {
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
            changePageView(pageView, null);
        }
        else {
            printCommandResult(response.getDescription());
        }
        return false;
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
        synchronized (gameLock) {
            this.game = game;
            currentGameSerial = game.getSerial();
        }
        Object argument = null;
        if (pageView == PageView.PILE) {
            argument = watchedPile;
        }
        pageViewRenderersMap.get(pageView).accept(argument);
    }

    private void changePageView(PageView pageView, Object argument) {
        ConsoleUtils.saveCursorPosition();
        ConsoleUtils.saveColor();
        ConsoleUtils.moveCursorTo(ConsoleUtils.getHeight() - 2, ConsoleUtils.getWidth());
        ConsoleUtils.clearScreen(1);
        TUIPage.printUser();
        pageViewRenderersMap.get(pageView).accept(argument);
        ConsoleUtils.restoreCursorPosition();
        ConsoleUtils.restoreColor();
    }

    private void renderSpaceship(Object argument) {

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
                        component.discover(); // TODO: remove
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

    }

    private void renderPile(Object argument) {
        Card[] pile = (Card[]) argument;
        int baseRow = 2;
        int baseCol = (ConsoleUtils.getWidth() - pile.length * 23 ) / 2;
        for (Card card : pile) {
            CardDrawer drawer = CardDrawerFactory.factory(card);
            drawer.draw(baseRow, baseCol);
            baseCol += 23;
        }
    }
}
