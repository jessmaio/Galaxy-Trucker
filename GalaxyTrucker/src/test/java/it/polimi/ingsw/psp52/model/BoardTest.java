package it.polimi.ingsw.psp52.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BoardTest {
    private Board board;

    @BeforeEach
    void setUp() {
        BoardPosition[] path = new BoardPosition[18];
        for (int i = 0; i < path.length; i++) {
            path[i] = new BoardPosition(i, i * 2, i * 3);
        }
        BoardPosition[] hourglassSlots = new BoardPosition[0];
        for (int i = 0; i < hourglassSlots.length; i++) {
            hourglassSlots[i] = new BoardPosition(i * 2, i * 4, i * 6);
        }

        board = new Board(
                path,
                new int[]{ 4, 2, 1, 0 },
                hourglassSlots,
                new int[]{ 4, 3, 2, 1 },
                2,
                1,
                -1,
                ""
        );
    }

    @Test
    void testCorrectInit() {
        assertAll(
                () -> {
                    for (int i = 0; i < board.getPath().length; i++) {
                        assertEquals(i, board.getPath()[i].getLeft());
                        assertEquals(i * 2, board.getPath()[i].getRight());
                        assertEquals(i * 3, board.getPath()[i].getRotation());
                        assertFalse(board.getPath()[i].isOccupied());
                    }
                },
                () -> assertArrayEquals(new int[]{ 4, 2, 1, 0 }, board.getStartPositions()),
                () -> {
                    for (int i = 0; i < board.getHourglassSlots().length; i++) {
                        assertEquals(i * 2, board.getHourglassSlots()[i].getLeft());
                        assertEquals(i * 4, board.getHourglassSlots()[i].getRight());
                        assertEquals(i * 6, board.getHourglassSlots()[i].getRotation());
                    }
                },
                () -> assertArrayEquals(new int[]{ 4, 3, 2, 1 }, board.getFinishOrderReward()),
                () -> assertEquals(2, board.getBestShipAwardPoints()),
                () -> assertEquals(1, board.getGoodsValueMultiplier()),
                () -> assertEquals(-1, board.getLostComponentPenalty()),
                () -> assertEquals("", board.getIcon())
        );
    }
}