package it.polimi.ingsw.psp52.controller.client;

import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.components.*;
import it.polimi.ingsw.psp52.model.resources.Crew;
import it.polimi.ingsw.psp52.model.resources.CrewType;
import it.polimi.ingsw.psp52.view.messages.dto.ResourcePlacement;
import it.polimi.ingsw.psp52.view.messages.dto.ResourceTransaction;
import it.polimi.ingsw.psp52.view.messages.dto.UserCredentials;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class ClientPlayerControllerTest {
    Player player;
    ClientPlayerController controller;
    Tile[][] tiles;

    @BeforeEach
    void setUp() {
        User user = new User(new UserCredentials("testUser", "psw"));
        player = new Player(user);
        player.setSpaceship(new Spaceship(4, 5, createSpaceshipTiles(), "icon"));
        controller = new ClientPlayerController(player);
        player.bindController(controller);
    }

    private Tile[][] createSpaceshipTiles() {
        Tile[][] tiles = new Tile[5][7];
        for (int i = 0; i < tiles.length; i++) {
            for (int j = 0; j < tiles[i].length; j++) {
                tiles[i][j] = (j == 0 || j == 6 || (j == 3 && i == 4)) ? new EmptyTile(i, j) : new BuildingTile(i, j);
            }
        }
        return tiles;
    }

    @Test
    void testStoreResources_ValidTransaction() {
        Cabin cabin = new Cabin("cabinIcon", generateUniversalConnectors(), 2);
        tiles = player.getSpaceship().getTiles();
        tiles[2][3].addComponent(tiles, cabin, true);
        player.getSpaceship().getCabins().add(cabin);

        Crew crew = new Crew(CrewType.HUMAN);
        player.addGrantedResource(crew);

        ResourceTransaction transaction = new ResourceTransaction(
                ResourcePlacement.GRANTED_BUFFER,
                ResourcePlacement.COMPONENT,
                0,
                2, 3, 0
        );

        boolean result = controller.storeResources(List.of(transaction));
        assertTrue(result);
    }

    private EnumMap<Direction, Connector> generateUniversalConnectors() {
        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        for (Direction dir : Direction.values()) {
            connectors.put(dir, new Connector(ConnectorType.UNIVERSAL));
        }
        return connectors;
    }
}
