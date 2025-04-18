package it.polimi.ingsw.psp52.controller.server;

import it.polimi.ingsw.psp52.controller.MessageDispatcher;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.view.server.VirtualView;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class LobbiesController {
    private final static LobbiesController instance = new LobbiesController();

    private final List<Game> games = new ArrayList<>();

    private final MessageDispatcher lobbiesDispatcher = new MessageDispatcher();

    private LobbiesController() {
        lobbiesDispatcher.registerHandler("games/list", this::getGames);
        lobbiesDispatcher.registerHandler("games/new", this::newGame);
        lobbiesDispatcher.registerHandler("games/join", this::joinGame);

        // Thread to remove empty games
        new Thread(this::removeEmptyGames).start();
    }

    public static LobbiesController getInstance() {
        return instance;
    }

    public MessageDispatcher getDispatcher() {
        return lobbiesDispatcher;
    }

    public List<Game> getGames(VirtualView virtualView, Object body) {
        GameLevel level;
        try {
            level = (GameLevel) body;
        }
        catch (ClassCastException e) {
            // TODO: error handling
            return null;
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
        return availableGames.stream()
                .filter(g -> g.getPhase() == GamePhase.BEFORE_START &&
                        !g.getActivePlayers().isEmpty() && g.getActivePlayers().size() < 4)
                .toList();
    }

    public Game newGame(VirtualView virtualView, Object body) {
        GameLevel level;
        try {
            level = (GameLevel) body;
        }
        catch (ClassCastException e) {
            // TODO: error handling
            return null;
        }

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

        Game newGame = new Game(level);
        newGame.bindController(new GameController(newGame));
        Player p = new Player(virtualView.getUser());
        p.bindController(new PlayerController(p));
        newGame.addPlayer(p);
        virtualView.getDispatcher().clearAll();
        virtualView.getDispatcher().registerAllHandlers(newGame.getController().getDispatcher());
        synchronized (games) {
            games.add(newGame);
        }

        return newGame;
    }

    /**
     * Adds user to the specified game
     * @param virtualView virtual view of the user to be added
     * @param body request body: the object will be cast into an {@link Integer}
     * @return the current game status
     */
    public Game joinGame(VirtualView virtualView, Object body) {
        if (virtualView.getUser() == null) {
            return null;
        }
        Integer gameId;
        try {
            gameId = (Integer) body;
        }
        catch (ClassCastException e) {
            // TODO: error handling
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
                    return game;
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
