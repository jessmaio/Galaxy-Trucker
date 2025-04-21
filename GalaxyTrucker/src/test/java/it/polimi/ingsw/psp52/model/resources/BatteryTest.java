package it.polimi.ingsw.psp52.model.resources;

import it.polimi.ingsw.psp52.model.Player;
import it.polimi.ingsw.psp52.controller.server.PlayerController;
import it.polimi.ingsw.psp52.model.Spaceship;
import it.polimi.ingsw.psp52.model.BuildingTile;

import it.polimi.ingsw.psp52.model.Tile;
import it.polimi.ingsw.psp52.model.components.BatteryUnit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BatteryTest {

    private Battery batteries;
    private Player player;
    private PlayerController controller;
    private BatteryUnit batteryUnit1;
    private BatteryUnit batteryUnit2;
    private Spaceship spaceship;

    @BeforeEach
    void setUp() {
        batteries = new Battery();

        // Initialize the player and controller
        player = new Player(null, null);
        controller = new PlayerController(player);

        // Initialize the spaceship and its tiles
        Tile[][] tiles = new Tile[2][2];
        for (int i = 0; i < tiles.length; i++) {
            for (int j = 0; j < tiles[i].length; j++) {
                tiles[i][j] = new BuildingTile(i, j);
            }
        }
        spaceship = new Spaceship(0, 0, tiles, "icon");
        player.setSpaceship(spaceship);

        batteryUnit1 = new BatteryUnit("", null, 3);
        batteryUnit2 = new BatteryUnit("", null, 2);
        boolean check1 = spaceship.getTiles()[0][0].addComponent(spaceship.getTiles(), batteryUnit1, true);
        boolean check2 = spaceship.getTiles()[0][1].addComponent(spaceship.getTiles(), batteryUnit2, true);
        assertTrue(check1 && check2, "Battery Units correctly added to the spaceship");
    }

    @Test
    void count() {
        batteryUnit1.addBattery(new Battery());
        batteryUnit1.addBattery(new Battery());
        batteryUnit1.addBattery(new Battery());
        batteryUnit2.addBattery(new Battery());
        batteryUnit2.addBattery(new Battery());

        assertEquals(5, batteries.count(player), "batteries counted correctly");
    }

    @Test
    void grant() {
        //System.out.println("Batteries before: " + batteries.count(player));
        batteries.grant(player, 5);
        assertEquals(5,player.getGrantedResources().size(), "Buffer grantedResources after grant.");
        //System.out.println("Batterie after: " + batteries.count(player));
    }

    @Test
    void revoke() {
        batteryUnit1.addBattery(new Battery());
        batteryUnit1.addBattery(new Battery());
        batteryUnit1.addBattery(new Battery());
        batteryUnit2.addBattery(new Battery());
        batteryUnit2.addBattery(new Battery());

        //System.out.println("Batteries before: " + batteries.count(player));
        assertEquals(0, player.getRevokedResources().size(), "Buffer revokedResources before");
        batteries.revoke(player, 3);
        //System.out.println("Batterie after: " + batteries.count(player));
        assertEquals(3, player.getRevokedResources().size(), "Buffer revokedResources after");
    }

    @Test
    void copy() {
        Battery copy = batteries.copy();

        assertNotSame(batteries, copy);
        assertEquals(batteries.getType(), copy.getType());
        assertEquals(batteries.getIcon(), copy.getIcon());
    }

}