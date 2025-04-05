package it.polimi.ingsw.psp52.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BoardPositionTest {
    private BoardPosition boardPosition;

    @BeforeEach
    void setUp() {
        boardPosition = new BoardPosition(100, 200, 5);
    }

    @Test
    void testGetters() {
        assertAll(
            () -> assertEquals(100, boardPosition.getLeft()),
            () -> assertEquals(200, boardPosition.getRight()),
            () -> assertEquals(5, boardPosition.getRotation())
        );
    }

    @Test
    void testOccupied() {
        assertFalse(boardPosition.isOccupied(), "New board position is not occupied");

        boardPosition.setOccupied(true);
        assertTrue(boardPosition.isOccupied());
    }
}