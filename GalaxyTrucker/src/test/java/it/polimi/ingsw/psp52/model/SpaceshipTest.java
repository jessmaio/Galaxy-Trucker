package it.polimi.ingsw.psp52.model;

import it.polimi.ingsw.psp52.controller.PlayerController;
import it.polimi.ingsw.psp52.model.components.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class SpaceshipTest {
    private Tile[][] tiles;
    private Spaceship spaceship;
    private Player player;

    @BeforeEach
    void setUp() {
        tiles = new Tile[5][7];
        for (int i = 0; i < tiles.length; i++) {
            for (int j = 0; j < tiles[i].length; j++) {
                tiles[i][j] = new EmptyTile(i, j);
                if (i == 0 && j == 3) {
                    tiles[i][j] = new BuildingTile(i, j);
                }
                else if (i == 1 && j >= 2 && j <= 4) {
                    tiles[i][j] = new BuildingTile(i, j);
                }
                else if (i >= 2 && j >= 1 && j <= 5 && (i != 4 || j != 3)) {
                    tiles[i][j] = new BuildingTile(i, j);
                }
            }
        }
        spaceship = new Spaceship(5, 4, tiles, "");
        player = new Player(new User(0, "TestUser", "TestPassword"), PlayerColor.RED);
        player.setSpaceship(spaceship);
        player.bindController(new PlayerController(player));
    }

    void testTilesCopy(Tile[][] original, Tile[][] copy) {
        assertNotNull(original);
        assertNotNull(copy);
        assertNotSame(original, copy);
        for (int i = 0; i < original.length; i++) {
            for (int j = 0; j < original[i].length; j++) {
                int row = i;
                int col = j;
                assertAll(
                        () -> assertNotSame(original[row][col], copy[row][col]),
                        () -> assertEquals(original[row][col].getRow(), copy[row][col].getRow()),
                        () -> assertEquals(original[row][col].getColumn(), copy[row][col].getColumn()),
                        () -> assertEquals(original[row][col].getComponent(), copy[row][col].getComponent()),
                        () -> assertEquals(original[row][col].isPlaceable(), copy[row][col].isPlaceable())
                );
            }
        }
    }

    @Test
    void testCorrectInit() {
        assertAll(
                () -> assertEquals(5, spaceship.getStartingRow()),
                () -> assertEquals(4, spaceship.getStartingCol()),
                () -> assertEquals("", spaceship.getIcon()),
                () -> testTilesCopy(tiles, spaceship.getTiles())
        );
    }

    @Test
    void testCopySpaceship() {
        Spaceship copy = new Spaceship(spaceship.getStartingRow(), spaceship.getStartingCol(), spaceship.getTiles(), spaceship.getIcon());
        assertAll(
                () -> assertNotSame(spaceship, copy),
                () -> assertEquals(spaceship.getStartingRow(), copy.getStartingRow()),
                () -> assertEquals(spaceship.getStartingCol(), copy.getStartingCol()),
                () -> assertEquals(spaceship.getIcon(), copy.getIcon()),
                () -> testTilesCopy(spaceship.getTiles(), copy.getTiles())
        );
    }

    @Test
    void testCheckIntegrity() {
        Connector noneConnector = new Connector(ConnectorType.NONE);
        Connector singleConnector = new Connector(ConnectorType.SINGLE);
        Connector doubleConnector = new Connector(ConnectorType.DOUBLE);
        Connector universalConnector = new Connector(ConnectorType.UNIVERSAL);

        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, noneConnector);
        connectors.put(Direction.DOWN, noneConnector);
        connectors.put(Direction.LEFT, singleConnector);
        connectors.put(Direction.RIGHT, doubleConnector);
        spaceship.getTiles()[1][2].addComponent(spaceship.getTiles(), new Cannon("", Direction.UP, connectors, new EnumMap<>(Direction.class), 1), true);
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, singleConnector);
        connectors.put(Direction.DOWN, singleConnector);
        connectors.put(Direction.LEFT, doubleConnector);
        connectors.put(Direction.RIGHT, doubleConnector);
        spaceship.getTiles()[1][3].addComponent(spaceship.getTiles(), new Cabin("", Direction.UP, connectors, "Standard", 2), true);
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, noneConnector);
        connectors.put(Direction.DOWN, singleConnector);
        connectors.put(Direction.LEFT, noneConnector);
        connectors.put(Direction.RIGHT, noneConnector);
        spaceship.getTiles()[1][4].addComponent(spaceship.getTiles(), new Cannon("", Direction.UP, connectors, new EnumMap<>(Direction.class), 1), true);
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, noneConnector);
        connectors.put(Direction.DOWN, noneConnector);
        connectors.put(Direction.LEFT, noneConnector);
        connectors.put(Direction.RIGHT, doubleConnector);
        spaceship.getTiles()[2][1].addComponent(spaceship.getTiles(), new Engine("", Direction.LEFT, connectors, 2, 1), true);
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, noneConnector);
        connectors.put(Direction.DOWN, noneConnector);
        connectors.put(Direction.LEFT, universalConnector);
        connectors.put(Direction.RIGHT, singleConnector);
        spaceship.getTiles()[2][2].addComponent(spaceship.getTiles(), new Cabin("", Direction.UP, connectors, "Standard", 2), true);
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, universalConnector);
        connectors.put(Direction.DOWN, universalConnector);
        connectors.put(Direction.LEFT, universalConnector);
        connectors.put(Direction.RIGHT, universalConnector);
        spaceship.getTiles()[2][3].addComponent(spaceship.getTiles(), new Cabin("", Direction.UP, connectors, "Central", 2), true);
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, singleConnector);
        connectors.put(Direction.DOWN, singleConnector);
        connectors.put(Direction.LEFT, doubleConnector);
        connectors.put(Direction.RIGHT, doubleConnector);
        Set<Direction> shieldedDirections = new HashSet<>();
        shieldedDirections.add(Direction.LEFT);
        shieldedDirections.add(Direction.DOWN);
        spaceship.getTiles()[2][4].addComponent(spaceship.getTiles(), new Shield("", Direction.UP, connectors, shieldedDirections, 1), true);
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, noneConnector);
        connectors.put(Direction.DOWN, noneConnector);
        connectors.put(Direction.LEFT, universalConnector);
        connectors.put(Direction.RIGHT, noneConnector);
        spaceship.getTiles()[2][5].addComponent(spaceship.getTiles(), new Engine("", Direction.DOWN, connectors, 1, 0), true);
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, noneConnector);
        connectors.put(Direction.DOWN, noneConnector);
        connectors.put(Direction.LEFT, noneConnector);
        connectors.put(Direction.RIGHT, singleConnector);
        spaceship.getTiles()[3][2].addComponent(spaceship.getTiles(), new Cannon("", Direction.UP, connectors, new EnumMap<>(Direction.class), 0), true);
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, noneConnector);
        connectors.put(Direction.DOWN, noneConnector);
        connectors.put(Direction.LEFT, universalConnector);
        connectors.put(Direction.RIGHT, universalConnector);
        spaceship.getTiles()[3][3].addComponent(spaceship.getTiles(), new CargoHold("", Direction.UP, connectors, "Special", 1), true);
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, universalConnector);
        connectors.put(Direction.DOWN, doubleConnector);
        connectors.put(Direction.LEFT, universalConnector);
        connectors.put(Direction.RIGHT, singleConnector);
        spaceship.getTiles()[3][4].addComponent(spaceship.getTiles(), new SewerPipes("", Direction.UP, connectors), true);
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, noneConnector);
        connectors.put(Direction.DOWN, noneConnector);
        connectors.put(Direction.LEFT, singleConnector);
        connectors.put(Direction.RIGHT, noneConnector);
        spaceship.getTiles()[3][5].addComponent(spaceship.getTiles(), new Cannon("", Direction.RIGHT, connectors, new EnumMap<>(Direction.class), 0), true);

        assertFalse(spaceship.checkIntegrity());
        List<Tile> invalidTiles = List.of(
                spaceship.getTiles()[1][3],
                spaceship.getTiles()[1][4],
                spaceship.getTiles()[2][1],
                spaceship.getTiles()[2][2],
                spaceship.getTiles()[2][3],
                spaceship.getTiles()[2][5],
                spaceship.getTiles()[3][2],
                spaceship.getTiles()[3][3],
                spaceship.getTiles()[3][5]
        );
        for (Tile[] tilesRow : spaceship.getTiles()) {
            for (Tile tile : tilesRow) {
                if (invalidTiles.contains(tile)) {
                    assertFalse(tile.isValid());
                }
                else {
                    assertTrue(tile.isValid());
                }
            }
        }
    }

    @Test
    void testGetSpaceshipPieces() {
        Connector noneConnector = new Connector(ConnectorType.NONE);
        Connector singleConnector = new Connector(ConnectorType.SINGLE);
        Connector doubleConnector = new Connector(ConnectorType.DOUBLE);
        Connector universalConnector = new Connector(ConnectorType.UNIVERSAL);

        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, noneConnector);
        connectors.put(Direction.DOWN, noneConnector);
        connectors.put(Direction.LEFT, singleConnector);
        connectors.put(Direction.RIGHT, doubleConnector);
        spaceship.getTiles()[1][2].addComponent(spaceship.getTiles(), new Cannon("", Direction.UP, connectors, new EnumMap<>(Direction.class), 1), true);
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, singleConnector);
        connectors.put(Direction.DOWN, singleConnector);
        connectors.put(Direction.LEFT, doubleConnector);
        connectors.put(Direction.RIGHT, doubleConnector);
        spaceship.getTiles()[1][3].addComponent(spaceship.getTiles(), new Cabin("", Direction.UP, connectors, "Standard", 2), true);
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, noneConnector);
        connectors.put(Direction.DOWN, singleConnector);
        connectors.put(Direction.LEFT, noneConnector);
        connectors.put(Direction.RIGHT, noneConnector);
        spaceship.getTiles()[1][4].addComponent(spaceship.getTiles(), new Cannon("", Direction.UP, connectors, new EnumMap<>(Direction.class), 1), true);
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, noneConnector);
        connectors.put(Direction.DOWN, noneConnector);
        connectors.put(Direction.LEFT, noneConnector);
        connectors.put(Direction.RIGHT, doubleConnector);
        spaceship.getTiles()[2][1].addComponent(spaceship.getTiles(), new Engine("", Direction.LEFT, connectors, 2, 1), true);
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, noneConnector);
        connectors.put(Direction.DOWN, noneConnector);
        connectors.put(Direction.LEFT, universalConnector);
        connectors.put(Direction.RIGHT, singleConnector);
        spaceship.getTiles()[2][2].addComponent(spaceship.getTiles(), new Cabin("", Direction.UP, connectors, "Standard", 2), true);
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, universalConnector);
        connectors.put(Direction.DOWN, universalConnector);
        connectors.put(Direction.LEFT, universalConnector);
        connectors.put(Direction.RIGHT, universalConnector);
        spaceship.getTiles()[2][3].addComponent(spaceship.getTiles(), new Cabin("", Direction.UP, connectors, "Central", 2), true);
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, singleConnector);
        connectors.put(Direction.DOWN, singleConnector);
        connectors.put(Direction.LEFT, doubleConnector);
        connectors.put(Direction.RIGHT, doubleConnector);
        Set<Direction> shieldedDirections = new HashSet<>();
        shieldedDirections.add(Direction.LEFT);
        shieldedDirections.add(Direction.DOWN);
        spaceship.getTiles()[2][4].addComponent(spaceship.getTiles(), new Shield("", Direction.UP, connectors, shieldedDirections, 1), true);
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, noneConnector);
        connectors.put(Direction.DOWN, noneConnector);
        connectors.put(Direction.LEFT, universalConnector);
        connectors.put(Direction.RIGHT, noneConnector);
        spaceship.getTiles()[2][5].addComponent(spaceship.getTiles(), new Engine("", Direction.DOWN, connectors, 1, 0), true);
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, singleConnector);
        connectors.put(Direction.DOWN, singleConnector);
        connectors.put(Direction.LEFT, noneConnector);
        connectors.put(Direction.RIGHT, noneConnector);
        spaceship.getTiles()[3][1].addComponent(spaceship.getTiles(), new CargoHold("", Direction.UP, connectors, "Standard", 3), true);
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, noneConnector);
        connectors.put(Direction.DOWN, noneConnector);
        connectors.put(Direction.LEFT, noneConnector);
        connectors.put(Direction.RIGHT, singleConnector);
        spaceship.getTiles()[3][2].addComponent(spaceship.getTiles(), new Cannon("", Direction.UP, connectors, new EnumMap<>(Direction.class), 0), true);
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, noneConnector);
        connectors.put(Direction.DOWN, noneConnector);
        connectors.put(Direction.LEFT, universalConnector);
        connectors.put(Direction.RIGHT, universalConnector);
        spaceship.getTiles()[3][3].addComponent(spaceship.getTiles(), new CargoHold("", Direction.UP, connectors, "Special", 1), true);
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, universalConnector);
        connectors.put(Direction.DOWN, doubleConnector);
        connectors.put(Direction.LEFT, universalConnector);
        connectors.put(Direction.RIGHT, singleConnector);
        spaceship.getTiles()[3][4].addComponent(spaceship.getTiles(), new SewerPipes("", Direction.UP, connectors), true);
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, noneConnector);
        connectors.put(Direction.DOWN, noneConnector);
        connectors.put(Direction.LEFT, singleConnector);
        connectors.put(Direction.RIGHT, noneConnector);
        spaceship.getTiles()[3][5].addComponent(spaceship.getTiles(), new Cannon("", Direction.RIGHT, connectors, new EnumMap<>(Direction.class), 0), true);
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, singleConnector);
        connectors.put(Direction.DOWN, noneConnector);
        connectors.put(Direction.LEFT, noneConnector);
        connectors.put(Direction.RIGHT, singleConnector);
        spaceship.getTiles()[4][1].addComponent(spaceship.getTiles(), new Engine("", Direction.DOWN, connectors, 1, 0), true);
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, noneConnector);
        connectors.put(Direction.DOWN, noneConnector);
        connectors.put(Direction.LEFT, universalConnector);
        connectors.put(Direction.RIGHT, noneConnector);
        spaceship.getTiles()[4][2].addComponent(spaceship.getTiles(), new Cabin("", Direction.DOWN, connectors, "Standard", 1), true);
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, singleConnector);
        connectors.put(Direction.DOWN, noneConnector);
        connectors.put(Direction.LEFT, noneConnector);
        connectors.put(Direction.RIGHT, doubleConnector);
        spaceship.getTiles()[4][4].addComponent(spaceship.getTiles(), new Engine("", Direction.DOWN, connectors, 2, 1), true);
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, noneConnector);
        connectors.put(Direction.DOWN, noneConnector);
        connectors.put(Direction.LEFT, universalConnector);
        connectors.put(Direction.RIGHT, noneConnector);
        spaceship.getTiles()[4][5].addComponent(spaceship.getTiles(), new BatteryUnit("", Direction.UP, connectors, 2), true);

        List<Spaceship> spaceshipPieces = spaceship.getSpaceshipPieces(player, false);
        List<List<Component>> spaceshipComponentsExpected = List.of(
                List.of(
                        spaceship.getTiles()[1][2].getComponent(),
                        spaceship.getTiles()[1][3].getComponent(),
                        spaceship.getTiles()[1][4].getComponent(),
                        spaceship.getTiles()[2][1].getComponent(),
                        spaceship.getTiles()[2][2].getComponent(),
                        spaceship.getTiles()[2][3].getComponent(),
                        spaceship.getTiles()[2][4].getComponent(),
                        spaceship.getTiles()[2][5].getComponent(),
                        spaceship.getTiles()[3][2].getComponent(),
                        spaceship.getTiles()[3][3].getComponent(),
                        spaceship.getTiles()[3][4].getComponent(),
                        spaceship.getTiles()[3][5].getComponent()
                ),
                List.of(
                        spaceship.getTiles()[3][1].getComponent(),
                        spaceship.getTiles()[4][1].getComponent(),
                        spaceship.getTiles()[4][2].getComponent()
                )
        );
        for (int i = 0; i < spaceshipPieces.size(); i++) {
            Spaceship spaceshipPiece = spaceshipPieces.get(i);
            List<Component> spaceshipComponents = Arrays.stream(spaceshipPiece.getTiles())
                    .flatMap(Arrays::stream)
                    .map(Tile::getComponent)
                    .filter(Objects::nonNull)
                    .toList();
            assertTrue(spaceshipComponentsExpected.get(i).containsAll(spaceshipComponents));
        }
    }
}