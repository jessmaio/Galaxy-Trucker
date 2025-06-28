package it.polimi.ingsw.psp52.view.client.pages.tui.game;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.controller.client.ClientPlayerController;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.CannonVisitor;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.EngineVisitor;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.ShieldVisitor;
import it.polimi.ingsw.psp52.controller.strategies.ResourceTransactionsStrategy;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.components.Cannon;
import it.polimi.ingsw.psp52.model.components.Component;
import it.polimi.ingsw.psp52.model.components.Engine;
import it.polimi.ingsw.psp52.model.components.Shield;
import it.polimi.ingsw.psp52.model.resources.Crew;
import it.polimi.ingsw.psp52.model.resources.CrewType;
import it.polimi.ingsw.psp52.model.resources.Resource;
import it.polimi.ingsw.psp52.util.console.ConsoleColor;
import it.polimi.ingsw.psp52.util.console.ConsoleString;
import it.polimi.ingsw.psp52.util.console.ConsoleUtils;
import it.polimi.ingsw.psp52.view.client.tui.commands.Command;
import it.polimi.ingsw.psp52.view.client.tui.drawers.BoardDrawer;
import it.polimi.ingsw.psp52.view.client.tui.drawers.SpaceshipDrawer;
import it.polimi.ingsw.psp52.view.client.tui.drawers.cards.CardDrawer;
import it.polimi.ingsw.psp52.view.client.tui.drawers.cards.CardDrawerFactory;
import it.polimi.ingsw.psp52.view.client.tui.drawers.resources.ResourceDrawer;
import it.polimi.ingsw.psp52.view.client.tui.drawers.resources.ResourceDrawerFactory;
import it.polimi.ingsw.psp52.view.client.pages.tui.TUIPage;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import it.polimi.ingsw.psp52.view.messages.dto.ComponentChoice;
import it.polimi.ingsw.psp52.view.messages.dto.GameResults;
import it.polimi.ingsw.psp52.view.messages.dto.ResourcePlacement;
import it.polimi.ingsw.psp52.view.messages.dto.ResourceTransaction;

import java.util.*;
import java.util.function.Consumer;

public class CardDiscoveredPage extends TUIPage {
    private static final GamePhase gamePhase = GamePhase.CARD_DISCOVERED;

    private String cardActionBaseName;

    private enum PageView {
        COMMANDS,
        MAIN,
        LOADING,
        CHOOSE,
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

    private final EnumMap<PlayerPhase, List<Command>> commandsPerPhase = new EnumMap<>(PlayerPhase.class);

    private final Set<ComponentChoice> componentChoices = new HashSet<>();

    private final List<ResourceTransaction> transactions = new ArrayList<>();

    private int spaceshipPieceIndex = 0;

    public CardDiscoveredPage() {
        super();

        commandsPerPhase.put(PlayerPhase.IDLE, new ArrayList<>());
        commandsPerPhase.get(PlayerPhase.IDLE)
                .add(new Command("continue", "Goes to next turn after a card has resolved its effect", this::continueGame));

        commandsPerPhase.put(PlayerPhase.SPACESHIP, new ArrayList<>());
        commandsPerPhase.get(PlayerPhase.SPACESHIP)
                .add(new Command("choose", "Chooses the current spaceship", this::chooseSpaceship));
        commandsPerPhase.get(PlayerPhase.SPACESHIP)
                .add(new Command("spaceship", "Displays the spaceship at the specified index", this::changeSpaceshipPage));

        commandsPerPhase.put(PlayerPhase.CHOOSING, new ArrayList<>());
        commandsPerPhase.get(PlayerPhase.CHOOSING)
                .add(new Command("take", "Chooses to take the opportunity", this::takeCard));
        commandsPerPhase.get(PlayerPhase.CHOOSING)
                .add(new Command("pass", "Chooses to pass on the opportunity", this::passCard));

        commandsPerPhase.put(PlayerPhase.LANDING, new ArrayList<>());
        commandsPerPhase.get(PlayerPhase.LANDING)
                .add(new Command("land", "Chooses to land on the specified planet", this::land));
        commandsPerPhase.get(PlayerPhase.LANDING)
                .add(new Command("pass", "Chooses to pass the opportunity", this::passPlanet));

        commandsPerPhase.put(PlayerPhase.THROWING, new ArrayList<>());
        commandsPerPhase.get(PlayerPhase.THROWING)
                .add(new Command("throw-dice", "Throws two dice", this::throwDice));

        commandsPerPhase.put(PlayerPhase.ACTIVATING, new ArrayList<>());
        commandsPerPhase.get(PlayerPhase.ACTIVATING)
                .add(new Command("activate", "Activates the specified component", this::activateComponent));
        commandsPerPhase.get(PlayerPhase.ACTIVATING)
                .add(new Command("deactivate", "Deactivates the specified component", this::deactivateComponent));
        commandsPerPhase.get(PlayerPhase.ACTIVATING)
                .add(new Command("confirm", "Confirms component activations", this::confirmActivation));

        commandsPerPhase.put(PlayerPhase.LOADING, new ArrayList<>());
        commandsPerPhase.get(PlayerPhase.LOADING)
                .add(new Command("load", "Loads the resource to the component", this::loadResource));
        commandsPerPhase.get(PlayerPhase.LOADING)
                .add(new Command("unload", "Unloads the resource from the component", this::unloadResource));
        commandsPerPhase.get(PlayerPhase.LOADING)
                .add(new Command("move", "Moves the resource from one component to another", this::moveResource));
        commandsPerPhase.get(PlayerPhase.LOADING)
                .add(new Command("autoload", "Loads and unloads the resources automatically", this::autoloadResources));
        commandsPerPhase.get(PlayerPhase.LOADING)
                .add(new Command("commit", "Commits all the resource transactions", this::commitTransactions));

        commands.add(new Command("switch", "Switches to the specified page", this::switchPage));

        pageViewRenderersMap.put(PageView.COMMANDS, this::renderHelp);
        pageViewRenderersMap.put(PageView.MAIN, this::renderMain);
        pageViewRenderersMap.put(PageView.LOADING, this::renderLoading);
        pageViewRenderersMap.put(PageView.CHOOSE, this::renderSpaceshipChoices);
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
            printCommandResult("SYNTAX: switch [ main | loading | choose | player <color> ]");
            return;
        }
        String pageString = args[0];
        PageView pageView;
        try {
            pageView = PageView.valueOf(pageString.toUpperCase());
        }
        catch (IllegalArgumentException e) {
            printCommandResult("Invalid page. Options: main, loading, player");
            return;
        }
        synchronized (gameLock) {
            if (pageView != PageView.CHOOSE && this.player.getSpaceshipPieces().size() > 1) {
                printCommandResult("Choose a spaceship first");
                return;
            }
            if (pageView != PageView.LOADING &&
                    !(this.player.getGrantedResources().isEmpty() && this.player.getRevokedResources().isEmpty())) {
                printCommandResult("Finish loading the resources");
                return;
            }
            else if (pageView == PageView.LOADING &&
                    this.player.getGrantedResources().isEmpty() && this.player.getRevokedResources().isEmpty()) {
                printCommandResult("You don't have resources to load");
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

    private void continueGame(String[] args) {
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(cardActionBaseName + "continue", null)
        );
        if (!response.getType().equals(ServerMessageType.ACK.name())) {
            printCommandResult(response.getDescription());
        }
    }

    private void takeCard(String[] args) {
        chooseCard(true);
    }

    private void passCard(String[] args) {
        chooseCard(false);
    }

    private void chooseCard(boolean accepted) {
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(cardActionBaseName + "take", accepted)
        );
        if (!response.getType().equals(ServerMessageType.ACK.name())) {
            printCommandResult(response.getDescription());
        }
    }

    private void land(String[] args) {
        if (args.length != 1) {
            printCommandResult("SYNTAX: land <index>");
            return;
        }

        String selectedIndex = args[0];
        int index;
        try {
            index = Integer.parseInt(selectedIndex) - 1;
        }
        catch (NumberFormatException e) {
            printCommandResult("Index must be a valid number");
            return;
        }
        landAction(index);
    }

    private void passPlanet(String[] args) {
        landAction(-1);
    }

    private void landAction(int index) {
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(cardActionBaseName + "land", index)
        );
        if (!response.getType().equals(ServerMessageType.ACK.name())) {
            printCommandResult(response.getDescription());
        }
    }

    private void throwDice(String[] args) {
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(cardActionBaseName + "throw-dice", null)
        );
        if (!response.getType().equals(ServerMessageType.ACK.name())) {
            printCommandResult(response.getDescription());
        }
    }

    private void activateComponent(String[] args) {
        if (args.length < 1 || args.length > 2) {
            printCommandResult("SYNTAX: activate <row> <column>");
            return;
        }

        String selectedRow = args[0];
        String selectedCol = args[1];
        ComponentChoice choice;
        try {
            synchronized (gameLock) {
                int row = Integer.parseInt(selectedRow) - player.getSpaceship().getStartingRow();
                int col = Integer.parseInt(selectedCol) - player.getSpaceship().getStartingCol();
                choice = new ComponentChoice(row, col);
            }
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
            return;
        }
        if (validateChoice(choice, true)) {
            componentChoices.add(choice);
            updateGameStatus(game, true);
        }
        else {
            printCommandResult("Invalid choice. The component is not present or cannot be activated.");
        }
    }

    private void deactivateComponent(String[] args) {
        if (args.length < 1 || args.length > 2) {
            printCommandResult("SYNTAX: deactivate <row> <column>");
            return;
        }

        String selectedRow = args[0];
        String selectedCol = args[1];
        ComponentChoice choice;
        try {
            synchronized (gameLock) {
                int row = Integer.parseInt(selectedRow) - player.getSpaceship().getStartingRow();
                int col = Integer.parseInt(selectedCol) - player.getSpaceship().getStartingCol();
                choice = new ComponentChoice(row, col);
            }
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
            return;
        }
        if (validateChoice(choice, false)) {
            componentChoices.remove(choice);
            updateGameStatus(game, true);
        }
        else {
            printCommandResult("Invalid choice. The component is not present or cannot be deactivated.");
        }
    }

    private boolean validateChoice(ComponentChoice choice, boolean activate) {
        Component component;
        synchronized (gameLock) {
            component = player.getSpaceship()
                    .getTiles()[choice.row()][choice.col()].getComponent();
        }
        if (component == null) {
            return false;
        }
        if (new CannonVisitor().visit(component)) {
            ((Cannon) component).setActive(activate);
        }
        else if (new EngineVisitor().visit(component)) {
            ((Engine) component).setActive(activate);
        }
        else if (new ShieldVisitor().visit(component)) {
            ((Shield) component).setActive(activate);
        }
        else {
            return false;
        }
        return true;
    }

    private void confirmActivation(String[] args) {
        ComponentChoice[] componentChoices;
        synchronized (gameLock) {
            componentChoices = this.componentChoices.toArray(ComponentChoice[]::new);
            this.componentChoices.clear();
        }
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(cardActionBaseName + "activate-components", componentChoices)
        );
        if (!response.getType().equals(ServerMessageType.ACK.name())) {
            printCommandResult(response.getDescription());
        }
    }

    public void loadResource(String[] args) {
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

    public void unloadResource(String[] args) {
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

    public void moveResource(String[] args) {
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

    public void commitTransactions(String[] args) {
        ResourceTransaction[] resourceTransactions;
        synchronized (gameLock) {
            resourceTransactions = transactions.toArray(ResourceTransaction[]::new);
        }
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(cardActionBaseName + "resources-transaction", resourceTransactions)
        );
        if (!response.getType().equals(ServerMessageType.ACK.name())) {
            printCommandResult(response.getDescription());
        }
        synchronized (gameLock) {
            transactions.clear();
        }
    }

    private void chooseSpaceship(String[] args) {
        synchronized (gameLock) {
            if (player == null || player.getSpaceshipPieces().size() == 1) {
                printCommandResult("Can't choose another spaceship");
                return;
            }
        }
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(cardActionBaseName + "spaceship/choose", spaceshipPieceIndex)
        );
        if (!response.getType().equals(ServerMessageType.ACK.name())) {
            printCommandResult(response.getDescription());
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
        Player player;
        synchronized (gameLock) {
            if (this.player != null && commandsPerPhase.containsKey(this.player.getPlayerPhase())) {
                commandsPerPhase.get(this.player.getPlayerPhase()).forEach(commands::remove);
            }
            this.game = game;
            game.getPlayers().stream()
                    .filter((p) -> p.getUser().equals(ClientController.getInstance().getUser()))
                    .findFirst().ifPresent((p) -> this.player = p);
            new ClientPlayerController(this.player);
            if (!forced) {
                this.componentChoices.forEach((c) -> validateChoice(c, true));
                this.player.getController().storeResources(transactions);
            }
            player = this.player;
            this.cardActionBaseName = game.getDiscoveredCard().getCardActionBaseName();
            currentGameSerial = game.getSerial();
        }
        Object argument = null;
        synchronized (changingPageLock) {
            if (player.getPlayerPhase() != null) {
                // case CHOOSING, LANDING, ACTIVATING -> pageView = PageView.MAIN;
                if (player.getPlayerPhase() == PlayerPhase.LOADING) {
                    pageView = PageView.LOADING;
                }
                else {
                    pageView = PageView.MAIN;
                }
            }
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
            updatePlayerPhase();
            this.pageView = pageView;
            pageViewRenderersMap.get(pageView).accept(argument);
        }
    }

    private void updatePlayerPhase() {
        PlayerPhase playerPhase;
        boolean hasAbandoned;
        synchronized (gameLock) {
            playerPhase = player.getPlayerPhase();
            hasAbandoned = player.hasAbandoned();
        }
        if (hasAbandoned) {
            ConsoleUtils.printToAndRestore("You abandoned the flight: wait until it's finished", 1, 1);
            return;
        }
        if (playerPhase == null) {
            return;
        }
        if (commandsPerPhase.containsKey(playerPhase)) {
            commands.addAll(commandsPerPhase.get(playerPhase));
        }
        switch (playerPhase) {
            case IDLE -> ConsoleUtils.printToAndRestore("Type 'continue' to proceed", 1, 1);
            case SPACESHIP -> ConsoleUtils.printToAndRestore("Choose your spaceship to continue", 1, 1);
            case CHOOSING -> ConsoleUtils.printToAndRestore("Do you want to take this opportunity?", 1, 1);
            case LANDING -> ConsoleUtils.printToAndRestore("Choose where to land", 1, 1);
            case THROWING -> ConsoleUtils.printToAndRestore("Throw the dice!", 1, 1);
            case ACTIVATING -> ConsoleUtils.printToAndRestore("Choose which components to activate", 1, 1);
            case LOADING -> ConsoleUtils.printToAndRestore("Transfer the resources", 1, 1);
            case WAITING -> ConsoleUtils.printToAndRestore("Wait for your turn", 1, 1);
            default -> {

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
                CardDrawer cardDrawer = CardDrawerFactory.factory(game.getDiscoveredCard());
                cardDrawer.draw(baseRow, baseCol);
                baseRow = 3;
                baseCol += 21 + colsGap;
                BoardDrawer boardDrawer = new BoardDrawer(game.getBoard(), game.getPlayers());
                boardDrawer.draw(baseRow, baseCol);
                baseRow += (dimensions[0] + 3);
                ConsoleUtils.printToAndRestore(String.format("Credits: %d ¢", player.getCredits()), baseRow, baseCol);
                baseRow += 3;
                renderSpaceshipsStats(baseRow, baseCol);
                baseRow += 5 + game.getActivePlayers().size();
                if (game.getDiceValues() != null &&
                        game.getDiceValues().length > 0 &&
                        !Arrays.stream(game.getDiceValues()).allMatch(Objects::isNull)) {
                    String dicePrint = "Dice: " + String.join(" + ",
                            Arrays.stream(game.getDiceValues()).map(String::valueOf).toList()) + " = " +
                            Arrays.stream(game.getDiceValues()).mapToInt((d) -> d).sum();
                    ConsoleUtils.printToAndRestore(dicePrint, baseRow, baseCol);
                }
            }
        }
    }

    private void renderLoading(Object argument) {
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
                baseRow++;
                ConsoleUtils.printToAndRestore("Resources to revoke:", baseRow, baseColAfterSpaceship);
                baseRow++;
                for (int i = 0; i <= player.getRevokedResources().size() / resourcesPerRow; i++) {
                    for (int j = 0; j < resourcesPerRow; j++) {
                        if (i * resourcesPerRow + j < player.getRevokedResources().size()) {
                            ConsoleUtils.printToAndRestore(String.format("%2d", i * resourcesPerRow + j + 1),
                                    baseRow, baseColAfterSpaceship + j * 3);
                            Resource resource = player.getRevokedResources().get(i * resourcesPerRow + j);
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

    private void renderSpaceshipChoices(Object argument) {
        synchronized (gameLock) {
            Spaceship spaceship = null;
            Player player = this.player;
            if (player != null && player.getSpaceship() != null) {
                spaceship = player.getSpaceshipPieces().get(spaceshipPieceIndex);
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
    }

    private void renderPlayers(Object argument) {
        synchronized (gameLock) {
            PlayerColor playerColor = (PlayerColor) argument;
            Player player = game.getPlayers().stream()
                    .filter((p) -> !p.getUser().equals(ClientController.getInstance().getUser()) && p.getColor() == playerColor)
                    .findFirst()
                    .orElse(null);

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

