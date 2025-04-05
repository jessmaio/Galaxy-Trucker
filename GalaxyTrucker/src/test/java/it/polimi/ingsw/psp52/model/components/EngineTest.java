package it.polimi.ingsw.psp52.model.components;


import it.polimi.ingsw.psp52.controller.visitors.CannonVisitor;
import it.polimi.ingsw.psp52.controller.visitors.EngineVisitor;
import it.polimi.ingsw.psp52.model.Direction;
import it.polimi.ingsw.psp52.model.Tile;
import it.polimi.ingsw.psp52.model.Player;
import it.polimi.ingsw.psp52.model.BuildingTile;
import it.polimi.ingsw.psp52.model.resources.Resource;
import org.junit.jupiter.api.Test;
import it.polimi.ingsw.psp52.controller.PlayerController;




import java.util.EnumMap;

import static org.junit.jupiter.api.Assertions.*;

class EngineTest {


    @Test
    void testGetEnginePower() {
        Player player = new Player(null, null, 0, 0, 0, 0, 0, "icon");
        PlayerController controller = new PlayerController(player);
        Engine engine = new Engine("E", Direction.UP, new EnumMap<>(Direction.class), 2, 1);
        player.bindController(controller);
        assertEquals(2, engine.getEnginePower(player));
    }

    @Test
    void testGetEnginePower_WhenActivationFails() {
        Player player = new Player(null, null, 0, 0, 0, 0, 0, "icon");
        PlayerController controller = new PlayerController(player) {
            @Override
            public boolean askActivationCost(Component component, Resource resource, int quantity) {
                return false;
            }
        };
        player.bindController(controller);
        Engine engine = new Engine("E", Direction.UP, new EnumMap<>(Direction.class), 2, 1);
        assertEquals(0, engine.getEnginePower(player));
    }



    @Test
    void testGetRequiredCharge() {
        Engine engine = new Engine("E", Direction.DOWN, new EnumMap<>(Direction.class), 5, 1);
        assertEquals(1, engine.getRequiredCharge());
    }


    @Test
    void testCheckSpecificConstraints_Valid() { // engine orientato correttamente e nessun componente sotto
        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        Engine engine = new Engine("E", Direction.DOWN, connectors, 2, 1);
        engine.connect(1, 1);

        Tile[][] tiles = new Tile[3][3];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                tiles[i][j] = new BuildingTile(i, j);
            }
        }

      tiles[1][1].addComponent(tiles, engine, true);


        assertTrue(engine.checkSpecificConstraints(tiles));
    }

    @Test
    void testCheckSpecificConstraints_Invalid_WrongOrientation() { // engine orientato in modo errato
        Engine engine = new Engine("E", Direction.LEFT, new EnumMap<>(Direction.class), 2, 1);
        assertFalse(engine.checkSpecificConstraints(new Tile[2][2]));
    }

    @Test
    void testCheckSpecificConstraints_Invalid_ComponentBehind() { // engine orientato correttamente ma con un componente sotto
        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        Engine engine = new Engine("E", Direction.DOWN, connectors, 2, 1);
        engine.connect(1, 1);

        Component obstacle = new Engine("Obstacle", Direction.UP, connectors, 1, 0);
        obstacle.connect(2, 1);

        Tile[][] tiles = new Tile[3][3];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                tiles[i][j] = new BuildingTile(i, j);
            }
        }

         tiles[1][1].addComponent(tiles, engine, true);
         tiles[2][1].addComponent(tiles, obstacle, true);

        assertFalse(engine.checkSpecificConstraints(tiles));
    }

    @Test
    void testActivate_AlwaysActive() {
        Player player = new Player(null, null, 0, 0, 0, 0, 0, "icon");
        PlayerController controller = new PlayerController(player);

        Engine engine = new Engine("E", Direction.DOWN, new EnumMap<>(Direction.class), 2, 0);
        player.bindController(controller);

        assertTrue(engine.activate(player));
    }


    @Test
    void testActivate_WithActivationAccepted() {
        Player player = new Player(null, null, 0, 0, 0, 0, 0, "icon");
        PlayerController controller = new PlayerController(player);

        Engine engine = new Engine("E", Direction.DOWN, new EnumMap<>(Direction.class), 2, 1);
        player.bindController(controller);

        assertTrue(engine.activate(player));
    }

    @Test
    void testActivate_NoActivation() {
        Player player = new Player(null, null, 0, 0, 0, 0, 0, "icon");

        PlayerController controller = new PlayerController(player) {
            @Override
            public boolean askActivationCost(Component component, Resource resource, int quantity) {
                return false;
            }
        };
        player.bindController(controller);
        Engine engine = new Engine("E", Direction.DOWN, new EnumMap<>(Direction.class), 2, 1);

        assertFalse(engine.activate(player));
    }

    @Test
    void testTestTypeWithEngineVisitor() {
        Engine engine = new Engine("E", Direction.DOWN, new EnumMap<>(Direction.class), 2, 1);
        EngineVisitor visitor = new EngineVisitor();

        assertTrue(engine.testType(visitor));

    }


    void testTestTypeWithWrongVisitor() {
        Engine engine = new Engine("E", Direction.DOWN, new EnumMap<>(Direction.class), 2, 1);
        CannonVisitor visitor = new CannonVisitor();
        assertFalse(visitor.visit(engine));
    }






}

