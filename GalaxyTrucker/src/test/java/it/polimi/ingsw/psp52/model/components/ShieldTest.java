package it.polimi.ingsw.psp52.model.components;
import it.polimi.ingsw.psp52.controller.PlayerController;
import it.polimi.ingsw.psp52.controller.visitors.CannonVisitor;
import it.polimi.ingsw.psp52.controller.visitors.ShieldVisitor;
import it.polimi.ingsw.psp52.model.Direction;
import it.polimi.ingsw.psp52.model.Player;
import it.polimi.ingsw.psp52.model.components.Component;
import it.polimi.ingsw.psp52.model.components.Connector;
import it.polimi.ingsw.psp52.model.components.ConnectorType;
import it.polimi.ingsw.psp52.model.components.Shield;
import it.polimi.ingsw.psp52.model.resources.Resource;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;

import static org.junit.jupiter.api.Assertions.*;

class ShieldTest {

    @Test
    void testActivate_AlwaysActive() {
        Player player = new Player(null, null, 0, 0, 0, 0, 0, "icon");
        PlayerController controller = new PlayerController(player);
        player.bindController(controller);

        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        EnumMap<Direction, Boolean> directions = new EnumMap<>(Direction.class);
        directions.put(Direction.UP, true);

        Shield shield = new Shield("S", Direction.UP, connectors, directions, 0); // requiredCharge = 0

        assertTrue(shield.activate(player, Direction.UP));
    }

    @Test
    void testActivate_Accepted() {
        Player player = new Player(null, null, 0, 0, 0, 0, 0, "icon");
        PlayerController controller = new PlayerController(player);
        player.bindController(controller);

        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        EnumMap<Direction, Boolean> directions = new EnumMap<>(Direction.class);
        directions.put(Direction.UP, true);

        Shield shield = new Shield("S", Direction.UP, connectors, directions, 1);

        assertTrue(shield.activate(player, Direction.UP));
    }

    @Test
    void testActivate_Refused() {
        Player player = new Player(null, null, 0, 0, 0, 0, 0, "icon");
        PlayerController controller = new PlayerController(player) {
            @Override
            public boolean askActivationCost(Component component, Resource resource, int quantity) {
                return false;
            }
        };
        player.bindController(controller);

        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        EnumMap<Direction, Boolean> directions = new EnumMap<>(Direction.class);
        directions.put(Direction.UP, true);

        Shield shield = new Shield("S", Direction.UP, connectors, directions, 1);

        assertFalse(shield.activate(player, Direction.UP));
    }

    @Test
    void testActivate_DirectionNotShielded() {
        Player player = new Player(null, null, 0, 0, 0, 0, 0, "icon");
        PlayerController controller = new PlayerController(player);
        player.bindController(controller);

        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        EnumMap<Direction, Boolean> directions = new EnumMap<>(Direction.class);
        directions.put(Direction.LEFT, true); // UP non è presente

        Shield shield = new Shield("S", Direction.UP, connectors, directions, 1);

        assertFalse(shield.activate(player, Direction.UP));
    }

    @Test
    void testTestTypeWithShieldVisitor() {
        Shield shield = new Shield("S", Direction.DOWN, new EnumMap<>(Direction.class), new EnumMap<>(Direction.class), 1);
        ShieldVisitor visitor = new ShieldVisitor();

        assertTrue(shield.testType(visitor));
    }

    @Test
    void testTestTypeWithWrongVisitor() {
        Shield shield = new Shield("S", Direction.DOWN, new EnumMap<>(Direction.class), new EnumMap<>(Direction.class), 1);
        CannonVisitor visitor = new CannonVisitor();

        assertFalse(visitor.visit(shield));
    }
}
