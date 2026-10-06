package controller.client.pages.gui;

import controller.client.ClientController;
import model.Game;
import model.GameLevel;
import view.messages.Message;
import view.messages.ServerMessageType;
import view.messages.dto.GameInfo;

import java.util.*;

public class GuiLobbyPage {
    private final List<GameInfo> gamesList = new ArrayList<>();
    private GameLevel filterLevel = null;

    private long currentGamesUpdate;

    public List<GameInfo> getGamesList() {
        return gamesList;
    }

    public void setGamesList(List<GameInfo> gamesList) {
        this.gamesList.clear();
        this.gamesList.addAll(gamesList);
    }

    public GameLevel getFilterLevel() {
        return filterLevel;
    }

    public long getCurrentGamesUpdate() {
        return currentGamesUpdate;
    }

    public void setCurrentGamesUpdate(long currentGamesUpdate) {
        this.currentGamesUpdate = currentGamesUpdate;
    }

    public String create(String name, GameLevel level) {
        GameInfo info = new GameInfo(name, level);
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>("games/new", info));
        if (response.getType().equals(ServerMessageType.GAME_MODEL.name())) {
            Game game = (Game) response.getBody();
            Map<String, Object> params = new HashMap<>();
            params.put("game", game);
            ClientController.getInstance().getPagesManager().loadPage( game.getPhase().name().toLowerCase(), params);
        }
        return response.getDescription();
    }

    public String join(long gameId) {
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>("games/join", gameId));
        if (response.getType().equals(ServerMessageType.GAME_MODEL.name())) {
            Game game = (Game) response.getBody();
            Map<String, Object> params = new HashMap<>();
            params.put("game", game);
            ClientController.getInstance().getPagesManager().loadPage( game.getPhase().name().toLowerCase(), params);
        }
        return response.getDescription();
    }

    public boolean needsUpdate(long currentGamesUpdate) {
        if (this.currentGamesUpdate < currentGamesUpdate) {
            this.currentGamesUpdate = currentGamesUpdate;
            return true;
        }
        return false;
    }

    public GameInfo[] updateGames() {
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>("games/list", filterLevel));
        if (response.getType().equals(ServerMessageType.GAMES.name())) {
            GameInfo[] games = (GameInfo[]) response.getBody();
            gamesList.clear();
            gamesList.addAll(Arrays.asList(games));
            return games;
        }
        else {
            return null;
        }
    }

    public GameInfo[] applyFilter(GameLevel level) {
        this.filterLevel = level;
        return updateGames();
    }
}
