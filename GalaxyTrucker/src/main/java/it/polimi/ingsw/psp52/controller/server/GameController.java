package it.polimi.ingsw.psp52.controller.server;

import it.polimi.ingsw.psp52.Server;
import it.polimi.ingsw.psp52.controller.strategies.*;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.cards.Card;
import it.polimi.ingsw.psp52.model.components.*;
import it.polimi.ingsw.psp52.view.messages.MessageMode;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import it.polimi.ingsw.psp52.view.messages.dto.ComponentChoice;
import it.polimi.ingsw.psp52.view.messages.dto.GameResults;
import it.polimi.ingsw.psp52.view.messages.dto.ResourceTransaction;
import it.polimi.ingsw.psp52.view.server.VirtualView;
import it.polimi.ingsw.psp52.view.messages.Message;

import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class GameController {
    private final Random rand = new Random();

    // General handlers valid for all players
    private final MessageDispatcher beforeStartDispatcher = new MessageDispatcher();

    private final Game game;

    private boolean hourglassActive;

    private final int syncTime = 10;

    private final Map<String, AutoplayStrategy<?>> defaultStrategies = new HashMap<>();

    public GameController(String gameName, GameLevel level) {
        this(new Game(gameName, level));
    }

    public GameController(Game game) {
        this.game = game;
        this.hourglassActive = false;
        game.bindController(this);

        beforeStartDispatcher.registerHandler(GamePhase.BEFORE_START.name() + "/start", this::startGame, Void.class, Game.class);
        beforeStartDispatcher.registerHandler(GamePhase.BEFORE_START.name() + "/exit", this::exitGame, Void.class, Void.class);

        defaultStrategies.put("take", new TakeStrategy());
        defaultStrategies.put("land", new LandingStrategy());
        defaultStrategies.put("throw-dice", new DiceStrategy());
        defaultStrategies.put("activate-components", new ActivationStrategy());
        defaultStrategies.put("resources-transaction", new ResourceTransactionsStrategy());
        defaultStrategies.put("spaceship/choose", new SpaceshipChoiceStrategy());

        // Checks for disconnects
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(this::checkDisconnects, 0, syncTime, TimeUnit.SECONDS);
    }

    public MessageDispatcher getDispatcher() {
        return beforeStartDispatcher;
    }

    public Game getGame() {
        return game;
    }

    /**
     * Gets the default {@link AutoplayStrategy} for the {@code operationName}.
     * @param operationName             the name of the operation fo get the strategy for
     * @param param                     the optional parameter useful for some strategies
     * @return                          the object representing the strategy's auto actions
     * @param <Req>                     the return type of the strategy
     */
    @SuppressWarnings("unchecked")
    public <Req> Req getDefaultForOperation(String operationName, Object param) {
        AutoplayStrategy<?> strategy = defaultStrategies.get(operationName);
        if (strategy == null) {
            return null;
        }
        return ((AutoplayStrategy<Req>) strategy).getDefault(param);
    }

    /**
     * Checks for players disconnections and handles them accordingly to the current game phase.
     */
    public synchronized void checkDisconnects() {
        for (int i = 0; i < game.getPlayers().size(); i++) {
            Player player = game.getPlayers().get(i);
            VirtualView v = player.getUser().getVirtualView();
            if (player.isConnected() && System.currentTimeMillis() - v.getLastPingTime() > Server.getTimeout()) {
                // Disconnected
                System.out.printf("User %s is disconnected\n", player.getUser().getUsername());
                v.handleDisconnect();
                switch (game.getPhase()) {
                    case BEFORE_START -> {
                        // If leader exits, lobby control passes to next player
                        boolean wasFirst = game.getActivePlayers().getFirst().equals(player);
                        game.removePlayer(player);
                        if (!game.getActivePlayers().isEmpty() && wasFirst) {
                            game.getActivePlayers().getFirst().getUser().getVirtualView()
                                    .getDispatcher()
                                    .registerHandler(GamePhase.BEFORE_START.name() + "/start", this::startGame, Void.class, Game.class);
                        }
                        else if (game.getActivePlayers().isEmpty()){
                            game.setPhase(GamePhase.END_OF_GAME);
                        }
                        game.updateSerial();
                        LobbiesController.getInstance().updateSerial();
                    }
                    case SHIP_BUILD -> {
                        if (game.getActivePlayers().stream().filter(Player::isConnected).allMatch(Player::hasFinishedBuilding)) {
                            nextGamePhase();
                        }
                    }
                    case SHIP_FIX -> {
                        if (game.getActivePlayers().stream().filter(Player::isConnected).allMatch(Player::hasFinishedBuilding)) {
                            // Don't wait for player
                            if (!player.hasFinishedBuilding()) {
                                game.removePlayer(player);
                                i--;
                            }
                            nextGamePhase();
                        }
                    }
                    case SHIP_LOAD -> {
                        Object defaultRequestMessage = getDefaultForOperation("resources-transaction", player);
                        player.getUser().getVirtualView().handleMessage(
                                new Message<>(game.getPhase().name() + "/spaceship/load", defaultRequestMessage)
                        );
                    }
                    case ADVENTURE_IDLE -> {
                        // Do nothing
                    }
                    case CARD_DISCOVERED -> {
                        game.getDiscoveredCard().playerDisconnected(player);
                    }
                    case END_OF_GAME -> {
                        // Do nothing
                    }
                }
            }
        }
    }

    public void notifyUpdate() {
        game.getPlayers().parallelStream().forEach((p) -> {
            p.getUser().getVirtualView().reset();
            p.getUser().getVirtualView().sendMessage(new Message<>(MessageMode.ASYNCHRONOUS, ServerMessageType.GAME_MODEL, "", game));
        });
    }

    /**
     * If the caller is the game leader and there are enough players, starts the game.
     * @param virtualView               the caller's virtual view
     * @param body                      must be null
     * @return                          a message with type {@link ServerMessageType#GAME_MODEL} if the player has started the game,
     *                                  otherwise a message with type {@link ServerMessageType#ERROR} and description of the issue
     */
    private synchronized Message<Game> startGame(VirtualView virtualView, Void body) {
        if (game.getPhase() == GamePhase.BEFORE_START &&
                game.getPlayers().size() > 1 &&
                game.getActivePlayers().getFirst().getUser().equals(virtualView.getUser())) {
            nextGamePhase();
            LobbiesController.getInstance().updateSerial();
            return new Message<>(ServerMessageType.GAME_MODEL, game);
        }
        return new Message<>(ServerMessageType.ERROR, "You can't start the game", null);
    }

    /**
     * Exits the game and returns to the start menu.
     * If the player was the game leader, passes the possibility to call the start command to the next player.
     * @param virtualView               the caller's virtual view
     * @param body                      must be null
     * @return                          a message with type {@link ServerMessageType#EXIT_GAME} if the player did exit the game,
     *                                  otherwise a message with type {@link ServerMessageType#ERROR} and description of the issue
     */
    private synchronized Message<Void> exitGame(VirtualView virtualView, Void body) {
        if (game.getPhase() == GamePhase.BEFORE_START && game.getActivePlayers().stream()
                .anyMatch(p -> p.getUser().equals(virtualView.getUser()))) {
            Player player = game.getActivePlayers().stream().filter((p) -> p.getUser().equals(virtualView.getUser())).findFirst().orElse(null);
            if (player != null) {
                game.removePlayer(player);
                virtualView.getUser().setPlayer(null);
                virtualView.getDispatcher().clearAll();
                virtualView.getDispatcher().registerAllHandlers(HomeController.getInstance().getDispatcher());

                // If leader exits, lobby control passes to next player
                if (!game.getActivePlayers().isEmpty()) {
                    game.getActivePlayers().getFirst()
                            .getUser().getVirtualView()
                            .getDispatcher().registerHandler(GamePhase.BEFORE_START.name() + "/start", this::startGame, Void.class, Game.class);
                }
                game.updateSerial();
                LobbiesController.getInstance().updateSerial();
                return new Message<>(ServerMessageType.EXIT_GAME, "Out of game", null);
            }
        }
        return new Message<>(ServerMessageType.ERROR, "Can't exit from game", null);
    }



    // TODO: remove in final version
    private synchronized Message<String> fastship(VirtualView virtualView, Void body) {
        Player p = virtualView.getUser().getPlayer();
        Spaceship spaceship = p.getSpaceship();
        Tile[][] tiles = spaceship.getTiles();

        EnumMap<Direction, Connector> universalConnectors = new EnumMap<>(Direction.class);
        for (Direction dir : Direction.values()) {
            universalConnectors.put(dir, new Connector(ConnectorType.UNIVERSAL));
        }

        // Componenti fittizi con connettori universali
        Engine engine1 = new Engine("tiles/GT-new_tiles_16_for web83.jpg", new EnumMap<>(universalConnectors), 1, 0);
        Engine engine2 = new Engine("tiles/GT-new_tiles_16_for web83.jpg", new EnumMap<>(universalConnectors), 1, 0);
        Engine engine3 = new Engine("tiles/GT-new_tiles_16_for web97.jpg", new EnumMap<>(universalConnectors), 2, 1);
        CargoHold cargo1 = new CargoHold("tiles/GT-new_tiles_16_for web69.jpg", new EnumMap<>(universalConnectors), "Special", 2);
        CargoHold cargo2 = new CargoHold("tiles/GT-new_tiles_16_for web32.jpg", new EnumMap<>(universalConnectors), "Standard", 3);
        BatteryUnit battery = new BatteryUnit("tiles/GT-new_tiles_16_for web7.jpg", new EnumMap<>(universalConnectors), 2);
        BatteryUnit battery1 = new BatteryUnit("tiles/GT-new_tiles_16_for web7.jpg", new EnumMap<>(universalConnectors), 2);
        BatteryUnit battery2 = new BatteryUnit("tiles/GT-new_tiles_16_for web7.jpg", new EnumMap<>(universalConnectors), 2);
        Cannon cannon1 = new Cannon("tiles/GT-new_tiles_16_for web116.jpg", new EnumMap<>(universalConnectors), 1f, 0);
        Cannon cannon2 = new Cannon("tiles/GT-new_tiles_16_for web116.jpg", new EnumMap<>(universalConnectors), 1f, 0);
        Cannon cannon3 = new Cannon("tiles/GT-new_tiles_16_for web130.jpg", new EnumMap<>(universalConnectors), 2f, 1);
        Cannon cannon4 = new Cannon("tiles/GT-new_tiles_16_for web130.jpg", new EnumMap<>(universalConnectors), 2f, 1);
        Cabin cabin1 = new Cabin( "tiles/GT-new_tiles_16_for web43.jpg", new EnumMap<>(universalConnectors), 2);
        Cabin cabin2 = new Cabin( "tiles/GT-new_tiles_16_for web43.jpg", new EnumMap<>(universalConnectors), 2);
        Shield shield = new Shield("tiles/GT-new_tiles_16_for web153.jpg", new EnumMap<>(universalConnectors), new HashSet<>(Set.of(Direction.UP, Direction.RIGHT)), 1);
        Shield shield1 = new Shield("tiles/GT-new_tiles_16_for web153.jpg", new EnumMap<>(universalConnectors), new HashSet<>(Set.of(Direction.UP, Direction.RIGHT)), 1);

        // Discover per visualizzarli
        engine1.discover();
        engine2.discover();
        engine3.discover();
        cargo1.discover();
        cargo2.discover();
        battery.discover();
        battery1.discover();
        battery2.discover();
        cannon1.discover();
        cannon2.discover();
        cannon3.discover();
        cannon4.discover();
        cabin1.discover();
        cabin2.discover();
        shield.discover();
        shield1.discover();

        // Rotazione
        shield1.rotate(Direction.RIGHT);
        shield1.rotate(Direction.RIGHT);

        // Posizionamento
        tiles[3][3].addComponent(tiles, engine1, true);
        tiles[4][2].addComponent(tiles, engine2, true);
        tiles[4][5].addComponent(tiles, engine3, true);
        tiles[2][2].addComponent(tiles, battery, true);
        tiles[2][4].addComponent(tiles, cargo1, true);
        tiles[3][4].addComponent(tiles, cargo2, true);
        tiles[1][3].addComponent(tiles, cannon1, true);
        tiles[1][2].addComponent(tiles, cannon2, true);
        tiles[2][1].addComponent(tiles, cannon3, true);
        tiles[2][5].addComponent(tiles, cannon4, true);
        tiles[1][4].addComponent(tiles, shield, true);
        tiles[3][1].addComponent(tiles, cabin1, true);
        tiles[3][5].addComponent(tiles, cabin2, true);
        tiles[4][1].addComponent(tiles, battery1, true);
        tiles[4][4].addComponent(tiles, battery2, true);
        tiles[3][2].addComponent(tiles, shield1, true);

        game.updateSerial();
        return new Message<>(ServerMessageType.ACK, null);
    }



    /**
     * Places the player's rocket on the first available starting position of the board.
     * If all the active players have placed their rocket, progresses to the next game phase.
     * @param virtualView               the caller's virtual view
     * @param body                      must be null
     * @return                          a message with type {@link ServerMessageType#ACK} if the player's rocket has been placed,
     *                                  otherwise a message with type {@link ServerMessageType#ERROR} and description of the issue
     */
    private synchronized Message<String> placeRocket(VirtualView virtualView, Void body) {
        Player p = virtualView.getUser().getPlayer();
        if (p.getPosition() == -1 && game.placeRocket(p)) {
            virtualView.getUser().getPlayer().setFinishedBuilding(true);
            virtualView.getDispatcher().clear(game.getPhase().name() + "/components");
            virtualView.getDispatcher().clear(game.getPhase().name() + "/board");
            if (game.getActivePlayers().stream().allMatch(Player::hasFinishedBuilding)) {
                nextGamePhase();
            }
            else {
                p.setPlayerPhase(PlayerPhase.WAITING);
                game.updateSerial();
            }
            return new Message<>(ServerMessageType.ACK, null);
        }
        return new Message<>(ServerMessageType.ERROR, "Can't place rocket", null);
    }

    /**
     * Handles the client's hourglass rotation.
     * @param virtualView               the caller's virtual view
     * @param body                      must be null
     * @return                          a message with type {@link ServerMessageType#ACK} if the hourglass has been rotated,
     *                                  otherwise a message with type {@link ServerMessageType#ERROR} and description of the issue
     */
    private synchronized Message<String> rotateHourglass(VirtualView virtualView, Object body) {
        if (hourglassActive) {
            return new Message<>(ServerMessageType.ERROR, "You can't rotate the hourglass now", null);
        }
        if (game.getBoard().getHourglassPosition() >= game.getBoard().getHourglassSlots().length) {
            return new Message<>(ServerMessageType.ERROR, "You can't rotate the hourglass now", null);
        }
        if (game.getBoard().getHourglassPosition() == game.getBoard().getHourglassSlots().length - 1 &&
                !virtualView.getUser().getPlayer().hasFinishedBuilding()) {
            return new Message<>(ServerMessageType.ERROR, "You need to place your rocket to turn the hourglass", null);
        }
        hourglassActive = true;
        int duration = 60;
        Timer timer = new Timer();
        timer.schedule(new TimerTask() {
            public void run() {
                hourglassActive = false;
                game.getBoard().nextHourglassPosition();
                if (game.getBoard().getHourglassPosition() >= game.getBoard().getHourglassSlots().length) {
                    for (Player p : game.getPlayers()) {
                        p.getUser().getVirtualView().getDispatcher().clear(game.getPhase().name() + "/components");
                        p.getUser().getVirtualView().getDispatcher().clear(game.getPhase().name() + "/piles");
                        p.getUser().getVirtualView().getDispatcher().clear(game.getPhase().name() + "/hourglass");
                    }
                }
            }
        }, duration * 1000);
        game.getPlayers().parallelStream().forEach((p) -> {
            p.getUser().getVirtualView().reset();
            p.getUser().getVirtualView().sendMessage(new Message<>(MessageMode.ASYNCHRONOUS, ServerMessageType.HOURGLASS, "", duration));
        });
        return new Message<>(ServerMessageType.ACK, null);
    }

    /**
     * Handles the client's spaceship's piece choice, then performs integrity checks and registers the correct handlers.
     * @param virtualView               the caller's virtual view
     * @param index                     the client's chosen spaceship's index
     * @return                          a message with type {@link ServerMessageType#ACK} if the choice was valid,
     *                                  otherwise a message with type {@link ServerMessageType#ERROR} and description of the issue
     */
    private synchronized Message<String> chooseSpaceship(VirtualView virtualView, Integer index) {
        Player player = virtualView.getUser().getPlayer();
        List<Spaceship> spaceshipPieces = player.getSpaceshipPieces();
        if (index == null || index < 0 || index >= spaceshipPieces.size()) {
            return new Message<>(ServerMessageType.ERROR, "Invalid index", null);
        }
        player.setSpaceship(spaceshipPieces.get(index));
        if (game.getPhase() == GamePhase.SHIP_FIX) {
            player.setPlayerPhase(PlayerPhase.IDLE);
            if (player.getSpaceship().checkIntegrity()) {
                virtualView.getDispatcher().registerHandler(game.getPhase().name() + "/board/place-rocket",
                        this::placeRocket, Void.class, String.class);
            }
            virtualView.getDispatcher().registerHandler(game.getPhase().name() + "/components/discard",
                    this::discardComponent, ComponentChoice.class, String.class);
        }
        game.updateSerial();
        return new Message<>(ServerMessageType.ACK, null);
    }

    /**
     * Discards the component at the specified position,
     * then performs spaceship integrity checks and registers the correct handler based on the results.
     * @param virtualView               the caller's virtual view
     * @param position                  the position of the component to discard
     * @return                          a message with type {@link ServerMessageType#ACK} if the position of the component is valid,
     *                                  otherwise a message with type {@link ServerMessageType#ERROR} and description of the issue
     */
    private synchronized Message<String> discardComponent(VirtualView virtualView, ComponentChoice position) {
        Player p = virtualView.getUser().getPlayer();
        if (position == null) {
            return new Message<>(ServerMessageType.ERROR, "Null position", null);
        }
        if (p.discardComponent(position.row(), position.col())) {
            Player player = virtualView.getUser().getPlayer();
            List<Spaceship> spaceshipPieces = player.getSpaceship().getSpaceshipPieces(player, game.getPhase() != GamePhase.SHIP_FIX);
            player.setSpaceshipPieces(spaceshipPieces);
            if (spaceshipPieces.size() == 1) {
                player.setPlayerPhase(PlayerPhase.IDLE);
                if (player.getSpaceship().checkIntegrity()) {
                    virtualView.getDispatcher().registerHandler(game.getPhase().name() + "/board/place-rocket",
                            this::placeRocket, Void.class, String.class);
                }
            }
            else {
                player.setPlayerPhase(PlayerPhase.SPACESHIP);
                player.getSpaceshipPieces().forEach(Spaceship::checkIntegrity);
                virtualView.getDispatcher().registerHandler(game.getPhase().name() + "/spaceship/choose",
                        this::chooseSpaceship, Integer.class, String.class);
            }
            game.updateSerial();
            return new Message<>(ServerMessageType.ACK, null);
        }
        return new Message<>(ServerMessageType.ERROR, "Error while discarding component", null);
    }

    /**
     * Handles the loading transactions before the start of the adventure.
     * @param virtualView               the caller's virtual view
     * @param resourceTransactions      the transactions to perform
     * @return                          a message with type {@link ServerMessageType#ACK} if the transactions have been validated,
     *                                  otherwise a message with type {@link ServerMessageType#ERROR} and description of the issue
     */
    private synchronized Message<String> resourcesTransaction(VirtualView virtualView, ResourceTransaction[] resourceTransactions) {
        Player player = virtualView.getUser().getPlayer();
        if (resourceTransactions == null) {
            resourceTransactions = new ResourceTransaction[0];
        }
        if (!player.getController().storeResources(Arrays.stream(resourceTransactions).toList())) {
            return new Message<>(ServerMessageType.ERROR, "Storing resources failed", null);
        }
        virtualView.getDispatcher().clearAll();
        if (game.getPlayers().stream().allMatch((p) -> p.getGrantedResources().isEmpty())) {
            nextGamePhase();
        }
        else {
            game.updateSerial();
        }
        return new Message<>(ServerMessageType.ACK, null);
    }

    /**
     * Draws a card from the deck.
     * @param virtualView               the caller's virtual view
     * @param body                      must be null
     * @return                          a message with type {@link ServerMessageType#ACK}
     *                                  and with body true if the drawn card is not equal to null, false otherwise
     */
    private synchronized Message<Boolean> drawCard(VirtualView virtualView, Void body) {
        Card card = game.getPiles().getFirst().draw();
        if (card != null) {
            game.setDiscoveredCard(card);
        }
        nextGamePhase();
        return new Message<>(ServerMessageType.ACK, card != null);
    }

    /**
     * Simulates the throwing of two dices.
     */
    public synchronized void throwDice() {
        for (int i = 0; i < game.getDiceValues().length; i++) {
            game.getDiceValues()[i] = rand.nextInt(6) + 1;
        }
    }

    /**
     * Progresses the game to the next phase, setting up the game model and registering the appropriate handlers to the players.
     */
    public void nextGamePhase() {
        game.getPlayers().forEach((p) -> {
            p.setPlayerPhase(null);
            VirtualView view = p.getUser().getVirtualView();
            view.getDispatcher().clearAll();
        });
        switch (game.getPhase()) {
            case BEFORE_START -> {
                game.setPhase(GamePhase.SHIP_BUILD);
                game.startBuilding();
            }
            case SHIP_BUILD -> {
                boolean allPlayersOk = true;
                for (Player player : game.getPlayers()) {
                    player.setFinishedBuilding(true);
                    if (player.getPosition() == -1) {
                        game.placeRocket(player);
                    }
                    for (Tile[] tilesRow : player.getSpaceship().getTiles()) {
                        for (Tile tile : tilesRow) {
                            tile.setPlaceable(false);
                        }
                    }
                    if (player.getHand() != null) {
                        player.getDiscardPile().add(player.getHand());
                        player.setHand(null);
                    }
                    for (int i = 0; i < player.getReservedComponents().length; i++) {
                        if (player.getReservedComponents()[i] != null) {
                            player.getDiscardPile().add(player.getReservedComponents()[i]);
                            player.getReservedComponents()[i] = null;
                        }
                    }

                    // Remove rockets from board. If player has finished building it will be repositioned
                    game.getBoard().getPath()[player.getPosition()].setOccupied(false);

                    if (player.getSpaceship().getSpaceshipPieces(player, false).size() > 1 ||
                            !player.getSpaceship().checkIntegrity()) {
                        if (player.getSpaceship().getSpaceshipPieces(player, false).size() > 1) {
                            player.setPlayerPhase(PlayerPhase.SPACESHIP);
                            player.setSpaceshipPieces(player.getSpaceship().getSpaceshipPieces(player, false));
                        }
                        player.setFinishedBuilding(false);
                        player.setPosition(-1);
                        allPlayersOk = false;
                    }
                }
                sortPlayersByPosition(game.getPlayers());
                for (Player player : game.getPlayers().stream().filter((p) -> p.getPosition() != -1).toList()) {
                    player.setPlayerPhase(PlayerPhase.WAITING);
                    player.setPosition(-1); // Resets after sort to place later
                    game.placeRocket(player);
                }
                if (allPlayersOk) {
                    if (game.autoLoad()) {
                        game.setPhase(GamePhase.ADVENTURE_IDLE);
                        game.startAdventure();
                    }
                    else {
                        game.setPhase(GamePhase.SHIP_LOAD);
                    }
                }
                else {
                    game.setPhase(GamePhase.SHIP_FIX);
                }
            }
            case SHIP_FIX -> {
                if (game.autoLoad()) {
                    game.setPhase(GamePhase.ADVENTURE_IDLE);
                    game.startAdventure();
                }
                else {
                    game.setPhase(GamePhase.SHIP_LOAD);
                }
            }
            case SHIP_LOAD -> {
                game.setPhase(GamePhase.ADVENTURE_IDLE);
                game.startAdventure();
            }
            case ADVENTURE_IDLE -> {
                game.setPhase(GamePhase.CARD_DISCOVERED);
                game.resetTurn();
                Card card = game.getDiscoveredCard();
                if (card != null) {
                    card.discover(game);
                }
            }
            case CARD_DISCOVERED -> {
                game.setDiscoveredCard(null);
                game.clearDiceValues();
                for (Player p : game.getPlayers()) {
                    p.getSpaceship().linkConnectors();
                }
                if (game.getPiles().getFirst().getCards().isEmpty() ||
                        game.getActivePlayers().stream().allMatch(Player::hasAbandoned)) {
                    game.setPhase(GamePhase.END_OF_GAME);
                }
                else {
                    game.setPhase(GamePhase.ADVENTURE_IDLE);
                }
            }
        }
        game.getAbandonedPlayers().forEach(p -> {
            if (p.getPosition() != -1) {
                game.getBoard().getPath()[p.getPosition()].setOccupied(false);
                p.setPosition(-1);
            }
        });
        sortPlayersByPosition(game.getPlayers());
        if (game.getActivePlayers().stream().allMatch((p) -> p.hasAbandoned() || !p.isConnected())) {
            game.setPhase(GamePhase.END_OF_GAME);
        }
        else {
            game.getActivePlayers().clear();
            game.getActivePlayers().addAll(game.getPlayers().stream()
                    .filter((p) -> !p.hasAbandoned()).toList());
            if (game.getPhase() == GamePhase.ADVENTURE_IDLE) {
                for (Player player : game.getPlayers()) {
                    player.setPlayerPhase(PlayerPhase.WAITING);
                }
                game.getActivePlayers().stream().filter(Player::isConnected).findFirst().ifPresent((p) -> p.setPlayerPhase(PlayerPhase.IDLE));
            }
            game.getPlayers().stream()
                    .filter((p) -> p.getPlayerPhase() == null)
                    .forEach((p) -> p.setPlayerPhase(PlayerPhase.IDLE));
            setPhaseHandlers();
        }
        if (game.getPhase() == GamePhase.END_OF_GAME) {
            GameResults[] results = game.endOfGame();
            game.getPlayers().parallelStream().forEach((p) -> {
                p.getUser().getVirtualView().reset();
                p.getUser().getVirtualView().sendMessage(new Message<>(
                        MessageMode.ASYNCHRONOUS,
                        ServerMessageType.GAME_RESULTS,
                        "",
                        results));
            });
            game.getPlayers().clear();
        }
        else {
            game.updateSerial();
        }
    }

    private void setPhaseHandlers() {
        switch (game.getPhase()) {
            case SHIP_BUILD -> {
                for (Player player : game.getPlayers()) {
                    VirtualView view = player.getUser().getVirtualView();
                    if (game.getLevel() != GameLevel.FIRST_FLIGHT) {
                        view.getDispatcher().registerHandler(game.getPhase().name() + "/piles/look",
                                (virtualView, index) -> {
                                    if (index > 0 && index < game.getPiles().size()) {
                                        return new Message<>(ServerMessageType.PILE, game.getPiles().get(index).getCards().toArray(Card[]::new));
                                    }
                                    return new Message<>(ServerMessageType.ERROR, "Invalid index", null);
                                }, Integer.class, Card[].class);
                    }
                    view.getDispatcher().registerHandler(game.getPhase().name() + "/components/take",
                            (virtualView, index) -> {
                                if (game.takeComponent(virtualView.getUser().getPlayer(), index)) {
                                    game.updateSerial();
                                    return new Message<>(ServerMessageType.ACK, null);
                                }
                                return new Message<>(ServerMessageType.ERROR, "Cannot take component", null);
                            }, Integer.class, String.class);
                    view.getDispatcher().registerHandler(game.getPhase().name() + "/components/return",
                            (virtualView, body) -> {
                                if (game.returnComponent(virtualView.getUser().getPlayer())) {
                                    game.updateSerial();
                                    return new Message<>(ServerMessageType.ACK, null);
                                }
                                return new Message<>(ServerMessageType.ERROR, "Cannot return component", null);
                            }, Void.class, String.class);
                    view.getDispatcher().registerHandler(game.getPhase().name() + "/components/reserve",
                            (virtualView, body) -> {
                                if (virtualView.getUser().getPlayer().reserveComponent()) {
                                    game.updateSerial();
                                    return new Message<>(ServerMessageType.ACK, null);
                                }
                                return new Message<>(ServerMessageType.ERROR, "Cannot reserve component", null);
                            }, Void.class, String.class);
                    view.getDispatcher().registerHandler(game.getPhase().name() + "/components/de-reserve",
                            (virtualView, index) -> {
                                if (virtualView.getUser().getPlayer().takeReservedComponent(index)) {
                                    game.updateSerial();
                                    return new Message<>(ServerMessageType.ACK, null);
                                }
                                return new Message<>(ServerMessageType.ERROR, "Cannot take reserved component", null);
                            }, Integer.class, String.class);
                    view.getDispatcher().registerHandler(game.getPhase().name() + "/components/rotate",
                            (virtualView, direction) -> {
                                if (virtualView.getUser().getPlayer().getHand() != null) {
                                    virtualView.getUser().getPlayer().getHand().rotate(direction);
                                    game.updateSerial();
                                    return new Message<>(ServerMessageType.ACK, null);
                                }
                                return new Message<>(ServerMessageType.ERROR, "Empty hand", null);
                            }, Direction.class, String.class);
                    view.getDispatcher().registerHandler(game.getPhase().name() + "/components/place",
                            (virtualView, position) -> {
                                if (position == null) {
                                    return new Message<>(ServerMessageType.ERROR, "Invalid position", null);
                                }
                                Player p = virtualView.getUser().getPlayer();
                                if (!p.addComponent(position.row(), position.col())) {
                                    return new Message<>(ServerMessageType.ERROR, "Cannot place component in that position", null);
                                }
                                game.updateSerial();
                                return new Message<>(ServerMessageType.ACK, null);
                            }, ComponentChoice.class, String.class);

                    view.getDispatcher().registerHandler(game.getPhase().name() + "/board/place-rocket",
                            this::placeRocket, Void.class, String.class);

                    // TODO: remove in final version
                    view.getDispatcher().registerHandler(game.getPhase().name() + "/board/fastship",
                            this::fastship, Void.class, String.class);

                    if (game.getBoard().getHourglassSlots() != null && game.getBoard().getHourglassSlots().length > 0) {
                        view.getDispatcher().registerHandler(game.getPhase().name() + "/hourglass/rotate",
                                this::rotateHourglass, Void.class, String.class);
                    }
                }
            }
            case SHIP_FIX -> {
                for (Player player : game.getPlayers()) {
                    VirtualView view = player.getUser().getVirtualView();
                    if (player.getSpaceshipPieces().size() > 1) {
                        player.getSpaceshipPieces().forEach(Spaceship::checkIntegrity);
                        view.getDispatcher().registerHandler(game.getPhase().name() + "/spaceship/choose",
                                this::chooseSpaceship, Integer.class, String.class);
                    }
                    else if (!player.getSpaceship().checkIntegrity()) {
                        view.getDispatcher().registerHandler(game.getPhase().name() + "/components/discard",
                                this::discardComponent, ComponentChoice.class, String.class);
                    }
                }
            }
            case SHIP_LOAD -> {
                for (Player player : game.getPlayers()) {
                    VirtualView view = player.getUser().getVirtualView();
                    view.getDispatcher().registerHandler(game.getPhase().name() + "/spaceship/load",
                            this::resourcesTransaction, ResourceTransaction[].class, String.class);
                }
            }
            case ADVENTURE_IDLE -> {
                for (Player player : game.getPlayers()) {
                    VirtualView view = player.getUser().getVirtualView();
                    view.getDispatcher().registerHandler(game.getPhase().name() + "/abandon",
                            (virtualView, body) -> {
                                if (!virtualView.getUser().getPlayer().hasAbandoned()) {
                                    virtualView.getUser().getPlayer().abandonTrip();
                                    game.getActivePlayers().remove(virtualView.getUser().getPlayer());
                                    game.getAbandonedPlayers().add(virtualView.getUser().getPlayer());
                                    if (!game.getActivePlayers().isEmpty()) {
                                        game.getActivePlayers().stream().filter(Player::isConnected).findFirst().ifPresent((p) ->
                                                p.getUser().getVirtualView()
                                                .getDispatcher().registerHandler(game.getPhase().name() + "/draw-card",
                                                        this::drawCard, Void.class, Boolean.class));
                                    }
                                    game.updateSerial();
                                    return new Message<>(ServerMessageType.ACK, null);
                                }
                                return new Message<>(ServerMessageType.ERROR, "You already abandoned", null);
                            }, Void.class, Boolean.class);
                }
                if (!game.getActivePlayers().isEmpty()) {
                    game.getActivePlayers().stream().filter(Player::isConnected).findFirst().ifPresent((p) ->
                            p.getUser().getVirtualView()
                            .getDispatcher().registerHandler(game.getPhase().name() + "/draw-card",
                                    this::drawCard, Void.class, Boolean.class));
                }
            }
            case END_OF_GAME -> {
                for (Player player : game.getPlayers()) {
                    VirtualView view = player.getUser().getVirtualView();
                    view.getDispatcher().registerAllHandlers(HomeController.getInstance().getDispatcher());
                }
            }
            default -> {

            }
        }
    }

    public void sortPlayersByPosition(List<Player> players) {
        players.sort((player1, player2) -> {
            int compareResult = Integer.compare(player2.getLap(), player1.getLap());
            if (compareResult == 0) {
                compareResult = Integer.compare(player2.getPosition(), player1.getPosition());
            }
            return compareResult;
        });
    }
}
