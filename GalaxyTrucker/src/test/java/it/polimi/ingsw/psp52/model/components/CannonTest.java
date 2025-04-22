package it.polimi.ingsw.psp52.model.components;

import it.polimi.ingsw.psp52.controller.server.PlayerController;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.CannonVisitor;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.resources.Resource;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;

import static org.junit.jupiter.api.Assertions.*;

class CannonTest {

    @Test
    void testGetFirepower_WhenActivated() {
        Player player = new Player(null, null);
        PlayerController controller = new PlayerController(player);
        player.bindController(controller);
        Tile[][] tiles = createSpaceshipTiles();
        player.setSpaceship(new Spaceship(0, 0, tiles, "icon"));

        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        EnumMap<Direction, Float> firepower = new EnumMap<>(Direction.class);
        firepower.put(Direction.UP, 1.5f);

        Cannon cannon = new Cannon("C", connectors, firepower, 1);
        player.getSpaceship().getTiles()[1][1].addComponent(player.getSpaceship().getTiles(), cannon, true);

        assertEquals(1.5f, cannon.getFirepower(player));
    }

    @Test
    void testGetFirepower_WhenActivationFails() {
        Player player = new Player(null, null);
        PlayerController controller = new PlayerController(player) {
            @Override
            public boolean askActivationCost(Component component, Resource resource, int quantity) {
                return false;
            }
        };
        player.bindController(controller);

        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        EnumMap<Direction, Float> firepower = new EnumMap<>(Direction.class);
        firepower.put(Direction.UP, 2.0f);

        Cannon cannon = new Cannon("C", connectors, firepower, 1);

        assertEquals(0f, cannon.getFirepower(player));
    }

    @Test
    void testGetRequiredCharge() {
        Cannon cannon = new Cannon("C", new EnumMap<>(Direction.class), new EnumMap<>(Direction.class), 2);
        assertEquals(2, cannon.getRequiredCharge());
    }

    @Test
    void testCheckSpecificConstraints_Valid() {
        Cannon cannon = new Cannon("C", new EnumMap<>(Direction.class), new EnumMap<>(Direction.class), 1);
        cannon.connect(1, 1);

        Tile[][] tiles = new Tile[3][3];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                tiles[i][j] = new BuildingTile(i, j);
            }
        }

        tiles[1][1].addComponent(tiles, cannon, true); // Nessun componente davanti
        cannon.checkSpecificConstraints(tiles);
        assertTrue(tiles[1][1].isValid());
    }

    @Test
    void testCheckSpecificConstraints_Invalid() {
        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        EnumMap<Direction, Float> firepower = new EnumMap<>(Direction.class);
        firepower.put(Direction.RIGHT, 2.5f);

        Cannon cannon = new Cannon("C", connectors, firepower, 1);
        cannon.connect(1, 1);

        Cannon neighbor = new Cannon("C2", connectors, firepower, 1);
        neighbor.connect(1, 2);

        Tile[][] tiles = new Tile[3][3];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                tiles[i][j] = new BuildingTile(i, j);
            }
        }

        tiles[1][1].addComponent(tiles, cannon, true);
        tiles[1][2].addComponent(tiles, neighbor, true); // Componente davanti
        cannon.rotate(Direction.RIGHT);
        cannon.checkSpecificConstraints(tiles);
        assertAll(
                () -> assertFalse(tiles[1][1].isValid()),
                () -> assertFalse(tiles[1][2].isValid())
        );
    }

    @Test
    void testActivate_AlwaysActive() {
        Player player = new Player(null, null);
        PlayerController controller = new PlayerController(player);
        player.bindController(controller);

        Cannon cannon = new Cannon("C", new EnumMap<>(Direction.class), new EnumMap<>(Direction.class), 0); // requiredCharge = 0

        assertTrue(cannon.activate(player));
    }

    @Test
    void testActivate_WithActivationAccepted() {
        Player player = new Player(null, null);
        PlayerController controller = new PlayerController(player);
        player.bindController(controller);

        Cannon cannon = new Cannon("C", new EnumMap<>(Direction.class), new EnumMap<>(Direction.class), 1);
        Tile[][] tiles = createSpaceshipTiles();
        player.setSpaceship(new Spaceship(0, 0, tiles, "icon"));
        player.getSpaceship().getTiles()[1][1].addComponent(player.getSpaceship().getTiles(), cannon, true);

        assertTrue(cannon.activate(player));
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

        Cannon cannon = new Cannon("C", new EnumMap<>(Direction.class), new EnumMap<>(Direction.class), 1);

        assertFalse(cannon.activate(player));
    }

    @Test
    void testTestTypeWithCannonVisitor() {
        Cannon cannon = new Cannon("C", new EnumMap<>(Direction.class), new EnumMap<>(Direction.class), 1);
        CannonVisitor visitor = new CannonVisitor();
        assertTrue(cannon.testType(visitor));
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
        // Setup connettori
        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        for (Direction dir : Direction.values()) {
            connectors.put(dir, new Connector(ConnectorType.SINGLE));
        }

        // Setup firepower
        EnumMap<Direction, Float> firepower = new EnumMap<>(Direction.class);
        firepower.put(Direction.UP, 1.5f);
        firepower.put(Direction.RIGHT, 2.0f);

        Cannon original = new Cannon("C", connectors, firepower, 0); // always active
        original.rotate(Direction.UP); // orienta in UP

        Cannon copy = (Cannon) original.copy();
        copy.rotate(Direction.UP); // anche la copia deve avere stessa direzione

        Player dummyPlayer = new Player(null, null);
        dummyPlayer.bindController(new PlayerController(dummyPlayer)); // safe default

        // Verifiche
        assertNotSame(original, copy);
        assertEquals(original.getName(), copy.getName());
        assertEquals(original.getIcon(), copy.getIcon());
        assertEquals(original.getRequiredCharge(), copy.getRequiredCharge());
        assertEquals(original.getFirepower(dummyPlayer), copy.getFirepower(dummyPlayer));

        // Connettori
        assertEquals(original.getConnectors().keySet(), copy.getConnectors().keySet());
        for (Direction dir : Direction.values()) {
            assertEquals(
                    original.getConnectors().get(dir).getType(),
                    copy.getConnectors().get(dir).getType()
            );
        }
    }


}
