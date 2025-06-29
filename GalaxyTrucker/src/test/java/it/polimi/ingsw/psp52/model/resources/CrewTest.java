package it.polimi.ingsw.psp52.model.resources;

import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.controller.server.PlayerController;

import it.polimi.ingsw.psp52.model.components.Cabin;

import it.polimi.ingsw.psp52.view.messages.dto.UserCredentials;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;

import static org.junit.jupiter.api.Assertions.*;

class CrewTest {

    private Crew members;
    private Player player;
    private Cabin cabin1;
    private Cabin cabin2;

    @BeforeEach
    void setUp() {
        members = new Crew(CrewType.HUMAN);

        // Initialize the player and controller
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

        cabin1 = new Cabin("", new EnumMap<>(Direction.class), 2);
        cabin2 = new Cabin("", new EnumMap<>(Direction.class), 2);
        boolean check1 = spaceship.getTiles()[0][0].addComponent(spaceship.getTiles(), cabin1, true);
        boolean check2 = spaceship.getTiles()[0][1].addComponent(spaceship.getTiles(), cabin2, true);
        assertTrue(check1 && check2, "Cabins correctly added to the spaceship");
    }

    @Test
    void count() {
        cabin1.addCrew(members, 0);
        cabin1.addCrew(members, 1);
        cabin2.addCrew(members, 0);
        cabin2.addCrew(members, 1);

        assertEquals(4, members.count(player), "Crew members counted correctly");
    }

    @Test
    void grant() {
        members.grant(player, 3);
        assertEquals(3, player.getGrantedResources().size(), "Crew members granted correctly");
    }

    @Test
    void revoke() {
        cabin1.addCrew(members, 0);
        cabin1.addCrew(members, 1);
        cabin2.addCrew(members, 0);
        cabin2.addCrew(members, 1);
        assertEquals(4, members.count(player), "Crew members revoked correctly");

        members.revoke(player, 2);
        assertEquals(2,player.getRevokedResources().size(), "Crew members revoked correctly");
    }

    @Test
    void copy() {
        Crew copy = members.copy();

        assertNotSame(members, copy);
        assertEquals(members.getType(), copy.getType());
        assertEquals(members.getIcon(), copy.getIcon());
        assertEquals(members.getCrewType(), copy.getCrewType());
        assertEquals(members.getHousingSpace(), copy.getHousingSpace());
    }

}