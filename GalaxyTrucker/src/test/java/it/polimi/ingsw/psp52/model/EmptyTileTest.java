package it.polimi.ingsw.psp52.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EmptyTileTest {
    private EmptyTile tile;

    @BeforeEach
    void setUp() {
        tile = new EmptyTile(0,0);
    }

    @Test
    void testCorrectInit() {
        assertAll(
                () -> assertEquals(0, tile.getRow()),
                () -> assertEquals(0, tile.getColumn()),
                () -> assertFalse(tile.isPlaceable())
        );
    }

    @Test
    void testPlaceableUnchanged() {
        tile.setPlaceable(true);
        assertFalse(tile.isPlaceable());
    }

    @Test
    void testGetComponent() {
        assertNull(tile.getComponent());
    }

    @Test
    void testAddComponent() {
        assertFalse(tile.addComponent(null, null, false));
    }

    @Test
    void testRemoveComponent() {
        assertNull(tile.removeComponent(null));
    }

    @Test
    void testCheckIntegrity() {
        tile.checkIntegrity(null);
        assertTrue(tile.isValid());
    }

    @Test
    void testCopy() {
        EmptyTile newTile = (EmptyTile) tile.copy();
        assertAll(
                () -> assertNotSame(tile, newTile),
                () -> assertEquals(new EmptyTile(tile.getRow(), tile.getColumn()).getRow(), newTile.getRow()),
                () -> assertEquals(new EmptyTile(tile.getRow(), tile.getColumn()).getColumn(), newTile.getColumn()),
                () -> assertFalse(newTile.isPlaceable())
        );
    }
}