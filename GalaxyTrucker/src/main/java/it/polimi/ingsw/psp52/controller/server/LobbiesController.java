package it.polimi.ingsw.psp52.controller.server;

import it.polimi.ingsw.psp52.Server;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.view.messages.MessageMode;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import it.polimi.ingsw.psp52.view.messages.dto.GameInfo;
import it.polimi.ingsw.psp52.view.server.VirtualView;
import it.polimi.ingsw.psp52.view.messages.Message;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class LobbiesController {
    private final static LobbiesController instance = new LobbiesController();

    private final List<Game> games = new ArrayList<>();

    private final MessageDispatcher lobbiesDispatcher = new MessageDispatcher();

    private long updateSerial;

    private final Set<VirtualView> views = new HashSet<>();

    private final int syncTime = 5;

    private final int disconnectTime = 10;

    private LobbiesController() {
        lobbiesDispatcher.registerHandler("games/list", this::getGames, GameLevel.class, GameInfo[].class);
        lobbiesDispatcher.registerHandler("games/new", this::newGame, GameInfo.class, Game.class);
        lobbiesDispatcher.registerHandler("games/join", this::joinGame, Long.class, Game.class);

        updateSerial = 0;

        // Remove empty games
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);
        scheduler.scheduleAtFixedRate(this::removeEmptyGames, 0, syncTime, TimeUnit.MINUTES);
        scheduler.scheduleAtFixedRate(this::removeInactiveViews, disconnectTime, disconnectTime, TimeUnit.SECONDS);
    }

    public static LobbiesController getInstance() {
        return instance;
    }

    public MessageDispatcher getDispatcher() {
        return lobbiesDispatcher;
    }

    /**
     * Checks if the user connected to the {@code virtualView} is in a game.
     * @param virtualView       the caller's virtual view
     * @return                  the game the user is in, or null if the user isn't in any games
     */
    public Game isInGame(VirtualView virtualView) {
        synchronized (games) {
            Game game = games.stream().filter((g) -> !g.getActivePlayers().isEmpty() && g.getPlayers().stream()
                    .anyMatch((p) -> p.getUser().equals(virtualView.getUser()))).findFirst().orElse(null);
            if (game != null) {
                game.getPlayers().stream()
                        .filter((p) -> p.getUser().equals(virtualView.getUser())).findFirst()
                        .ifPresent((p) -> {
                            p.getUser().setVirtualView(virtualView);
                            p.setConnected(true);
                        });
                game.updateSerial();
            }
            return game;
        }
    }

    /**
     * Gets the games that match the filter.
     * @param virtualView       the caller's virtual view
     * @param level             the level filter (null to clear filter)
     * @return                  a message with type {@link ServerMessageType#GAMES} containing the array of {@link GameInfo}
     */
    public Message<GameInfo[]> getGames(VirtualView virtualView, GameLevel level) {
        // Adds view to "interested views"
        synchronized (views) {
            views.add(virtualView);
        }
        // Filtering for level
        List<Game> availableGames = new ArrayList<>();
        synchronized (games) {
            if (level == null) {
                availableGames.addAll(games.stream().toList());
            }
            else {
                availableGames.addAll(games.stream().filter(g -> g.getLevel() == level).toList());
            }
        }
        GameInfo[] gamesInfo = availableGames.stream()
                .filter(g -> g.getPhase() == GamePhase.BEFORE_START &&
                        !g.getActivePlayers().isEmpty() && g.getActivePlayers().size() < 4)
                .map((g) -> new GameInfo(g.getGameId(), g.getGameName(), g.getLevel(), g.getPlayers().size()))
                .toArray(GameInfo[]::new);
        virtualView.reset();
        return new Message<>(ServerMessageType.GAMES, gamesInfo);
    }

    /**
     * Creates a new game.
     * @param virtualView       the caller's virtual view
     * @param gameInfo          the game's settings
     * @return                  a message with type {@link ServerMessageType#GAME_MODEL} containing the current game status
     */
    public Message<Game> newGame(VirtualView virtualView, GameInfo gameInfo) {
        // User not in other games
        removeEmptyGames();
        synchronized (games) {
            if (games.stream()
                    .anyMatch(g -> g.getActivePlayers().stream()
                            .anyMatch(p -> p.getUser().equals(virtualView.getUser()))
                    )
            ) {
                System.out.println("[LobbiesController] newGame → ERROR: User already in game");
                return new Message<>(ServerMessageType.ERROR, "User already in game", null);
            }
        }

        String gameName = gameInfo.getGameName().substring(0, Math.min(gameInfo.getGameName().length(), 32));
        synchronized (games) {
            if (games.stream().anyMatch((g) -> g.getGameName().equals(gameName))) {
                return new Message<>(ServerMessageType.ERROR, "Game with this name already exists", null);
            }
        }

        Game newGame = new Game(gameName, gameInfo.getLevel());
        newGame.bindController(new GameController(newGame));
        Player p = new Player(virtualView.getUser());
        p.bindController(new PlayerController(p));
        newGame.addPlayer(p);
        virtualView.getDispatcher().clearAll();
        virtualView.getDispatcher().registerAllHandlers(newGame.getController().getDispatcher());
        synchronized (games) {
            games.add(newGame);
        }
        synchronized (views) {
            views.remove(virtualView);
        }
        updateSerial();
        return new Message<>(ServerMessageType.GAME_MODEL, newGame);
    }

    /**
     * Adds user to the specified game.
     * @param virtualView       the caller's virtual view
     * @param gameId            the id of the game to join
     * @return                  a message with type {@link ServerMessageType#GAME_MODEL} containing the current game status
     */
    public Message<Game> joinGame(VirtualView virtualView, Long gameId) {
        if (virtualView.getUser() == null) {
            return new Message<>(ServerMessageType.ERROR, "Not logged in", null);
        }
        if (gameId == null) {
            return new Message<>(ServerMessageType.ERROR, "Invalid game ID", null);
        }

        // User not in other games
        synchronized (games) {
            if (games.stream()
                    .anyMatch((g) -> g.getActivePlayers().stream()
                            .anyMatch((p) -> p.getUser().equals(virtualView.getUser()))
                    )
            ) {
                return new Message<>(ServerMessageType.ERROR, "User already in game", null);
            }
            Game game = games.stream().filter((g) -> g.getGameId() == gameId).findFirst().orElse(null);
            if (game != null) {
                if (game.getPhase() == GamePhase.BEFORE_START && game.getActivePlayers().size() < 4) {
                    Player p = new Player(virtualView.getUser());
                    p.bindController(new PlayerController(p));
                    game.addPlayer(p);
                    virtualView.getDispatcher().clearAll();
                    virtualView.getDispatcher().registerAllHandlers(game.getController().getDispatcher());
                    synchronized (views) {
                        views.remove(virtualView);
                    }
                    updateSerial();
                    return new Message<>(ServerMessageType.GAME_MODEL, game);
                }
                else {
                    return new Message<>(ServerMessageType.ERROR, "Game started or full", null);
                }
            }
            else {
                return new Message<>(ServerMessageType.ERROR, "No game found", null);
            }
        }
    }

    /**
     * Updates the lobbies controller's serial number and notifies all the connected virtual views that an update has occurred
     * sending a message with {@link ServerMessageType#GAMES_UPDATE}.
     */
    public synchronized void updateSerial() {
        updateSerial++;
        removeInactiveViews();
        views.parallelStream().forEach((v) -> {
            v.reset();
            v.sendMessage(new Message<>(MessageMode.ASYNCHRONOUS, ServerMessageType.GAMES_UPDATE, "", updateSerial));
        });
    }

    /**
     * Removes empty games (those with zero active players)
     */
    private void removeEmptyGames() {
        synchronized (games) {
            if (!games.isEmpty()) {
                games.removeIf((g) -> g.getActivePlayers().isEmpty());
            }
        }
    }

    /**
     * Removes all the inactive views
     */
    private void removeInactiveViews() {
        synchronized (views) {
            views.removeIf(v -> System.currentTimeMillis() - v.getLastPingTime() > Server.getTimeout() || v.getUser() == null);
        }
    }
}
