package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.model.Direction;
import it.polimi.ingsw.psp52.model.Player;
import it.polimi.ingsw.psp52.controller.PlayerController;
import it.polimi.ingsw.psp52.model.Spaceship;
import it.polimi.ingsw.psp52.model.BuildingTile;

import it.polimi.ingsw.psp52.model.components.*;

import it.polimi.ingsw.psp52.model.resources.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;

import static org.junit.jupiter.api.Assertions.*;

class IncomingFireTest {

    private IncomingFire incomingFire;
    private Player player;
    private PlayerController controller;
    private Spaceship spaceship;
    private BatteryUnit batteryUnit;
    private Cabin cabin1;
    private Cabin cabin2;
    private Cannon cannon;
    private Shield shield;
    private CargoHold cargoHold;
    private Engine engine;

    @BeforeEach
    void setUp() {
        // Initialize the player and controller
        player = new Player(null, null, 0, 0, 0, 0, 0, "");
        controller = new PlayerController(player);

        // Initialize the spaceship and its tiles
        spaceship = new Spaceship(0, 0, 6, 6, "icon");
        for (int i = 0; i < spaceship.getTiles().length; i++) {
            for (int j = 0; j < spaceship.getTiles()[i].length; j++) {
                spaceship.getTiles()[i][j] = new BuildingTile(i, j);
                ((BuildingTile) spaceship.getTiles()[i][j]).setPlaceable(true);
            }
        }
        player.setSpaceship(spaceship);

        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.RIGHT, new Connector(ConnectorType.UNIVERSAL, false));
        connectors.put(Direction.LEFT, new Connector(ConnectorType.UNIVERSAL, true));
        connectors.put(Direction.UP, new Connector(ConnectorType.NONE, false));
        connectors.put(Direction.DOWN, new Connector(ConnectorType.UNIVERSAL, false));

        cannon = new Cannon("", Direction.UP, null, new EnumMap<>(Direction.class){{put(Direction.UP, 1.0f);}}, 0);
        cabin1 = new Cabin("", null, null, "",2);
        cabin2 = new Cabin("", null, null, "",2);
        batteryUnit = new BatteryUnit("", null, null, 3);
        shield = new Shield("", null, null, Direction.UP, Direction.LEFT, 1);
        cargoHold = new CargoHold("", null, connectors, "", 3);
        engine = new Engine("", null, null, 2,0);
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
        batteryUnit.addBattery(new Battery());
        batteryUnit.addBattery(new Battery());
        batteryUnit.addBattery(new Battery());
        cabin1.addCrew(new Crew(CrewType.HUMAN, 1));
        cabin1.addCrew(new Crew(CrewType.HUMAN, 1));
        cabin2.addCrew(new Crew(CrewType.HUMAN, 1));
        cabin2.addCrew(new Crew(CrewType.HUMAN, 1));
        cargoHold.addGood(good);
        cargoHold.addGood(good);
        cargoHold.addGood(good);
    }

    // Out of the spaceship tiles -> no impact
    @Test
    void fire_noImpact() {
        incomingFire = new IncomingFire(IncomingFireType.METEOR_SMALL, Direction.UP);
        incomingFire.setFile(3);
        incomingFire.fire(player);
        for (int i = 0; i < spaceship.getTiles().length; i++) {
                assertNull(spaceship.getTiles()[i][incomingFire.getFile()].getComponent());
        }

    }
    // Small meteor -> connector must be NOT Exposed or Shield
    @Test
    void exposedConnectors() {
        incomingFire = new IncomingFire(IncomingFireType.METEOR_SMALL, Direction.LEFT);
        incomingFire.setFile(1);
        incomingFire.fire(player);
        //Controller must be finished to complete the test
        //assertNull(spaceship.getTiles()[1][0].getComponent());
    }
    @Test
    void exposed_withShield() {
        incomingFire = new IncomingFire(IncomingFireType.METEOR_SMALL, Direction.LEFT);
        incomingFire.setFile(1);
        incomingFire.fire(player);
        // Check if the CargoHold is still present
        assertNotNull(spaceship.getTiles()[1][0].getComponent());
        // Check if a battery has been removed (model must be finished for it to work)
        //assertEquals(2, batteryUnit.getBatteries().size());
    }
    @Test
    void flatConnector() {
        incomingFire = new IncomingFire(IncomingFireType.METEOR_SMALL, Direction.UP);
        incomingFire.setFile(0);
        incomingFire.fire(player);
        // Check if the CargoHold is still present
        assertNotNull(spaceship.getTiles()[1][0].getComponent());
    }
    // Big meteor -> must fire (cannon on the same column or nearby-row)
    @Test
    void fire_cannon() {
        incomingFire = new IncomingFire(IncomingFireType.METEOR_BIG, Direction.UP);
        incomingFire.setFile(1);
        incomingFire.fire(player);
        assertNotNull(spaceship.getTiles()[0][1].getComponent());
    }
    @Test
    void noCannon() {
        incomingFire = new IncomingFire(IncomingFireType.METEOR_BIG, Direction.UP);
        incomingFire.setFile(0);
        incomingFire.fire(player);
        // Controller must be finished to complete the test
        //assertNull(spaceship.getTiles()[1][0].getComponent());
    }
    // Cannon light -> must shield
    @Test
    void noShield() {
        incomingFire = new IncomingFire(IncomingFireType.CANNON_LIGHT, Direction.RIGHT);
        incomingFire.setFile(1);
        incomingFire.fire(player);
        // Controller must be finished to complete the test
        //assertNull(spaceship.getTiles()[1][2].getComponent());
    }
    @Test
    void withShield() {
        incomingFire = new IncomingFire(IncomingFireType.CANNON_LIGHT, Direction.UP);
        incomingFire.setFile(1);
        incomingFire.fire(player);
        assertNotNull(spaceship.getTiles()[1][0].getComponent());
    }
    // Cannon heavy -> Destroy
    void heavyImpact() {
        incomingFire = new IncomingFire(IncomingFireType.CANNON_HEAVY, Direction.UP);
        incomingFire.setFile(1);
        incomingFire.fire(player);
        // Controller must be finished to complete the test
        //assertNull(spaceship.getTiles()[0][1].getComponent());
    }

}