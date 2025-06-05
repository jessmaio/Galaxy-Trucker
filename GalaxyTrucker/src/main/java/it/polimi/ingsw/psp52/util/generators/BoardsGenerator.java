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
        boardPaths.put(GameLevel.ONE, new BoardPosition[]{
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
        boardPaths.put(GameLevel.TWO, new BoardPosition[]{
                new BoardPosition(238, 136, 336),
                new BoardPosition(316, 104, 344),
                new BoardPosition(397, 84, 353),
                new BoardPosition(475, 75, 360),
                new BoardPosition(557, 75, 3),
                new BoardPosition(639, 83, 11),
                new BoardPosition(720, 102, 19),
                new BoardPosition(800, 133, 30),
                new BoardPosition(876, 184, 47),
                new BoardPosition(935, 268, 78),
                new BoardPosition(933, 377, 118),
                new BoardPosition(878, 456, 142),
                new BoardPosition(805, 507, 155),
                new BoardPosition(727, 539, 164),
                new BoardPosition(647, 558, 172),
                new BoardPosition(566, 567, 179),
                new BoardPosition(484, 568, 184),
                new BoardPosition(402, 559, 192),
                new BoardPosition(320, 540, 200),
                new BoardPosition(241, 508, 210),
                new BoardPosition(165, 457, 228),
                new BoardPosition(107, 372, 260),
                new BoardPosition(109, 265, 298),
                new BoardPosition(165, 185, 322)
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
