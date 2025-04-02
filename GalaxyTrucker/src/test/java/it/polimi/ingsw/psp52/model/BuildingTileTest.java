package it.polimi.ingsw.psp52.model;

import it.polimi.ingsw.psp52.model.components.Component;
import it.polimi.ingsw.psp52.model.components.Engine;
import it.polimi.ingsw.psp52.model.components.SewerPipes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;

import static org.junit.jupiter.api.Assertions.*;

class BuildingTileTest {
    private Tile[][] tiles;
    private Component testComponent, testComponent2;

    @BeforeEach
    void setUp() {
        testComponent = new SewerPipes("", Direction.UP, new EnumMap<>(Direction.class));
        testComponent2 = new Engine("", Direction.DOWN, new EnumMap<>(Direction.class), 1, 0);
        tiles = new Tile[3][3];

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                tiles[i][j] = new BuildingTile(i, j);
            }
        }
    }

    @Test
    void testCorrectInit() {
        assertAll(
                () -> assertEquals(1, tiles[1][1].getRow()),
                () -> assertEquals(1, tiles[1][1].getColumn()),
                () -> assertFalse(tiles[1][1].isPlaceable()),
                () -> assertNull(tiles[1][1].getComponent())
        );
    }

    @Test
    void testAddComponentSuccess() {
        assertTrue(tiles[1][1].addComponent(tiles, testComponent, true));
        assertFalse(tiles[1][1].isPlaceable());
        assertEquals(testComponent, tiles[1][1].getComponent());
    }

    @Test
    void testAddComponentFailure() {
        assertFalse(tiles[1][1].addComponent(tiles, null, true));
        assertNull(tiles[1][1].getComponent());
    }

    @Test
    void testAddComponentNotForced() {
        assertFalse(tiles[1][1].addComponent(tiles, testComponent, false));
        assertNull(tiles[1][1].getComponent());
    }

    @Test
    void testAddComponentWithTiles() {
        assertTrue(tiles[1][1].addComponent(tiles, testComponent, true));
        assertAll(
                () -> assertFalse(tiles[1][1].isPlaceable()),
                () -> assertTrue(tiles[0][1].isPlaceable()),
                () -> assertTrue(tiles[2][1].isPlaceable()),
                () -> assertTrue(tiles[1][0].isPlaceable()),
                () -> assertTrue(tiles[1][2].isPlaceable()),
                () -> assertFalse(tiles[0][0].isPlaceable()),
                () -> assertFalse(tiles[0][2].isPlaceable()),
                () -> assertFalse(tiles[2][0].isPlaceable()),
                () -> assertFalse(tiles[2][2].isPlaceable())
        );
    }

    @Test
    void testAddComponentWithTilesToMargin() {
        assertTrue(tiles[0][0].addComponent(tiles, testComponent, true));
        assertAll(
                () -> assertFalse(tiles[0][0].isPlaceable()),
                () -> assertTrue(tiles[0][1].isPlaceable()),
                () -> assertTrue(tiles[1][0].isPlaceable()),
                () -> assertFalse(tiles[0][2].isPlaceable()),
                () -> assertFalse(tiles[1][1].isPlaceable()),
                () -> assertFalse(tiles[1][2].isPlaceable()),
                () -> assertFalse(tiles[2][0].isPlaceable()),
                () -> assertFalse(tiles[2][1].isPlaceable()),
                () -> assertFalse(tiles[2][2].isPlaceable())
        );
    }

    @Test
    void testAddComponentAfterAdd() {
        assertTrue(tiles[1][1].addComponent(tiles, testComponent, true));
        assertFalse(tiles[1][1].isPlaceable());
        assertTrue(tiles[0][1].isPlaceable());
        assertTrue(tiles[0][1].addComponent(tiles, testComponent2, false));
    }

    @Test
    void testRemoveComponent() {
        tiles[1][1].addComponent(tiles, testComponent, true);
        Component removed = tiles[1][1].removeComponent(tiles);
        assertAll(
                () -> assertSame(testComponent, removed),
                () -> assertFalse(tiles[1][1].isPlaceable()),
                () -> assertNull(tiles[1][1].getComponent())
        );
    }

    @Test
    void testCheckIntegrity() {
        assertTrue(tiles[1][1].addComponent(tiles, testComponent, true));
        assertTrue(tiles[0][1].addComponent(tiles, testComponent2, false));
        tiles[1][1].checkIntegrity(tiles);
        tiles[0][1].checkIntegrity(tiles);
        assertFalse(tiles[1][1].isValid());
        assertFalse(tiles[0][1].isValid());
    }

    @Test
    void testCheckIntegrityWithoutComponent() {
        tiles[1][1].checkIntegrity(tiles);
        assertTrue(tiles[1][1].isValid());
    }

    @Test
    void testCopy() {
        BuildingTile newTile = (BuildingTile) tiles[1][1].copy();
        assertAll(
                () -> assertNotSame(tiles[1][1], newTile),
                () -> assertEquals(tiles[1][1].getRow(), newTile.getRow()),
                () -> assertEquals(tiles[1][1].getColumn(), newTile.getColumn()),
                () -> assertFalse(newTile.isPlaceable())
        );
    }
}