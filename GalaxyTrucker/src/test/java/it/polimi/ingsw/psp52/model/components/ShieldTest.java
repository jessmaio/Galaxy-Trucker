package it.polimi.ingsw.psp52.model.components;
import it.polimi.ingsw.psp52.controller.server.PlayerController;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.CannonVisitor;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.ShieldVisitor;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.resources.Resource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ShieldTest {
    Shield noChargeShield;
    Shield shield;

    @BeforeEach
    void setUp() {
        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        Set<Direction> directions = new HashSet<>();
        directions.add(Direction.UP);
        directions.add(Direction.RIGHT);

        noChargeShield = new Shield("S", connectors, directions, 0);
        shield = new Shield("S", connectors, directions, 1); // requiredCharge = 0
    }

    @Test
    void testShielded_AlwaysActive() {
        assertTrue(noChargeShield.isShielded(Direction.UP));
    }

    @Test
    void testShielded_Accepted() {
        shield.setActive(true);
        assertTrue(shield.isShielded(Direction.UP));
    }

    @Test
    void testShielded_Refused() {
        assertFalse(shield.isShielded(Direction.UP));
    }

    @Test
    void testActivate_DirectionNotShielded() {
        assertFalse(noChargeShield.isShielded(Direction.DOWN));
    }

    @Test
    void testTestTypeWithShieldVisitor() {
        ShieldVisitor visitor = new ShieldVisitor();
        assertTrue(noChargeShield.testType(visitor));
        assertTrue(shield.testType(visitor));
    }

    @Test
    void testTestTypeWithWrongVisitor() {
        CannonVisitor visitor = new CannonVisitor();

        assertFalse(visitor.visit(noChargeShield));
        assertFalse(visitor.visit(shield));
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
