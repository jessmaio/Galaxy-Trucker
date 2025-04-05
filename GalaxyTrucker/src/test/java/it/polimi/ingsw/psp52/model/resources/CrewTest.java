package it.polimi.ingsw.psp52.model.resources;

import it.polimi.ingsw.psp52.model.Player;
import it.polimi.ingsw.psp52.controller.PlayerController;
import it.polimi.ingsw.psp52.model.Spaceship;
import it.polimi.ingsw.psp52.model.BuildingTile;

import it.polimi.ingsw.psp52.model.components.Cabin;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CrewTest {

    private Crew members;
    private Player player;
    private PlayerController controller;
    private Cabin cabin1;
    private Cabin cabin2;
    private Spaceship spaceship;

    @BeforeEach
    void setUp() {
        members = new Crew(CrewType.HUMAN, 1);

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

        cabin1 = new Cabin("", null, null, "", 2);
        cabin2 = new Cabin("", null, null, "", 2);
        boolean check1 = spaceship.getTiles()[0][0].addComponent(spaceship.getTiles(), cabin1, true);
        boolean check2 = spaceship.getTiles()[0][1].addComponent(spaceship.getTiles(), cabin2, true);
        assertTrue(check1 && check2, "Cabins correctly added to the spaceship");
    }

    @Test
    void count() {
        cabin1.addCrew(members);
        cabin1.addCrew(members);
        cabin2.addCrew(members);
        cabin2.addCrew(members);

        assertEquals(4, members.count(player), "Crew members counted correctly");
    }

    @Test
    void grant() {
        members.grant(player, 3);
        assertEquals(3, player.getGrantedResources().size(), "Crew members granted correctly");
    }

    @Test
    void revoke() {
        cabin1.addCrew(members);
        cabin1.addCrew(members);
        cabin2.addCrew(members);
        cabin2.addCrew(members);
        assertEquals(4, members.count(player), "Crew members revoked correctly");

        members.revoke(player, 2);
        assertEquals(2,player.getRevokedResources().size(), "Crew members revoked correctly");
    }
}