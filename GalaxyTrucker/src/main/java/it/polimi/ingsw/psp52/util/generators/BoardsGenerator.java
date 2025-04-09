package it.polimi.ingsw.psp52.util.generators;

import it.polimi.ingsw.psp52.model.Board;
import it.polimi.ingsw.psp52.model.BoardPosition;
import it.polimi.ingsw.psp52.model.GameLevel;

import java.util.EnumMap;

public final class BoardsGenerator {
    private static EnumMap<GameLevel, BoardPosition[]> boards = new EnumMap<>(GameLevel.class);
    static {
        boards.put(GameLevel.FIRST_FLIGHT, new BoardPosition[]{
                new BoardPosition(0, 0, 0),
                new BoardPosition(0, 0, 0),
                new BoardPosition(0, 0, 0),
                new BoardPosition(0, 0, 0),
                new BoardPosition(0, 0, 0),
                new BoardPosition(0, 0, 0),
                new BoardPosition(0, 0, 0),
                new BoardPosition(0, 0, 0),
                new BoardPosition(0, 0, 0),
                new BoardPosition(0, 0, 0),
                new BoardPosition(0, 0, 0),
                new BoardPosition(0, 0, 0),
                new BoardPosition(0, 0, 0),
                new BoardPosition(0, 0, 0),
                new BoardPosition(0, 0, 0),
                new BoardPosition(0, 0, 0),
                new BoardPosition(0, 0, 0),
                new BoardPosition(0, 0, 0)
        });
    }

    private BoardsGenerator() {

    }

    public static Board generateBoard(GameLevel level) {
        return null;
    }
}
