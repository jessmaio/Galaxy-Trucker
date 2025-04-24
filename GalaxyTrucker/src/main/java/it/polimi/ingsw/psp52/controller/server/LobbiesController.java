package it.polimi.ingsw.psp52.controller.server;

import it.polimi.ingsw.psp52.controller.MessageDispatcher;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.view.messages.bodies.GameInfo;
import it.polimi.ingsw.psp52.view.server.VirtualView;
import it.polimi.ingsw.psp52.view.messages.Message;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class LobbiesController {
    private final static LobbiesController instance = new LobbiesController();

    private final List<Game> games = new ArrayList<>();

    private final MessageDispatcher lobbiesDispatcher = new MessageDispatcher();

    private LobbiesController() {
        lobbiesDispatcher.registerHandler("games/list", this::getGames, GameLevel.class, GameInfo[].class);
        lobbiesDispatcher.registerHandler("games/new", this::newGame, GameInfo.class, Game.class);
        lobbiesDispatcher.registerHandler("games/join", this::joinGame, Integer.class, Game.class);

        // Thread to remove empty games
        new Thread(this::removeEmptyGames).start();
    }

    public static LobbiesController getInstance() {
        return instance;
    }

    public MessageDispatcher getDispatcher() {
        return lobbiesDispatcher;
    }

    public Message<GameInfo[]> getGames(VirtualView virtualView, GameLevel level) {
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
        // TODO: server message types
        return new Message<>("games-info", gamesInfo);
    }

    public Message<Game> newGame(VirtualView virtualView, GameInfo gameInfo) {
        // User not in other games
        synchronized (games) {
            if (games.stream()
                    .noneMatch(g -> g.getActivePlayers().stream()
                            .anyMatch(p -> p.getUser().equals(virtualView.getUser()))
                    )
            ) {
                // TODO: error handling
                return null;
            }
        }

        Game newGame = new Game(gameInfo.getGameName(), gameInfo.getLevel());
        newGame.bindController(new GameController(newGame));
        Player p = new Player(virtualView.getUser());
        p.bindController(new PlayerController(p));
        newGame.addPlayer(p);
        virtualView.getDispatcher().clearAll();
        virtualView.getDispatcher().registerAllHandlers(newGame.getController().getDispatcher());
        synchronized (games) {
            games.add(newGame);
        }

        // TODO: server message types
        return new Message<>("game", newGame);
    }

    /**
     * Adds user to the specified game
     * @param virtualView virtual view of the user to be added
     * @param gameId the id of the game to join
     * @return the current game status
     */
    public Message<Game> joinGame(VirtualView virtualView, Integer gameId) {
        if (virtualView.getUser() == null) {
            return null;
        }
        if (gameId == null) {
            // TODO: error handling
            return null;
        }

        // User not in other games
        synchronized (games) {
            if (games.stream()
                    .noneMatch((g) -> g.getActivePlayers().stream()
                            .anyMatch((p) -> p.getUser().equals(virtualView.getUser()))
                    )
            ) {
                // TODO: error handling
                return null;
            }
            Game game = games.stream().filter((g) -> g.getGameId() == gameId).findFirst().orElse(null);
            if (game != null) {
                if (game.getPhase() == GamePhase.BEFORE_START && game.getActivePlayers().size() < 4) {
                    Player p = new Player(virtualView.getUser());
                    p.bindController(new PlayerController(p));
                    game.addPlayer(p);
                    virtualView.getDispatcher().clearAll();
                    virtualView.getDispatcher().registerAllHandlers(game.getController().getDispatcher());
                    return new Message<>("game", game);
                }
                else {
                    // TODO: error handling
                    return null;
                }
            }
            else {
                // TODO: error handling
                return null;
            }
        }
    }

    /**
     * Removes empty games (those with zero players) every 5 minutes
     */
    private void removeEmptyGames() {
        // TODO: maybe exit condition
        try {
            while (true) {
                Thread.sleep(Duration.ofMinutes(5));
                synchronized (games) {
                    if (!games.isEmpty()) {
                        games.removeIf((g) -> g.getActivePlayers().isEmpty());
                    }
                }
            }
        }
        catch (InterruptedException e) {
            // Do nothing
        }
    }
}
