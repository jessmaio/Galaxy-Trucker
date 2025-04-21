package it.polimi.ingsw.psp52.model.components;


import it.polimi.ingsw.psp52.controller.spaceshipvisitors.EngineVisitor;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.resources.Resource;
import org.junit.jupiter.api.Test;
import it.polimi.ingsw.psp52.controller.server.PlayerController;




import java.util.EnumMap;

import static org.junit.jupiter.api.Assertions.*;

class EngineTest {


    @Test
    void testGetEnginePower() {
        Player player = new Player(null, null);
        PlayerController controller = new PlayerController(player);
        Engine engine = new Engine("E", new EnumMap<>(Direction.class), 2, 1);
        player.bindController(controller);
        player.setSpaceship(new Spaceship(0, 0, createSpaceshipTiles(), ""));
        player.getSpaceship().getTiles()[1][1].addComponent(player.getSpaceship().getTiles(), engine, true);
        assertEquals(2, engine.getEnginePower(player));
    }

    @Test
    void testGetEnginePower_WhenActivationFails() {
        Player player = new Player(null, null);
        PlayerController controller = new PlayerController(player) {
            @Override
            public boolean askActivationCost(Component component, Resource resource, int quantity) {
                return false;
            }
        };
        player.bindController(controller);
        Engine engine = new Engine("E", new EnumMap<>(Direction.class), 2, 1);
        assertEquals(0, engine.getEnginePower(player));
    }



    @Test
    void testGetRequiredCharge() {
        Engine engine = new Engine("E", new EnumMap<>(Direction.class), 5, 1);
        assertEquals(1, engine.getRequiredCharge());
    }


    @Test
    void testCheckSpecificConstraints_Valid() { // engine orientato correttamente e nessun componente sotto
        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        Engine engine = new Engine("E", connectors, 2, 1);
        engine.connect(1, 1);

        Tile[][] tiles = createSpaceshipTiles();

        tiles[1][1].addComponent(tiles, engine, true);
        engine.checkSpecificConstraints(tiles);

        assertTrue(tiles[1][1].isValid());
    }

    @Test
    void testCheckSpecificConstraints_Invalid_WrongOrientation() { // engine orientato in modo errato
        Engine engine = new Engine("E", new EnumMap<>(Direction.class), 2, 1);
        Tile[][] tiles = createSpaceshipTiles();
        tiles[1][1].addComponent(tiles, engine, true);
        tiles[1][1].getComponent().rotate(Direction.LEFT);
        engine.checkSpecificConstraints(tiles);
        assertFalse(tiles[1][1].isValid());
    }

    @Test
    void testCheckSpecificConstraints_Invalid_ComponentBehind() { // engine orientato correttamente ma con un componente sotto
        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        Engine engine = new Engine("E", connectors, 2, 1);
        engine.connect(1, 1);

        Component obstacle = new Engine("Obstacle", connectors, 1, 0);
        obstacle.connect(2, 1);

        Tile[][] tiles = createSpaceshipTiles();

        tiles[1][1].addComponent(tiles, engine, true);
        tiles[2][1].addComponent(tiles, obstacle, true);
        engine.checkSpecificConstraints(tiles);

        assertAll(
                () -> assertFalse(tiles[1][1].isValid()),
                () -> assertFalse(tiles[2][1].isValid())
        );
    }

    @Test
    void testActivate_AlwaysActive() {
        Player player = new Player(null, null);
        PlayerController controller = new PlayerController(player);

        Engine engine = new Engine("E", new EnumMap<>(Direction.class), 2, 0);
        player.bindController(controller);

        assertTrue(engine.activate(player));
    }


    @Test
    void testActivate_WithActivationAccepted() {
        Player player = new Player(null, null);
        PlayerController controller = new PlayerController(player);

        Engine engine = new Engine("E", new EnumMap<>(Direction.class), 2, 1);
        player.bindController(controller);
        Tile[][] tiles = createSpaceshipTiles();
        player.setSpaceship(new Spaceship(0, 0, tiles, "icon"));
        player.getSpaceship().getTiles()[1][1].addComponent(player.getSpaceship().getTiles(), engine, true);

        assertTrue(engine.activate(player));
    }

    @Test
    void testActivate_NoActivation() {
        Player player = new Player(null, null);

        PlayerController controller = new PlayerController(player) {
            @Override
            public boolean askActivationCost(Component component, Resource resource, int quantity) {
                return false;
            }
        };
        player.bindController(controller);
        Engine engine = new Engine("E", new EnumMap<>(Direction.class), 2, 1);

        assertFalse(engine.activate(player));
    }

    @Test
    void testTestTypeWithEngineVisitor() {
        Engine engine = new Engine("E", new EnumMap<>(Direction.class), 2, 1);
        EngineVisitor visitor = new EngineVisitor();

        assertTrue(engine.testType(visitor));

    }

    @Test
    void testCopy() {
        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        for (Direction dir : Direction.values()) {
            connectors.put(dir, new Connector(ConnectorType.SINGLE));
        }

        Engine original = new Engine("E", connectors, 3, 0); // always active
        Engine copy = (Engine) original.copy();

        assertNotSame(original, copy);
        assertEquals(original.getRequiredCharge(), copy.getRequiredCharge());
        assertEquals(original.getName(), copy.getName());
        assertEquals(original.getIcon(), copy.getIcon());
        assertEquals(original.getConnectors().keySet(), copy.getConnectors().keySet());

        for (Direction dir : Direction.values()) {
            assertEquals(
                    original.getConnectors().get(dir).getType(),
                    copy.getConnectors().get(dir).getType()
            );
        }

        Player dummyPlayer = new Player(null, null);
        assertEquals(original.getEnginePower(dummyPlayer), copy.getEnginePower(dummyPlayer));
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

