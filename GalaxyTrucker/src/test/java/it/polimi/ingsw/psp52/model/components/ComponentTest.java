package it.polimi.ingsw.psp52.model.components;

import it.polimi.ingsw.psp52.model.Direction;
import it.polimi.ingsw.psp52.model.Tile;
import it.polimi.ingsw.psp52.controller.visitors.ComponentVisitor;
import it.polimi.ingsw.psp52.model.BuildingTile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;

import static org.junit.jupiter.api.Assertions.*;

class ComponentTest {

    private Component component;

    private static class TestableComponent extends Component {
        public TestableComponent(String name, Direction orientation, EnumMap<Direction, Connector> connectors) {
            super(name, "T", orientation, connectors);
        }

        @Override
        public boolean testType(ComponentVisitor visitor) {
            return false;
        }

    }

    @BeforeEach
    void setup() {
        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.RIGHT, new Connector(ConnectorType.SINGLE, false));
        connectors.put(Direction.LEFT, new Connector(ConnectorType.NONE, true));
        connectors.put(Direction.UP, new Connector(ConnectorType.DOUBLE, true));
        connectors.put(Direction.DOWN, new Connector(ConnectorType.UNIVERSAL, true));

        component = new TestableComponent("C", Direction.UP, connectors);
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
        connectors2.put(Direction.LEFT, new Connector(ConnectorType.UNIVERSAL, false));
        connectors2.put(Direction.RIGHT, new Connector(ConnectorType.SINGLE, true));
        connectors2.put(Direction.UP, new Connector(ConnectorType.NONE, true));
        connectors2.put(Direction.DOWN, new Connector(ConnectorType.NONE, true));

        Component rightNeighbor = new TestableComponent("Right", Direction.UP, connectors2);
        rightNeighbor.connect(2, 4);

        assertTrue(component.isConnectedTo(rightNeighbor));
    }

    @Test
    void testIsConnectedToUp() {
        component.connect(2, 3);

        EnumMap<Direction, Connector> connectors2 = new EnumMap<>(Direction.class);
        connectors2.put(Direction.LEFT, new Connector(ConnectorType.NONE, true));
        connectors2.put(Direction.RIGHT, new Connector(ConnectorType.NONE, true));
        connectors2.put(Direction.UP, new Connector(ConnectorType.SINGLE, true));
        connectors2.put(Direction.DOWN, new Connector(ConnectorType.SINGLE, false));

        Component upperNeighbor = new TestableComponent("Up", Direction.UP, connectors2);
        upperNeighbor.connect(1, 3);

        assertFalse(component.isConnectedTo(upperNeighbor));
    }

    @Test
    void testCheckGeneralConstraintsValidConnection() {
        component.connect(2, 3);

        EnumMap<Direction, Connector> connectorsB = new EnumMap<>(Direction.class);
        connectorsB.put(Direction.LEFT, new Connector(ConnectorType.UNIVERSAL, true));
        connectorsB.put(Direction.RIGHT, new Connector(ConnectorType.NONE, false));
        connectorsB.put(Direction.UP, new Connector(ConnectorType.NONE, false));
        connectorsB.put(Direction.DOWN, new Connector(ConnectorType.NONE, false));

        Component neighbor = new TestableComponent("Neighbor", Direction.UP, connectorsB);
        neighbor.connect(2, 4);

        Tile[][] tiles = createTileGridWithComponents(component, 2, 3, neighbor, 2, 4);

        assertTrue(component.checkGeneralConstraints(tiles));
    }

    @Test
    void testCheckGeneralConstraintsInvalidConnection() {
        component.connect(2, 3);

        EnumMap<Direction, Connector> connectorsB = new EnumMap<>(Direction.class);
        connectorsB.put(Direction.LEFT, new Connector(ConnectorType.DOUBLE, true)); // incompatibile
        connectorsB.put(Direction.RIGHT, new Connector(ConnectorType.NONE, false));
        connectorsB.put(Direction.UP, new Connector(ConnectorType.NONE, false));
        connectorsB.put(Direction.DOWN, new Connector(ConnectorType.NONE, false));

        Component neighbor = new TestableComponent("Neighbor", Direction.UP, connectorsB);
        neighbor.connect(2, 4);

        Tile[][] tiles = createTileGridWithComponents(component, 2, 3, neighbor, 2, 4);

        assertFalse(component.checkGeneralConstraints(tiles));
    }


    @Test
    void testCheckIntegrityValidConnection() {
        component.connect(2, 3);

        EnumMap<Direction, Connector> connectorsB = new EnumMap<>(Direction.class);
        connectorsB.put(Direction.LEFT, new Connector(ConnectorType.UNIVERSAL, true));
        connectorsB.put(Direction.RIGHT, new Connector(ConnectorType.NONE, false));
        connectorsB.put(Direction.UP, new Connector(ConnectorType.NONE, false));
        connectorsB.put(Direction.DOWN, new Connector(ConnectorType.NONE, false));

        Component neighbor = new TestableComponent("Neighbor", Direction.UP, connectorsB);
        neighbor.connect(2, 4);

        Tile[][] tiles = createTileGridWithComponents(component, 2, 3, neighbor, 2, 4);

        assertTrue(component.checkIntegrity(tiles));
    }

    @Test
    void testCheckIntegrityInvalidConnection() {
        component.connect(2, 3);

        EnumMap<Direction, Connector> connectorsB = new EnumMap<>(Direction.class);
        connectorsB.put(Direction.LEFT, new Connector(ConnectorType.DOUBLE, true));
        connectorsB.put(Direction.RIGHT, new Connector(ConnectorType.NONE, false));
        connectorsB.put(Direction.UP, new Connector(ConnectorType.NONE, false));
        connectorsB.put(Direction.DOWN, new Connector(ConnectorType.NONE, false));

        Component neighbor = new TestableComponent("Neighbor", Direction.UP, connectorsB);
        neighbor.connect(2, 4);

        Tile[][] tiles = createTileGridWithComponents(component, 2, 3, neighbor, 2, 4);

        assertFalse(component.checkIntegrity(tiles));
    }

    @Test
    void testGetNeighborComponentTrue() {
        component.connect(2, 2);

        Component up = new TestableComponent("Up", Direction.UP, new EnumMap<>(Direction.class));
        up.connect(1, 2);

        Component down = new TestableComponent("Down", Direction.UP, new EnumMap<>(Direction.class));
        down.connect(3, 2);

        Component left = new TestableComponent("Left", Direction.UP, new EnumMap<>(Direction.class));
        left.connect(2, 1);

        Component right = new TestableComponent("Right", Direction.UP, new EnumMap<>(Direction.class));
        right.connect(2, 3);


        Tile[][] tiles = createTileGridWithComponents(component, 2, 2, up, 1, 2);
        ((BuildingTile) tiles[3][2]).addComponent(tiles, down, true);
        ((BuildingTile) tiles[2][1]).addComponent(tiles, left, true);
        ((BuildingTile) tiles[2][3]).addComponent(tiles, right, true);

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
        ((BuildingTile) tiles[rowA][colA]).addComponent(tiles, a, true);
        ((BuildingTile) tiles[rowB][colB]).addComponent(tiles, b, true);
        return tiles;
    }



    @Test
    void testCheckGeneralConstraints_NullTiles() {
        assertTrue(component.checkGeneralConstraints(null));
    }

    @Test
    void testCheckGeneralConstraints_EmptyTiles() {
        Tile[][] tiles = new Tile[0][0];
        assertTrue(component.checkGeneralConstraints(tiles));
    }

    @Test
    void testCheckSpecificConstraints() {
        assertTrue(component.checkSpecificConstraints(new Tile[1][1]));
    }

    @Test
    void testIsConnectedTo_Null() {
        assertFalse(component.isConnectedTo(null));
    }


}
