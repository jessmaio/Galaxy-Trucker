package it.polimi.ingsw.psp52.model.components;
import it.polimi.ingsw.psp52.controller.server.PlayerController;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.CannonVisitor;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.ShieldVisitor;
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

        Shield shield = new Shield("S", connectors, directions, 0); // requiredCharge = 0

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

        Shield shield = new Shield("S", connectors, directions, 1);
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

        Shield shield = new Shield("S", connectors, directions, 1);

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

        Shield shield = new Shield("S", connectors, directions, 1);

        assertFalse(shield.activate(player, Direction.UP));
    }

    @Test
    void testTestTypeWithShieldVisitor() {
        Shield shield = new Shield("S", new EnumMap<>(Direction.class), new HashSet<>(), 1);
        ShieldVisitor visitor = new ShieldVisitor();

        assertTrue(shield.testType(visitor));
    }

    @Test
    void testTestTypeWithWrongVisitor() {
        Shield shield = new Shield("S", new EnumMap<>(Direction.class), new HashSet<>(), 1);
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

    @Test
    void testCopy() {
        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        for (Direction dir : Direction.values()) {
            connectors.put(dir, new Connector(ConnectorType.SINGLE));
        }

        Set<Direction> shielded = new HashSet<>();
        shielded.add(Direction.UP);
        shielded.add(Direction.RIGHT);

        Shield original = new Shield("SH", connectors, shielded, 1);
        original.rotate(Direction.LEFT);

        Shield copy = (Shield) original.copy();

        assertNotSame(original, copy);
        assertEquals(original.getName(), copy.getName());
        assertEquals(original.getIcon(), copy.getIcon());
        assertEquals(original.getRequiredCharge(), copy.getRequiredCharge());
        assertEquals(original.getOrientation(), copy.getOrientation());
        assertEquals(original.getConnectors().keySet(), copy.getConnectors().keySet());

        for (Direction dir : Direction.values()) {
            assertEquals(
                    original.getConnectors().get(dir).getType(),
                    copy.getConnectors().get(dir).getType()
            );
        }

        assertEquals(original.getShieldedDirections(), copy.getShieldedDirections());
    }


}
