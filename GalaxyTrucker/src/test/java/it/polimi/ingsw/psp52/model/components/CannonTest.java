package it.polimi.ingsw.psp52.model.components;

import it.polimi.ingsw.psp52.controller.spaceshipvisitors.CannonVisitor;
import it.polimi.ingsw.psp52.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;

import static org.junit.jupiter.api.Assertions.*;

class CannonTest {
    Cannon cannon;
    Cannon doubleCannon;

    @BeforeEach
    void setUp() {
        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);

        cannon = new Cannon("C", connectors, 1f, 0);
        doubleCannon = new Cannon("C", connectors, 2f, 1);
    }

    @Test
    void testActivate() {

    }

    @Test
    void testGetFirepower_WhenActivated() {
        cannon.setActive(true);
        assertEquals(1f, cannon.getFirepower());
        doubleCannon.setActive(true);
        assertEquals(2f, doubleCannon.getFirepower());
    }

    @Test
    void testGetFirepower_WhenNotActive() {
        assertEquals(1f, cannon.getFirepower());
        assertEquals(0f, doubleCannon.getFirepower());
    }

    @Test
    void testGetRequiredCharge() {
        assertEquals(0, cannon.getRequiredCharge());
        assertEquals(1, doubleCannon.getRequiredCharge());
    }

    @Test
    void testCheckSpecificConstraints_Valid() {
        cannon.connect(1, 1);

        Tile[][] tiles = createSpaceshipTiles();

        tiles[1][1].addComponent(tiles, cannon, true); // Nessun componente davanti
        cannon.checkSpecificConstraints(tiles);
        assertTrue(tiles[1][1].isValid());
    }

    @Test
    void testCheckSpecificConstraints_Invalid() {
        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);

        cannon.rotate(Direction.RIGHT);

        Cannon neighbor = new Cannon("C2", connectors, 2f, 1);

        Tile[][] tiles = createSpaceshipTiles();

        tiles[1][1].addComponent(tiles, cannon, true);
        tiles[1][2].addComponent(tiles, neighbor, true); // Componente davanti
        cannon.checkSpecificConstraints(tiles);
        assertAll(
                () -> assertFalse(tiles[1][1].isValid()),
                () -> assertFalse(tiles[1][2].isValid())
        );
    }

    @Test
    void testTestTypeWithCannonVisitor() {
        CannonVisitor visitor = new CannonVisitor();
        assertTrue(cannon.testType(visitor));
        assertTrue(doubleCannon.testType(visitor));
    }


    @Test
    void testCopy() {
        // Setup connettori
        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        for (Direction dir : Direction.values()) {
            connectors.put(dir, new Connector(ConnectorType.SINGLE));
        }

        Cannon original = new Cannon("C", connectors, 1f, 0); // always active
        original.rotate(Direction.UP); // orienta in UP

        Cannon copy = (Cannon) original.copy();
        copy.rotate(Direction.UP); // anche la copia deve avere stessa direzione

        // Verifiche
        assertNotSame(original, copy);
        assertEquals(original.getName(), copy.getName());
        assertEquals(original.getIcon(), copy.getIcon());
        assertEquals(original.getRequiredCharge(), copy.getRequiredCharge());
        assertEquals(original.getFirepower(), copy.getFirepower());

        // Connettori
        assertEquals(original.getConnectors().keySet(), copy.getConnectors().keySet());
        for (Direction dir : Direction.values()) {
            assertEquals(
                    original.getConnectors().get(dir).getType(),
                    copy.getConnectors().get(dir).getType()
            );
        }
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
