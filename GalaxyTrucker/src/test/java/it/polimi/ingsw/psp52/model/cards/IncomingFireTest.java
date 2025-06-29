package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.controller.server.PlayerController;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.components.*;
import it.polimi.ingsw.psp52.model.resources.*;
import it.polimi.ingsw.psp52.view.messages.dto.UserCredentials;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class IncomingFireTest {

    private IncomingFire incomingFire;
    private Player player;
    private Spaceship spaceship;

    @BeforeEach
    void setUp() {
        // Initialize the player and controller
        player = new Player(new User(new UserCredentials("user", "pswUser")));

        // Initialize the spaceship and its tiles
        Tile[][] tiles = new Tile[6][6];
        for (int i = 0; i < tiles.length; i++) {
            for (int j = 0; j < tiles[i].length; j++) {
                tiles[i][j] = new BuildingTile(i, j);
            }
        }
        spaceship = new Spaceship(0, 0, tiles, "icon");
        player.setSpaceship(spaceship);
        player.bindController(new PlayerController(player));

        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.RIGHT, new Connector(ConnectorType.UNIVERSAL));
        connectors.put(Direction.LEFT, new Connector(ConnectorType.UNIVERSAL));
        connectors.put(Direction.UP, new Connector(ConnectorType.NONE));
        connectors.put(Direction.DOWN, new Connector(ConnectorType.UNIVERSAL));
        for (Direction direction : Direction.values()) {
            if (direction != Direction.LEFT) {
                connectors.get(direction).setExposed(false);
            }
        }

        EnumMap<Direction, Connector> cannonConnectors = new EnumMap<>(Direction.class);
        for (Direction dir : Direction.values()) {
            cannonConnectors.put(dir, new Connector(ConnectorType.UNIVERSAL));
        }
        Cannon cannon = new Cannon("", cannonConnectors, 1f, 0);

        EnumMap<Direction, Connector> defaultConnectors = new EnumMap<>(Direction.class);
        for (Direction dir : Direction.values()) {
            defaultConnectors.put(dir, new Connector(ConnectorType.UNIVERSAL));
        }

        Cabin cabin1 = new Cabin("", defaultConnectors, 2);
        Cabin cabin2 = new Cabin("", defaultConnectors, 2);
        BatteryUnit batteryUnit = new BatteryUnit("", defaultConnectors, 3);


        Set<Direction> shieldDirections = new HashSet<>();
        shieldDirections.add(Direction.UP);
        shieldDirections.add(Direction.LEFT);
        Shield shield = new Shield("", defaultConnectors, shieldDirections, 1);
        CargoHold cargoHold = new CargoHold("", connectors, "Standard", 3);
        Engine engine = new Engine("", defaultConnectors, 2,0);
        boolean check1 = spaceship.getTiles()[0][1].addComponent(spaceship.getTiles(), cannon, true);
        boolean check2 = spaceship.getTiles()[1][1].addComponent(spaceship.getTiles(), cabin1, true);
        boolean check3 = spaceship.getTiles()[2][2].addComponent(spaceship.getTiles(), cabin2, true);
        boolean check4 = spaceship.getTiles()[2][0].addComponent(spaceship.getTiles(), batteryUnit, true);
        boolean check5 = spaceship.getTiles()[1][2].addComponent(spaceship.getTiles(), shield, true);
        boolean check6 = spaceship.getTiles()[1][0].addComponent(spaceship.getTiles(), cargoHold, true);
        boolean check7 = spaceship.getTiles()[2][1].addComponent(spaceship.getTiles(), engine, true);
        assertTrue(check1 && check2 && check3 && check4 && check5 && check6 && check7, "Components correctly added to the spaceship");

        Good good = new Good(GoodType.BLUE);

        // Assign resources to units components
        batteryUnit.addBattery(new Battery(), 0);
        batteryUnit.addBattery(new Battery(), 1);
        batteryUnit.addBattery(new Battery(), 2);
        cabin1.addCrew(new Crew(CrewType.HUMAN), 0);
        cabin1.addCrew(new Crew(CrewType.HUMAN), 1);
        cabin2.addCrew(new Crew(CrewType.HUMAN), 0);
        cabin2.addCrew(new Crew(CrewType.HUMAN), 1);
        cargoHold.addGood(good, 0);
        cargoHold.addGood(good, 1);
        cargoHold.addGood(good, 2);
    }

    // Out of the spaceship tiles -> no impact
    @Test
    void fire_noImpact() {
        incomingFire = new IncomingFire(IncomingFireType.METEOR_SMALL, Direction.UP);
        incomingFire.setFile(3);
        incomingFire.fire(player, GameLevel.FIRST_FLIGHT);
        for (int i = 0; i < spaceship.getTiles().length; i++) {
            assertNull(spaceship.getTiles()[i][incomingFire.getFile()].getComponent());
        }

    }
    // Small meteor -> connector must be NOT Exposed or Shield
    @Test
    void exposedConnectors() {
        incomingFire = new IncomingFire(IncomingFireType.METEOR_SMALL, Direction.LEFT);
        incomingFire.setFile(1);
        incomingFire.fire(player, GameLevel.FIRST_FLIGHT);
        //Controller must be finished to complete the test
        assertNull(spaceship.getTiles()[1][0].getComponent());
    }
    @Test
    void exposed_withShield() {
        incomingFire = new IncomingFire(IncomingFireType.METEOR_SMALL, Direction.LEFT);
        incomingFire.setFile(1);
        incomingFire.fire(player, GameLevel.FIRST_FLIGHT);
        // Check if the CargoHold is still present
        //assertNotNull(spaceship.getTiles()[1][0].getComponent());
        // Check if a battery has been removed (model must be finished for it to work)
        //assertEquals(2, ((BatteryUnit) spaceship.getTiles()[2][0].getComponent()).getBatteries().size());
    }
    @Test
    void flatConnector() {
        incomingFire = new IncomingFire(IncomingFireType.METEOR_SMALL, Direction.UP);
        incomingFire.setFile(0);
        incomingFire.fire(player, GameLevel.FIRST_FLIGHT);
        // Check if the CargoHold is still present
        assertNotNull(spaceship.getTiles()[1][0].getComponent());
    }
    // Big meteor -> must fire (cannon on the same column or nearby-row)
    @Test
    void fire_cannon() {
        incomingFire = new IncomingFire(IncomingFireType.METEOR_BIG, Direction.UP);
        incomingFire.setFile(1);
        incomingFire.fire(player, GameLevel.FIRST_FLIGHT);
        assertNotNull(spaceship.getTiles()[0][1].getComponent());
    }
    @Test
    void noCannon() {
        incomingFire = new IncomingFire(IncomingFireType.METEOR_BIG, Direction.UP);
        incomingFire.setFile(0);
        incomingFire.fire(player, GameLevel.FIRST_FLIGHT);
        assertNull(spaceship.getTiles()[1][0].getComponent());
    }
    // Cannon light -> must shield
    @Test
    void noShield() {
        incomingFire = new IncomingFire(IncomingFireType.CANNON_LIGHT, Direction.RIGHT);
        incomingFire.setFile(1);
        incomingFire.fire(player, GameLevel.FIRST_FLIGHT);
        assertNull(spaceship.getTiles()[1][2].getComponent());
    }
    @Test
    void withShield() {
        incomingFire = new IncomingFire(IncomingFireType.CANNON_LIGHT, Direction.UP);
        incomingFire.setFile(1);
        incomingFire.fire(player, GameLevel.FIRST_FLIGHT);
        assertNotNull(spaceship.getTiles()[1][0].getComponent());
    }
    // Cannon heavy -> Destroy
    @Test
    void heavyImpact() {
        incomingFire = new IncomingFire(IncomingFireType.CANNON_HEAVY, Direction.UP);
        incomingFire.setFile(1);
        incomingFire.fire(player, GameLevel.FIRST_FLIGHT);
        assertNull(spaceship.getTiles()[0][1].getComponent());
    }
}