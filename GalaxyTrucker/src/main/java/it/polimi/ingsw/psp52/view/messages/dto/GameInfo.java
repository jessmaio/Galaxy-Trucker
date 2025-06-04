package it.polimi.ingsw.psp52.view.messages.dto;

import it.polimi.ingsw.psp52.model.GameLevel;

import java.io.Serializable;

public class GameInfo implements Serializable {
    private final long gameId;
    private final String gameName;
    private final GameLevel gameLevel;
    private final int playerCount;

    public GameInfo(long gameId, String gameName, GameLevel gameLevel, int playerCount) {
        this.gameId = gameId;
        this.gameName = gameName;
        this.gameLevel = gameLevel;
        //TODO: list of Players ?
        this.playerCount = playerCount;
    }

    public GameInfo(long gameId, String gameName, GameLevel gameLevel) {
        this(gameId, gameName, gameLevel, 0);
    }

    public GameInfo(String gameName, GameLevel gameLevel) {
        this(0, gameName, gameLevel, 0);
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
