package it.polimi.ingsw.psp52.model.components;
import it.polimi.ingsw.psp52.controller.PlayerController;
import it.polimi.ingsw.psp52.controller.visitors.CannonVisitor;
import it.polimi.ingsw.psp52.controller.visitors.ShieldVisitor;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.resources.Resource;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ShieldTest {

    @Test
    void testActivate_AlwaysActive() {
        Player player = new Player(null, null);
        PlayerController controller = new PlayerController(player);
        player.bindController(controller);

        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        Set<Direction> directions = new HashSet<>();
        directions.add(Direction.UP);

        Shield shield = new Shield("S", Direction.UP, connectors, directions, 0); // requiredCharge = 0

        assertTrue(shield.activate(player, Direction.UP));
    }

    @Test
    void testActivate_Accepted() {
        Player player = new Player(null, null);
        PlayerController controller = new PlayerController(player);
        player.bindController(controller);
        Tile[][] tiles = createSpaceshipTiles();
        player.setSpaceship(new Spaceship(0, 0, tiles, "icon"));

        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        Set<Direction> directions = new HashSet<>();
        directions.add(Direction.UP);

        Shield shield = new Shield("S", Direction.UP, connectors, directions, 1);
        player.getSpaceship().getTiles()[1][1].addComponent(player.getSpaceship().getTiles(), shield, true);

        assertTrue(shield.activate(player, Direction.UP));
    }

    @Test
    void testActivate_Refused() {
        Player player = new Player(null, null);
        PlayerController controller = new PlayerController(player) {
            @Override
            public boolean askActivationCost(Component component, Resource resource, int quantity) {
                return false;
            }
        };
        player.bindController(controller);

        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        Set<Direction> directions = new HashSet<>();
        directions.add(Direction.UP);

        Shield shield = new Shield("S", Direction.UP, connectors, directions, 1);

        assertFalse(shield.activate(player, Direction.UP));
    }

    @Test
    void testActivate_DirectionNotShielded() {
        Player player = new Player(null, null);
        PlayerController controller = new PlayerController(player);
        player.bindController(controller);

        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        Set<Direction> directions = new HashSet<>();
        directions.add(Direction.LEFT); // UP non è presente

        Shield shield = new Shield("S", Direction.UP, connectors, directions, 1);

        assertFalse(shield.activate(player, Direction.UP));
    }

    @Test
    void testTestTypeWithShieldVisitor() {
        Shield shield = new Shield("S", Direction.DOWN, new EnumMap<>(Direction.class), new HashSet<>(), 1);
        ShieldVisitor visitor = new ShieldVisitor();

        assertTrue(shield.testType(visitor));
    }

    @Test
    void testTestTypeWithWrongVisitor() {
        Shield shield = new Shield("S", Direction.DOWN, new EnumMap<>(Direction.class), new HashSet<>(), 1);
        CannonVisitor visitor = new CannonVisitor();

        assertFalse(visitor.visit(shield));
    }

    private Tile[][] createSpaceshipTiles() {
        Tile[][] tiles = new Tile[3][3];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                tiles[i][j] = new BuildingTile(i, j);
            }
        }
        return tiles;
    }
}
