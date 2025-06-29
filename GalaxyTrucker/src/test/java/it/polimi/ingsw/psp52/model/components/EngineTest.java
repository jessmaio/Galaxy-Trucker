package it.polimi.ingsw.psp52.model.components;

import it.polimi.ingsw.psp52.controller.spaceshipvisitors.EngineVisitor;
import it.polimi.ingsw.psp52.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;

import static org.junit.jupiter.api.Assertions.*;

class EngineTest {
    Engine engine;
    Engine doubleEngine;

    @BeforeEach
    void setUp() {
        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);

        engine = new Engine("E", connectors, 1, 0);
        doubleEngine = new Engine("E", connectors, 2, 1);
    }

    @Test
    void testGetEnginePower() {
        engine.setActive(true);
        assertEquals(1, engine.getEnginePower());
        doubleEngine.setActive(true);
        assertEquals(2, doubleEngine.getEnginePower());
    }

    @Test
    void testGetEnginePower_WhenActivationFails() {
        assertEquals(1, engine.getEnginePower());
        assertEquals(0, doubleEngine.getEnginePower());
    }

    @Test
    void testGetRequiredCharge() {
        assertEquals(0, engine.getRequiredCharge());
        assertEquals(1, doubleEngine.getRequiredCharge());
    }


    @Test
    void testCheckSpecificConstraints_Valid() { // engine orientato correttamente e nessun componente sotto
        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        Engine engine = new Engine("E", connectors, 2, 1);
        engine.connect(1, 1);

        Tile[][] tiles = createSpaceshipTiles();

        tiles[1][1].addComponent(tiles, engine, true);
        engine.checkSpecificConstraints(tiles);

        assertTrue(tiles[1][1].isValid());
    }

    @Test
    void testCheckSpecificConstraints_Invalid_WrongOrientation() { // engine orientato in modo errato
        Engine engine = new Engine("E", new EnumMap<>(Direction.class), 2, 1);
        engine.rotate(Direction.LEFT);
        Tile[][] tiles = createSpaceshipTiles();
        tiles[1][1].addComponent(tiles, engine, true);
        engine.checkSpecificConstraints(tiles);
        assertFalse(tiles[1][1].isValid());
    }

    @Test
    void testCheckSpecificConstraints_Invalid_ComponentBehind() { // engine orientato correttamente ma con un componente sotto
        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        engine.connect(1, 1);

        Component obstacle = new Engine("Obstacle", connectors, 1, 0);
        obstacle.connect(2, 1);

        Tile[][] tiles = createSpaceshipTiles();

        tiles[1][1].addComponent(tiles, engine, true);
        tiles[2][1].addComponent(tiles, obstacle, true);
        engine.checkSpecificConstraints(tiles);

        assertAll(
                () -> assertFalse(tiles[1][1].isValid()),
                () -> assertFalse(tiles[2][1].isValid())
        );
    }

    @Test
    void testActivate_WithActivationAccepted() {
        doubleEngine.setActive(true);
        assertTrue(doubleEngine.isActive());
    }

    @Test
    void testActivate_NoActivation() {
        assertFalse(doubleEngine.isActive());
    }

    @Test
    void testTestTypeWithEngineVisitor() {
        EngineVisitor visitor = new EngineVisitor();

        assertTrue(engine.testType(visitor));
        assertTrue(doubleEngine.testType(visitor));
    }

    @Test
    void testCopy() {
        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        for (Direction dir : Direction.values()) {
            connectors.put(dir, new Connector(ConnectorType.SINGLE));
        }

        Engine original = new Engine("E", connectors, 3, 0); // always active
        Engine copy = (Engine) original.copy();

        assertNotSame(original, copy);
        assertEquals(original.getRequiredCharge(), copy.getRequiredCharge());
        assertEquals(original.getName(), copy.getName());
        assertEquals(original.getIcon(), copy.getIcon());
        assertEquals(original.getConnectors().keySet(), copy.getConnectors().keySet());

        for (Direction dir : Direction.values()) {
            assertEquals(
                    original.getConnectors().get(dir).getType(),
                    copy.getConnectors().get(dir).getType()
            );
        }
        assertEquals(original.getEnginePower(), copy.getEnginePower());
    }

    private Tile[][] createSpaceshipTiles() {
        Tile[][] tiles = new Tile[3][3];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                tiles[i][j] = new BuildingTile(i, j);
            }
        }
        return tiles;
    }
}

