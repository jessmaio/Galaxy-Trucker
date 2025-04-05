package it.polimi.ingsw.psp52.model;

import it.polimi.ingsw.psp52.model.components.*;
import it.polimi.ingsw.psp52.model.resources.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;

class PlayerTest {
    private User user;
    private Player player;

    @BeforeEach
    void setUp() {
        user = new User(0, "TestUser", "TestPassword");
        player = new Player(user, PlayerColor.RED);


    }

    Spaceship getMockSpaceship() {
        Tile[][] tiles = new Tile[5][7];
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
        Connector noneConnector = new Connector(ConnectorType.NONE);
        Connector singleConnector = new Connector(ConnectorType.SINGLE);
        Connector doubleConnector = new Connector(ConnectorType.DOUBLE);
        Connector universalConnector = new Connector(ConnectorType.UNIVERSAL);

        Spaceship spaceship = new Spaceship(5, 4, tiles, "");

        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, noneConnector);
        connectors.put(Direction.DOWN, doubleConnector);
        connectors.put(Direction.LEFT, singleConnector);
        connectors.put(Direction.RIGHT, doubleConnector);
        spaceship.getTiles()[1][2].addComponent(spaceship.getTiles(), new BatteryUnit("", Direction.UP, connectors, 3), true);
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, noneConnector);
        connectors.put(Direction.DOWN, singleConnector);
        connectors.put(Direction.LEFT, doubleConnector);
        connectors.put(Direction.RIGHT, noneConnector);
        spaceship.getTiles()[1][3].addComponent(spaceship.getTiles(), new Cannon("", Direction.UP, connectors, new EnumMap<>(Direction.class), 0), true);
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, noneConnector);
        connectors.put(Direction.DOWN, noneConnector);
        connectors.put(Direction.LEFT, noneConnector);
        connectors.put(Direction.RIGHT, universalConnector);
        spaceship.getTiles()[2][1].addComponent(spaceship.getTiles(), new Engine("", Direction.DOWN, connectors, 1, 0), true);
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, doubleConnector);
        connectors.put(Direction.DOWN, doubleConnector);
        connectors.put(Direction.LEFT, singleConnector);
        connectors.put(Direction.RIGHT, singleConnector);
        EnumMap<Direction, Boolean> shieldedDirections = new EnumMap<>(Direction.class);
        shieldedDirections.put(Direction.LEFT, true);
        shieldedDirections.put(Direction.DOWN, true);
        spaceship.getTiles()[2][2].addComponent(spaceship.getTiles(), new Shield("", Direction.UP, connectors, shieldedDirections, 1), true);
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, universalConnector);
        connectors.put(Direction.DOWN, universalConnector);
        connectors.put(Direction.LEFT, universalConnector);
        connectors.put(Direction.RIGHT, universalConnector);
        spaceship.getTiles()[2][3].addComponent(spaceship.getTiles(), new Cabin("", Direction.UP, connectors, "Central", 2), true);
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, noneConnector);
        connectors.put(Direction.DOWN, universalConnector);
        connectors.put(Direction.LEFT, doubleConnector);
        connectors.put(Direction.RIGHT, singleConnector);
        spaceship.getTiles()[2][4].addComponent(spaceship.getTiles(), new Cannon("", Direction.UP, connectors, new EnumMap<>(Direction.class), 0), true);
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, noneConnector);
        connectors.put(Direction.DOWN, singleConnector);
        connectors.put(Direction.LEFT, universalConnector);
        connectors.put(Direction.RIGHT, noneConnector);
        spaceship.getTiles()[2][5].addComponent(spaceship.getTiles(), new Cannon("", Direction.RIGHT, connectors, new EnumMap<>(Direction.class), 0), true);
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, doubleConnector);
        connectors.put(Direction.DOWN, doubleConnector);
        connectors.put(Direction.LEFT, universalConnector);
        connectors.put(Direction.RIGHT, singleConnector);
        spaceship.getTiles()[3][2].addComponent(spaceship.getTiles(), new CargoHold("", Direction.UP, connectors, "Standard", 2), true);
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, doubleConnector);
        connectors.put(Direction.DOWN, doubleConnector);
        connectors.put(Direction.LEFT, universalConnector);
        connectors.put(Direction.RIGHT, doubleConnector);
        spaceship.getTiles()[3][3].addComponent(spaceship.getTiles(), new BatteryUnit("", Direction.UP, connectors, 3), true);
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, singleConnector);
        connectors.put(Direction.DOWN, noneConnector);
        connectors.put(Direction.LEFT, doubleConnector);
        connectors.put(Direction.RIGHT, doubleConnector);
        spaceship.getTiles()[3][4].addComponent(spaceship.getTiles(), new Engine("", Direction.UP, connectors, 1, 0), true);
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, singleConnector);
        connectors.put(Direction.DOWN, noneConnector);
        connectors.put(Direction.LEFT, universalConnector);
        connectors.put(Direction.RIGHT, noneConnector);
        spaceship.getTiles()[3][5].addComponent(spaceship.getTiles(), new Cabin("", Direction.RIGHT, connectors, "Standard", 2), true);
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, noneConnector);
        connectors.put(Direction.DOWN, noneConnector);
        connectors.put(Direction.LEFT, noneConnector);
        connectors.put(Direction.RIGHT, universalConnector);
        spaceship.getTiles()[4][1].addComponent(spaceship.getTiles(), new Cannon("", Direction.DOWN, connectors, new EnumMap<>(Direction.class), 1), true);
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, universalConnector);
        connectors.put(Direction.DOWN, noneConnector);
        connectors.put(Direction.LEFT, doubleConnector);
        connectors.put(Direction.RIGHT, noneConnector);
        spaceship.getTiles()[4][2].addComponent(spaceship.getTiles(), new Engine("", Direction.DOWN, connectors, 2, 1), true);

        return spaceship;
    }

    @Test
    void testCorrectInit() {
        assertAll(
                () -> assertSame(user, player.getUser()),
                () -> assertEquals(PlayerColor.RED, player.getColor()),
                () -> assertFalse(player.hasAbandoned()),
                () -> assertEquals(0, player.getLap()),
                () -> assertEquals(0, player.getPosition()),
                () -> assertEquals(0, player.getCredits()),
                () -> assertFalse(player.isLanded()),
                () -> assertNull(player.getSpaceship()),
                () -> assertNull(player.getHand()),
                () -> {
                    assertNotNull(player.getReservedComponents());
                    assertEquals(2, player.getReservedComponents().length);
                    assertTrue(Arrays.stream(player.getReservedComponents()).allMatch(Objects::isNull));
                },
                () -> {
                    assertNotNull(player.getDiscardPile());
                    assertEquals(0, player.getDiscardPile().size());
                },
                () -> {
                    assertNotNull(player.getGrantedResources());
                    assertEquals(0, player.getDiscardPile().size());
                },
                () -> {
                    assertNotNull(player.getRevokedResources());
                    assertEquals(0, player.getDiscardPile().size());
                }
        );
    }

    @Test
    void testAbandonTrip() {
        player.abandonTrip();
        assertTrue(player.hasAbandoned());
    }

    @Test
    void testUpdatePosition() {
        player.setLap(player.getLap() + 1);
        player.setPosition(player.getPosition() + 1);
        assertEquals(1, player.getLap());
        assertEquals(1, player.getPosition());
    }

    @Test
    void testUpdateCredits() {
        player.creditsTransaction(10);
        assertEquals(10, player.getCredits());
        player.creditsTransaction(-15);
        assertEquals(-5, player.getCredits());
    }

    @Test
    void testLanding() {
        player.setLanded(true);
        assertTrue(player.isLanded());
        player.setLanded(false);
        assertFalse(player.isLanded());
    }

    @Test
    void testAssignSpaceship() {
        Spaceship spaceship = getMockSpaceship();
        player.setSpaceship(spaceship);
        assertSame(spaceship, player.getSpaceship());
    }

    @Test
    void testHand() {
        Component component = new SewerPipes("", Direction.UP, new EnumMap<>(Direction.class));
        player.setHand(component);
        assertSame(component, player.getHand());
        player.setHand(null);
        assertNull(player.getHand());
    }

    @Test
    void testReserveComponentSuccess() {
        Component component1 = new SewerPipes("", Direction.UP, new EnumMap<>(Direction.class));
        player.setHand(component1);
        assertTrue(player.reserveComponent());
        assertAll(
                () -> assertNull(player.getHand()),
                () -> assertSame(component1, player.getReservedComponents()[0]),
                () -> assertNull(player.getReservedComponents()[1])
        );
    }

    @Test
    void testReserveComponentFailureEmptyHand() {
        assertFalse(player.reserveComponent());
    }

    @Test
    void testReserveComponentFailureFull() {
        Component component1 = new SewerPipes("", Direction.UP, new EnumMap<>(Direction.class));
        Component component2 = new LifeSupportSystem("", Direction.UP, new EnumMap<>(Direction.class), CrewType.PURPLE_ALIEN);
        Component component3 = new BatteryUnit("", Direction.UP, new EnumMap<>(Direction.class), 3);
        player.setHand(component1);
        player.reserveComponent();
        player.setHand(component2);
        player.reserveComponent();
        player.setHand(component3);
        assertFalse(player.reserveComponent());
        assertAll(
                () -> assertSame(component3, player.getHand()),
                () -> assertSame(component1, player.getReservedComponents()[0]),
                () -> assertSame(component2, player.getReservedComponents()[1])
        );
    }

    @Test
    void testTakeReservedComponentSuccess() {
        Component component1 = new SewerPipes("", Direction.UP, new EnumMap<>(Direction.class));
        player.setHand(component1);
        player.reserveComponent();
        player.setHand(null);
        assertTrue(player.takeReservedComponent(0));
        assertAll(
                () -> assertSame(component1, player.getHand()),
                () -> assertNull(player.getReservedComponents()[0]),
                () -> assertNull(player.getReservedComponents()[1])
        );
    }

    @Test
    void testTakeReservedComponentFailureFullHand() {
        Component component1 = new SewerPipes("", Direction.UP, new EnumMap<>(Direction.class));
        Component component2 = new LifeSupportSystem("", Direction.UP, new EnumMap<>(Direction.class), CrewType.PURPLE_ALIEN);
        player.setHand(component1);
        player.reserveComponent();
        player.setHand(component2);
        assertFalse(player.takeReservedComponent(0));
        assertAll(
                () -> assertSame(component2, player.getHand()),
                () -> assertSame(component1, player.getReservedComponents()[0]),
                () -> assertNull(player.getReservedComponents()[1])
        );
    }

    @Test
    void testTakeReservedComponentFailureNull() {
        assertFalse(player.takeReservedComponent(0));
        assertAll(
                () -> assertNull(player.getHand()),
                () -> assertNull(player.getReservedComponents()[0]),
                () -> assertNull(player.getReservedComponents()[1])
        );
    }

    @Test
    void testTakeReservedComponentFailureOutOfBounds() {
        assertFalse(player.takeReservedComponent(-1));
        assertAll(
                () -> assertNull(player.getHand()),
                () -> assertNull(player.getReservedComponents()[0]),
                () -> assertNull(player.getReservedComponents()[1])
        );
        assertFalse(player.takeReservedComponent(player.getReservedComponents().length));
        assertAll(
                () -> assertNull(player.getHand()),
                () -> assertNull(player.getReservedComponents()[0]),
                () -> assertNull(player.getReservedComponents()[1])
        );
    }

    @Test
    void testDiscardComponentSuccess() {
        Spaceship spaceship = getMockSpaceship();
        player.setSpaceship(spaceship);
        Component component1 = player.getSpaceship().getTiles()[2][1].getComponent();
        assertTrue(player.discardComponent(2, 1));
        assertAll(
                () -> assertEquals(1, player.getDiscardPile().size()),
                () -> assertSame(component1, player.getDiscardPile().getFirst())
        );
    }

    @Test
    void testDiscardComponentFailureNull() {
        Spaceship spaceship = getMockSpaceship();
        player.setSpaceship(spaceship);
        assertFalse(player.discardComponent(4, 5));
        assertAll(
                () -> assertEquals(0, player.getDiscardPile().size())
        );
    }

    @Test
    void testDiscardComponentFailureEmptyTile() {
        Spaceship spaceship = getMockSpaceship();
        player.setSpaceship(spaceship);
        assertFalse(player.discardComponent(0, 0));
        assertAll(
                () -> assertEquals(0, player.getDiscardPile().size())
        );
    }

    @Test
    void testAddComponentSuccess() {
        Spaceship spaceship = getMockSpaceship();
        player.setSpaceship(spaceship);
        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, new Connector(ConnectorType.NONE));
        connectors.put(Direction.DOWN, new Connector(ConnectorType.NONE));
        connectors.put(Direction.LEFT, new Connector(ConnectorType.NONE));
        connectors.put(Direction.RIGHT, new Connector(ConnectorType.SINGLE));
        Component componentToAdd = new SewerPipes("", Direction.UP, connectors);
        player.setHand(componentToAdd);
        assertTrue(player.addComponent(3, 1));
        assertAll(
                () -> assertNull(player.getHand()),
                () -> assertSame(componentToAdd, player.getSpaceship().getTiles()[3][1].getComponent())
        );
    }

    @Test
    void testAddComponentFailureEmptyHand() {
        Spaceship spaceship = getMockSpaceship();
        player.setSpaceship(spaceship);
        player.setHand(null);
        assertFalse(player.addComponent(3, 1));
        assertAll(
                () -> assertNull(player.getHand()),
                () -> assertNull(player.getSpaceship().getTiles()[3][1].getComponent())
        );
    }

    @Test
    void testAddComponentFailureAlreadyPresent() {
        Spaceship spaceship = getMockSpaceship();
        player.setSpaceship(spaceship);
        Component component = player.getSpaceship().getTiles()[2][1].getComponent();
        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, new Connector(ConnectorType.NONE));
        connectors.put(Direction.DOWN, new Connector(ConnectorType.NONE));
        connectors.put(Direction.LEFT, new Connector(ConnectorType.NONE));
        connectors.put(Direction.RIGHT, new Connector(ConnectorType.SINGLE));
        Component componentToAdd = new SewerPipes("", Direction.UP, connectors);
        player.setHand(componentToAdd);
        assertFalse(player.addComponent(2, 1));
        assertAll(
                () -> assertSame(componentToAdd, player.getHand()),
                () -> assertSame(component, player.getSpaceship().getTiles()[2][1].getComponent())
        );
    }

    @Test
    void testAddComponentFailureEmptyTile() {
        Spaceship spaceship = getMockSpaceship();
        player.setSpaceship(spaceship);
        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, new Connector(ConnectorType.NONE));
        connectors.put(Direction.DOWN, new Connector(ConnectorType.NONE));
        connectors.put(Direction.LEFT, new Connector(ConnectorType.NONE));
        connectors.put(Direction.RIGHT, new Connector(ConnectorType.SINGLE));
        Component componentToAdd = new SewerPipes("", Direction.UP, connectors);
        player.setHand(componentToAdd);
        assertFalse(player.addComponent(0, 0));
        assertAll(
                () -> assertSame(componentToAdd, player.getHand()),
                () -> assertNull(player.getSpaceship().getTiles()[0][0].getComponent())
        );
    }

    @Test
    void testAddComponentFailureOutOfBounds() {
        Spaceship spaceship = getMockSpaceship();
        player.setSpaceship(spaceship);
        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, new Connector(ConnectorType.NONE));
        connectors.put(Direction.DOWN, new Connector(ConnectorType.NONE));
        connectors.put(Direction.LEFT, new Connector(ConnectorType.NONE));
        connectors.put(Direction.RIGHT, new Connector(ConnectorType.SINGLE));
        Component componentToAdd = new SewerPipes("", Direction.UP, connectors);
        player.setHand(componentToAdd);
        assertFalse(player.addComponent(-1, -1));
        assertAll(
                () -> assertSame(componentToAdd, player.getHand())
        );
        assertFalse(player.addComponent(0, -1));
        assertAll(
                () -> assertSame(componentToAdd, player.getHand())
        );
        assertFalse(player.addComponent(-1, 0));
        assertAll(
                () -> assertSame(componentToAdd, player.getHand())
        );
        assertFalse(player.addComponent(player.getSpaceship().getTiles().length + 1, player.getSpaceship().getTiles()[0].length + 1));
        assertAll(
                () -> assertSame(componentToAdd, player.getHand())
        );
        assertFalse(player.addComponent(player.getSpaceship().getTiles().length, player.getSpaceship().getTiles()[0].length + 1));
        assertAll(
                () -> assertSame(componentToAdd, player.getHand())
        );
        assertFalse(player.addComponent(player.getSpaceship().getTiles().length + 1, player.getSpaceship().getTiles()[0].length));
        assertAll(
                () -> assertSame(componentToAdd, player.getHand())
        );
    }

    @Test
    void testAddGrantedResourceSuccess() {
        Resource battery = new Battery();
        assertTrue(player.addGrantedResource(battery));
        assertAll(
                () -> assertEquals(1, player.getGrantedResources().size()),
                () -> assertSame(battery, player.getGrantedResources().getFirst())
        );

        Resource crew = new Crew(CrewType.HUMAN, 1);
        assertTrue(player.addGrantedResource(crew));
        assertAll(
                () -> assertEquals(2, player.getGrantedResources().size()),
                () -> assertSame(battery, player.getGrantedResources().getFirst()),
                () -> assertSame(crew, player.getGrantedResources().get(1))
        );

        Resource good = new Good(GoodType.RED);
        assertTrue(player.addGrantedResource(good));
        assertAll(
                () -> assertEquals(3, player.getGrantedResources().size()),
                () -> assertSame(battery, player.getGrantedResources().getFirst()),
                () -> assertSame(crew, player.getGrantedResources().get(1)),
                () -> assertSame(good, player.getGrantedResources().get(2))
        );
    }

    @Test
    void testAddGrantedResourceFailureNull() {
        assertFalse(player.addGrantedResource(null));
        assertAll(
                () -> assertEquals(0, player.getGrantedResources().size())
        );
    }

    @Test
    void testAddRevokedResourceSuccess() {
        Resource battery = new Battery();
        assertTrue(player.addRevokedResource(battery));
        assertAll(
                () -> assertEquals(1, player.getRevokedResources().size()),
                () -> assertSame(battery, player.getRevokedResources().getFirst())
        );

        Resource crew = new Crew(CrewType.ANY, 1);
        assertTrue(player.addRevokedResource(crew));
        assertAll(
                () -> assertEquals(2, player.getRevokedResources().size()),
                () -> assertSame(battery, player.getRevokedResources().getFirst()),
                () -> assertSame(crew, player.getRevokedResources().get(1))
        );

        Resource good = new Good(GoodType.RED);
        assertTrue(player.addRevokedResource(good));
        assertAll(
                () -> assertEquals(3, player.getRevokedResources().size()),
                () -> assertSame(battery, player.getRevokedResources().getFirst()),
                () -> assertSame(crew, player.getRevokedResources().get(1)),
                () -> assertSame(good, player.getRevokedResources().get(2))
        );
    }

    @Test
    void testAddRevokedResourceFailureNull() {
        assertFalse(player.addRevokedResource(null));
        assertAll(
                () -> assertEquals(0, player.getRevokedResources().size())
        );
    }
}