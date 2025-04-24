package it.polimi.ingsw.psp52.view.messages.bodies;

import it.polimi.ingsw.psp52.model.GameLevel;

public class GameInfo {
    private final long gameId;
    private final String gameName;
    private final GameLevel gameLevel;
    private final int playerCount;

    public GameInfo(long gameId, String gameName, GameLevel gameLevel) {
        this.gameId = gameId;
        this.gameName = gameName;
        this.gameLevel = gameLevel;
        this.playerCount = 0;
    }

    public GameInfo(long gameId, String gameName, GameLevel gameLevel, int playerCount) {
        this.gameId = gameId;
        this.gameName = gameName;
        this.gameLevel = gameLevel;
        this.playerCount = playerCount;
    }

    public long getGameId() {
        return gameId;
    }

    public String getGameName() {
        return gameName;
    }

    public GameLevel getLevel() {
        return gameLevel;
    }

    public int getPlayerCount() {
        return playerCount;
    }
}
