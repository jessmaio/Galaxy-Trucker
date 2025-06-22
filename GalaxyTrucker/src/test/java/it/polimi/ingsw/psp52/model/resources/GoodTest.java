package it.polimi.ingsw.psp52.model.resources;

import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.controller.server.PlayerController;

import it.polimi.ingsw.psp52.model.components.CargoHold;

import it.polimi.ingsw.psp52.view.messages.dto.UserCredentials;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;

import static org.junit.jupiter.api.Assertions.*;

class GoodTest {
    private Good[] goods;
    private Player player;
    private CargoHold cargoHold1;
    private CargoHold cargoHold2;

    @BeforeEach
    void setUp() {
        goods = new Good[]{
                new Good(GoodType.RED),
                new Good(GoodType.YELLOW),
                new Good(GoodType.GREEN),
                new Good(GoodType.GREEN),
                new Good(GoodType.BLUE),
        };

        player = new Player(new User(new UserCredentials("TestUser", "TestPassword")));
        PlayerController controller = new PlayerController(player);
        player.bindController(controller);

        // Initialize the spaceship and its tiles
        Tile[][] tiles = new Tile[2][2];
        for (int i = 0; i < tiles.length; i++) {
            for (int j = 0; j < tiles[i].length; j++) {
                tiles[i][j] = new BuildingTile(i, j);
            }
        }
        Spaceship spaceship = new Spaceship(0, 0, tiles, "icon");
        player.setSpaceship(spaceship);

        cargoHold1 = new CargoHold("", new EnumMap<>(Direction.class), "Special",3);
        cargoHold2 = new CargoHold("", new EnumMap<>(Direction.class), "", 2);
        boolean check1 = spaceship.getTiles()[0][0].addComponent(spaceship.getTiles(), cargoHold1, true);
        boolean check2 = spaceship.getTiles()[0][1].addComponent(spaceship.getTiles(), cargoHold2, true);
        assertTrue(check1 && check2, "Battery Units correctly added to the spaceship");
    }

    @Test
    void count() {
        Good good = new Good(GoodType.BLUE);

        cargoHold1.addGood(goods[3], 0);
        cargoHold1.addGood(goods[1], 1);
        cargoHold1.addGood(goods[2], 2);
        cargoHold2.addGood(goods[0], 0);
        cargoHold2.addGood(goods[4], 1);

        assertEquals(4, good.count(player), "goods counted correctly");

    }

    @Test
    void grant() {
        for (Good good : goods) {
            good.grant(player, 1);
        }
        assertEquals(5, player.getGrantedResources().size(), "goods granted correctly");
    }

    @Test
    void revoke() {
        cargoHold1.addGood(goods[0], 0);
        cargoHold1.addGood(goods[1], 1);
        cargoHold1.addGood(goods[2], 2);
        cargoHold2.addGood(goods[3], 0);
        cargoHold2.addGood(goods[4], 1);

        Good good = new Good(GoodType.RED);
        good.revoke(player, 3);

        assertEquals(3, player.getRevokedResources().size(), "goods revoked");
    }

    @Test
    void copy() {
        Good original = new Good(GoodType.YELLOW);
        Good copy = original.copy();

        assertNotSame(original, copy);
        assertEquals(original.getType(), copy.getType());
        assertEquals(original.getIcon(), copy.getIcon());
        assertEquals(original.getGoodType(), copy.getGoodType());
    }

}