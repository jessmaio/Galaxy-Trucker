package it.polimi.ingsw.psp52.util.generators;

import it.polimi.ingsw.psp52.model.Board;
import it.polimi.ingsw.psp52.model.BoardPosition;
import it.polimi.ingsw.psp52.model.GameLevel;

import java.util.Arrays;
import java.util.EnumMap;

public final class BoardsGenerator {
    private static final EnumMap<GameLevel, BoardPosition[]> boardPaths = new EnumMap<>(GameLevel.class);
    private static final EnumMap<GameLevel, BoardPosition[]> hourglassSlots = new EnumMap<>(GameLevel.class);
    static {
        boardPaths.put(GameLevel.FIRST_FLIGHT, new BoardPosition[]{
                new BoardPosition(195, 82, 70),
                new BoardPosition(268, 59, 80),
                new BoardPosition(344, 48, 87),
                new BoardPosition(419, 49, 95),
                new BoardPosition(496, 60, 106),
                new BoardPosition(569, 85, 116),
                new BoardPosition(636, 130, 140),
                new BoardPosition(670, 213, 194),
                new BoardPosition(629, 286, 230),
                new BoardPosition(562, 328, 250),
                new BoardPosition(489, 351, 260),
                new BoardPosition(414, 361, 267),
                new BoardPosition(338, 361, 275),
                new BoardPosition(262, 350, 285),
                new BoardPosition(188, 325, 297),
                new BoardPosition(121, 280, 320),
                new BoardPosition(87, 197, 15),
                new BoardPosition(128, 123, 53)
        });
        boardPaths.put(GameLevel.ONE, new BoardPosition[]{
                new BoardPosition(195, 82, 70),
                new BoardPosition(268, 59, 80),
                new BoardPosition(344, 48, 87),
                new BoardPosition(419, 49, 95),
                new BoardPosition(496, 60, 106),
                new BoardPosition(569, 85, 116),
                new BoardPosition(636, 130, 140),
                new BoardPosition(670, 213, 194),
                new BoardPosition(629, 286, 230),
                new BoardPosition(562, 328, 250),
                new BoardPosition(489, 351, 260),
                new BoardPosition(414, 361, 267),
                new BoardPosition(338, 361, 275),
                new BoardPosition(262, 350, 285),
                new BoardPosition(188, 325, 297),
                new BoardPosition(121, 280, 320),
                new BoardPosition(87, 197, 15),
                new BoardPosition(128, 123, 53)
        });
        boardPaths.put(GameLevel.TWO, new BoardPosition[]{
                new BoardPosition(177, 96, 66),
                new BoardPosition(234, 74, 75),
                new BoardPosition(294, 61, 83),
                new BoardPosition(352, 55, 88),
                new BoardPosition(413, 56, 95),
                new BoardPosition(473, 63, 101),
                new BoardPosition(530, 78, 110),
                new BoardPosition(588, 101, 118),
                new BoardPosition(640, 138, 136),
                new BoardPosition(676, 195, 169),
                new BoardPosition(672, 265, 207),
                new BoardPosition(632, 317, 230),
                new BoardPosition(579, 351, 245),
                new BoardPosition(522, 373, 253),
                new BoardPosition(463, 386, 262),
                new BoardPosition(403, 392, 269),
                new BoardPosition(342, 392, 274),
                new BoardPosition(283, 384, 280),
                new BoardPosition(224, 370, 290),
                new BoardPosition(167, 346, 300),
                new BoardPosition(115, 309, 315),
                new BoardPosition(79, 251, 350),
                new BoardPosition(84, 182, 30),
                new BoardPosition(125, 130, 55),
        });

        hourglassSlots.put(GameLevel.FIRST_FLIGHT, new BoardPosition[0]);
        hourglassSlots.put(GameLevel.ONE, new BoardPosition[0]);
        hourglassSlots.put(GameLevel.TWO, new BoardPosition[]{
                new BoardPosition(843, 87, 0),
                new BoardPosition(933, 124, 0),
                new BoardPosition(986, 205, 0)
        });
    }

    private BoardsGenerator() {

    }

    public synchronized static Board generateBoard(GameLevel level) {
        BoardPosition[] path = Arrays.stream(boardPaths.get(level)).map(BoardPosition::copy).toArray(BoardPosition[]::new);
        BoardPosition[] hourglassSlot = Arrays.stream(hourglassSlots.get(level)).map(BoardPosition::copy).toArray(BoardPosition[]::new);
        switch (level) {
            case FIRST_FLIGHT, ONE -> {
                return new Board(
                        path,
                        new int[]{4, 2, 1, 0},
                        hourglassSlot,
                        new int[]{4, 3, 2, 1},
                        2,
                        1,
                        -1,
                        "cardboard/cardboard-first_flight.png");
            }
            case TWO -> {
                return new Board(
                        path,
                        new int[]{6, 3, 1, 0},
                        hourglassSlot,
                        new int[]{8, 6, 4, 2},
                        4,
                        1,
                        -1,
                        "cardboard/cardboard-two.png");
            }
        }
        return null;
    }
}
