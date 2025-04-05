package it.polimi.ingsw.psp52.model.components;

import it.polimi.ingsw.psp52.model.Player;
import it.polimi.ingsw.psp52.controller.PlayerController;
import it.polimi.ingsw.psp52.model.Spaceship;
import it.polimi.ingsw.psp52.model.BuildingTile;

import it.polimi.ingsw.psp52.model.Direction;
import it.polimi.ingsw.psp52.model.resources.Battery;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShieldTest {

    private Shield shield;
    private Battery batteries;
    private Player player;
    private PlayerController controller;
    private BatteryUnit batteryUnit;
    private Spaceship spaceship;


    @BeforeEach
    void setUp() {
        shield = new Shield("", null, null, Direction.UP, Direction.RIGHT, 1);
        batteries = new Battery();
        // Initialize the player and controller
        player = new Player(null, null, 0, 0, 0, 0, 0, "");
        controller = new PlayerController(player);
        // Initialize the spaceship and its tiles
        spaceship = new Spaceship(0, 0, 2, 2, "icon");
        for (int i = 0; i < spaceship.getTiles().length; i++) {
            for (int j = 0; j < spaceship.getTiles()[i].length; j++) {
                spaceship.getTiles()[i][j] = new BuildingTile(i, j);
                ((BuildingTile) spaceship.getTiles()[i][j]).setPlaceable(true);
            }
        }
        player.setSpaceship(spaceship);
        batteryUnit = new BatteryUnit("", null, null, 3);
        shield = new Shield("", null, null, Direction.UP, Direction.RIGHT, 1);
        boolean check1 = spaceship.getTiles()[0][0].addComponent(spaceship.getTiles(), shield, true);
        boolean check2 = spaceship.getTiles()[0][1].addComponent(spaceship.getTiles(), batteryUnit, true);

        batteryUnit.addBattery(new Battery());
        batteryUnit.addBattery(new Battery());
        batteryUnit.addBattery(new Battery());
    }

    @Test
    void isShielded() {
        assertTrue(shield.isShielded(Direction.UP), "Shield is active in the UP direction");
        assertTrue(shield.isShielded(Direction.RIGHT), "Shield is active in the RIGHT direction");
        assertFalse(shield.isShielded(Direction.DOWN), "Shield is not active in the DOWN direction");
        assertFalse(shield.isShielded(Direction.LEFT), "Shield is not active in the LEFT direction");
    }

    @Test
    void activate() {
        assertTrue(shield.activate(player, Direction.UP), "Shield activated in the UP direction");
        assertTrue(shield.activate(player, Direction.RIGHT), "Shield activated in the RIGHT direction");
        assertFalse(shield.activate(player, Direction.DOWN), "Shield not activated in the DOWN direction");
        assertFalse(shield.activate(player, Direction.LEFT), "Shield not activated in the LEFT direction");
    }

}