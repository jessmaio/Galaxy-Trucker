package it.polimi.ingsw.psp52.util.generators;

import it.polimi.ingsw.psp52.model.Board;
import it.polimi.ingsw.psp52.model.BoardPosition;
import it.polimi.ingsw.psp52.model.GameLevel;

import java.util.EnumMap;

public final class BoardsGenerator {
    private static EnumMap<GameLevel, BoardPosition[]> boards = new EnumMap<>(GameLevel.class);
    static {
        boards.put(GameLevel.FIRST_FLIGHT, new BoardPosition[]{
                new BoardPosition(244, 98, 340),
                new BoardPosition(338, 70, 350),
                new BoardPosition(433, 56, 358),
                new BoardPosition(530, 56, 6),
                new BoardPosition(627, 67, 15),
                new BoardPosition(722, 95, 28),
                new BoardPosition(814, 148, 52),
                new BoardPosition(868, 258, 105),
                new BoardPosition(816, 355, 142),
                new BoardPosition(729, 408, 160),
                new BoardPosition(636, 436, 170),
                new BoardPosition(541, 450, 179),
                new BoardPosition(445, 450, 185),
                new BoardPosition(349, 439, 195),
                new BoardPosition(253, 411, 208),
                new BoardPosition(161, 357, 231),
                new BoardPosition(106, 249, 284),
                new BoardPosition(159, 151, 322)
        });
    }

    private BoardsGenerator() {

    }

    public synchronized static Board generateBoard(GameLevel level) {
        return null;
    }
}
