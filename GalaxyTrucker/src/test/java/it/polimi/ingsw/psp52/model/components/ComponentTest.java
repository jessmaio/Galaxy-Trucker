package it.polimi.ingsw.psp52.model.components;

import it.polimi.ingsw.psp52.model.Direction;
import it.polimi.ingsw.psp52.model.Tile;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.ComponentVisitor;
import it.polimi.ingsw.psp52.model.BuildingTile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;

import static org.junit.jupiter.api.Assertions.*;

class ComponentTest {

    private Component component;

    private static class TestableComponent extends Component {
        public TestableComponent(String name, EnumMap<Direction, Connector> connectors) {
            super(name, "T", connectors);
        }

        public TestableComponent(Component other) {
            super(other); // <--- AGGIUNGI QUESTO
        }


        @Override
        public Component copy() {
            return new TestableComponent(getName(), getConnectors());
        }

        @Override
        public boolean testType(ComponentVisitor visitor) {
            return false;
        }

    }

    @BeforeEach
    void setup() {
        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.RIGHT, new Connector(ConnectorType.SINGLE));
        connectors.put(Direction.LEFT, new Connector(ConnectorType.NONE));
        connectors.put(Direction.UP, new Connector(ConnectorType.DOUBLE));
        connectors.put(Direction.DOWN, new Connector(ConnectorType.UNIVERSAL));
        connectors.get(Direction.RIGHT).setExposed(false);

        component = new TestableComponent("C", connectors);
    }

    @Test
    void testDiscover() {
        assertFalse(component.isDiscovered());
        component.discover();
        assertTrue(component.isDiscovered());
    }

    @Test
    void testConnect() {
        component.connect(2, 3);
        assertTrue(component.isConnected());
        assertEquals(2, component.getRow());
        assertEquals(3, component.getColumn());
    }

    @Test
    void testRotateLeft() {
        component.rotate(Direction.LEFT);
        assertEquals(Direction.LEFT, component.getOrientation());

        Connector up = component.getConnectors().get(Direction.UP);
        assertEquals(ConnectorType.SINGLE, up.getType()); // era RIGHT

        Connector right = component.getConnectors().get(Direction.RIGHT);
        assertEquals(ConnectorType.UNIVERSAL, right.getType()); // era DOWN

        Connector down = component.getConnectors().get(Direction.DOWN);
        assertEquals(ConnectorType.NONE, down.getType()); // era LEFT

        Connector left = component.getConnectors().get(Direction.LEFT);
        assertEquals(ConnectorType.DOUBLE, left.getType()); // era UP
    }

    @Test
    void testRotateRight() {
        component.rotate(Direction.RIGHT);
        assertEquals(Direction.RIGHT, component.getOrientation());

        Connector up = component.getConnectors().get(Direction.UP);
        assertEquals(ConnectorType.NONE, up.getType()); // era LEFT

        Connector right = component.getConnectors().get(Direction.RIGHT);
        assertEquals(ConnectorType.DOUBLE, right.getType()); // era UP

        Connector down = component.getConnectors().get(Direction.DOWN);
        assertEquals(ConnectorType.SINGLE, down.getType()); // era RIGHT

        Connector left = component.getConnectors().get(Direction.LEFT);
        assertEquals(ConnectorType.UNIVERSAL, left.getType()); // era DOWN
    }

    @Test
    void testIsConnectedToLeft() {
        component.connect(2, 3);

        EnumMap<Direction, Connector> connectors2 = new EnumMap<>(Direction.class);
        connectors2.put(Direction.LEFT, new Connector(ConnectorType.UNIVERSAL));
        connectors2.put(Direction.RIGHT, new Connector(ConnectorType.SINGLE));
        connectors2.put(Direction.UP, new Connector(ConnectorType.NONE));
        connectors2.put(Direction.DOWN, new Connector(ConnectorType.NONE));
        connectors2.get(Direction.LEFT).setExposed(false);

        Component rightNeighbor = new TestableComponent("Right", connectors2);
        rightNeighbor.connect(2, 4);

        assertTrue(component.isConnectedTo(rightNeighbor));
    }

    @Test
    void testIsConnectedToUp() {
        component.connect(2, 3);

        EnumMap<Direction, Connector> connectors2 = new EnumMap<>(Direction.class);
        connectors2.put(Direction.LEFT, new Connector(ConnectorType.NONE));
        connectors2.put(Direction.RIGHT, new Connector(ConnectorType.NONE));
        connectors2.put(Direction.UP, new Connector(ConnectorType.SINGLE));
        connectors2.put(Direction.DOWN, new Connector(ConnectorType.SINGLE));
        connectors2.get(Direction.DOWN).setExposed(false);

        Component upperNeighbor = new TestableComponent("Up", connectors2);
        upperNeighbor.connect(1, 3);

        assertFalse(component.isConnectedTo(upperNeighbor));
    }

    @Test
    void testCheckGeneralConstraintsValidConnection() {
        component.connect(2, 3);

        EnumMap<Direction, Connector> connectorsB = new EnumMap<>(Direction.class);
        connectorsB.put(Direction.LEFT, new Connector(ConnectorType.UNIVERSAL));
        connectorsB.put(Direction.RIGHT, new Connector(ConnectorType.NONE));
        connectorsB.put(Direction.UP, new Connector(ConnectorType.NONE));
        connectorsB.put(Direction.DOWN, new Connector(ConnectorType.NONE));
        for (Direction direction : Direction.values()) {
            if (direction != Direction.LEFT) {
                connectorsB.get(direction).setExposed(false);
            }
        }

        Component neighbor = new TestableComponent("Neighbor", connectorsB);
        neighbor.connect(2, 4);

        Tile[][] tiles = createTileGridWithComponents(component, 2, 3, neighbor, 2, 4);
        component.checkGeneralConstraints(tiles);

        assertAll(
                () -> assertTrue(tiles[2][3].isValid()),
                () -> assertTrue(tiles[2][4].isValid())
        );
    }

    @Test
    void testCheckGeneralConstraintsInvalidConnection() {
        component.connect(2, 3);

        EnumMap<Direction, Connector> connectorsB = new EnumMap<>(Direction.class);
        connectorsB.put(Direction.LEFT, new Connector(ConnectorType.DOUBLE)); // incompatibile
        connectorsB.put(Direction.RIGHT, new Connector(ConnectorType.NONE));
        connectorsB.put(Direction.UP, new Connector(ConnectorType.NONE));
        connectorsB.put(Direction.DOWN, new Connector(ConnectorType.NONE));
        for (Direction direction : Direction.values()) {
            if (direction != Direction.LEFT) {
                connectorsB.get(direction).setExposed(false);
            }
        }

        Component neighbor = new TestableComponent("Neighbor", connectorsB);
        neighbor.connect(2, 4);

        Tile[][] tiles = createTileGridWithComponents(component, 2, 3, neighbor, 2, 4);
        component.checkGeneralConstraints(tiles);

        assertAll(
                () -> assertFalse(tiles[2][3].isValid()),
                () -> assertFalse(tiles[2][4].isValid())
        );
    }


    @Test
    void testCheckIntegrityValidConnection() {
        component.connect(2, 3);

        EnumMap<Direction, Connector> connectorsB = new EnumMap<>(Direction.class);
        connectorsB.put(Direction.LEFT, new Connector(ConnectorType.UNIVERSAL));
        connectorsB.put(Direction.RIGHT, new Connector(ConnectorType.NONE));
        connectorsB.put(Direction.UP, new Connector(ConnectorType.NONE));
        connectorsB.put(Direction.DOWN, new Connector(ConnectorType.NONE));
        for (Direction direction : Direction.values()) {
            if (direction != Direction.LEFT) {
                connectorsB.get(direction).setExposed(false);
            }
        }

        Component neighbor = new TestableComponent("Neighbor", connectorsB);
        neighbor.connect(2, 4);

        Tile[][] tiles = createTileGridWithComponents(component, 2, 3, neighbor, 2, 4);
        component.checkIntegrity(tiles);

        assertAll(
                () -> assertTrue(tiles[2][3].isValid()),
                () -> assertTrue(tiles[2][4].isValid())
        );
    }

    @Test
    void testCheckIntegrityInvalidConnection() {
        component.connect(2, 3);

        EnumMap<Direction, Connector> connectorsB = new EnumMap<>(Direction.class);
        connectorsB.put(Direction.LEFT, new Connector(ConnectorType.DOUBLE));
        connectorsB.put(Direction.RIGHT, new Connector(ConnectorType.NONE));
        connectorsB.put(Direction.UP, new Connector(ConnectorType.NONE));
        connectorsB.put(Direction.DOWN, new Connector(ConnectorType.NONE));
        for (Direction direction : Direction.values()) {
            if (direction != Direction.LEFT) {
                connectorsB.get(direction).setExposed(false);
            }
        }

        Component neighbor = new TestableComponent("Neighbor", connectorsB);
        neighbor.connect(2, 4);

        Tile[][] tiles = createTileGridWithComponents(component, 2, 3, neighbor, 2, 4);
        component.checkIntegrity(tiles);

        assertAll(
                () -> assertFalse(tiles[2][3].isValid()),
                () -> assertFalse(tiles[2][4].isValid())
        );
    }

    @Test
    void testGetNeighborComponentTrue() {
        component.connect(2, 2);

        Component up = new TestableComponent("Up", new EnumMap<>(Direction.class));
        up.connect(1, 2);

        Component down = new TestableComponent("Down", new EnumMap<>(Direction.class));
        down.connect(3, 2);

        Component left = new TestableComponent("Left", new EnumMap<>(Direction.class));
        left.connect(2, 1);

        Component right = new TestableComponent("Right", new EnumMap<>(Direction.class));
        right.connect(2, 3);


        Tile[][] tiles = createTileGridWithComponents(component, 2, 2, up, 1, 2);
        (tiles[3][2]).addComponent(tiles, down, true);
        (tiles[2][1]).addComponent(tiles, left, true);
        (tiles[2][3]).addComponent(tiles, right, true);

        assertEquals(up, component.getNeighborComponent(tiles, Direction.UP));
        assertEquals(down, component.getNeighborComponent(tiles, Direction.DOWN));
        assertEquals(left, component.getNeighborComponent(tiles, Direction.LEFT));
        assertEquals(right, component.getNeighborComponent(tiles, Direction.RIGHT));
    }


    @Test
    void testGetNeighborComponent_False() {
        component.connect(0, 0); // angolo in alto a sinistra

        // Solo il componente principale, nessun vicino
        Tile[][] tiles = createTileGridWithComponents(component, 0, 0, component, 0, 0);

        //bordi esterni
        assertNull(component.getNeighborComponent(tiles, Direction.UP));
        assertNull(component.getNeighborComponent(tiles, Direction.LEFT));

        //caselle vuote
        assertNull(component.getNeighborComponent(tiles, Direction.DOWN));
        assertNull(component.getNeighborComponent(tiles, Direction.RIGHT));
    }


    // Metodo per la matrice
    private Tile[][] createTileGridWithComponents(Component a, int rowA, int colA,
                                                  Component b, int rowB, int colB) {
        Tile[][] tiles = new Tile[5][5];
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                tiles[i][j] = new BuildingTile(i, j);
            }
        }
        tiles[rowA][colA].addComponent(tiles, a, true);
        tiles[rowB][colB].addComponent(tiles, b, true);
        return tiles;
    }



    @Test
    void testCheckGeneralConstraints_NullTiles() {
        assertDoesNotThrow(() -> component.checkGeneralConstraints(null));
    }

    @Test
    void testCheckGeneralConstraints_EmptyTiles() {
        Tile[][] tiles = new Tile[0][0];
        assertDoesNotThrow(() -> component.checkGeneralConstraints(tiles));
    }

    @Test
    void testCheckSpecificConstraints() {
        Tile[][] tiles = new Tile[1][1];
        tiles[0][0] = new BuildingTile(0, 0);
        tiles[0][0].addComponent(tiles, component, true);
        component.checkSpecificConstraints(tiles);
        assertTrue(tiles[0][0].isValid());
    }

    @Test
    void testIsConnectedTo_Null() {
        assertFalse(component.isConnectedTo(null));
    }

    @Test
    void testCopy() {
        EnumMap<Direction, Connector> incompleteConnectors = new EnumMap<>(Direction.class);
        incompleteConnectors.put(Direction.UP, new Connector(ConnectorType.SINGLE));
        incompleteConnectors.put(Direction.RIGHT, null); // forza ramo else

        Component partial = new TestableComponent("Partial", incompleteConnectors);
        Component copied = new TestableComponent(partial); // ora funziona

        // Verifica
        assertEquals(ConnectorType.NONE, copied.getConnectors().get(Direction.RIGHT).getType());
        assertEquals(ConnectorType.SINGLE, copied.getConnectors().get(Direction.UP).getType());
    }




}
