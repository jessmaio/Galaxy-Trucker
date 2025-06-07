package it.polimi.ingsw.psp52.model.components;

import it.polimi.ingsw.psp52.model.Direction;
import it.polimi.ingsw.psp52.model.resources.CrewType;
import org.junit.jupiter.api.Test;
import java.util.EnumMap;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.CannonVisitor;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.LifeSupportSystemVisitor;

import static org.junit.jupiter.api.Assertions.*;

class LifeSupportSystemTest {
    // Test the constructor
    @Test
    void testConstructor() {
        LifeSupportSystem lifeSupportSystem = new LifeSupportSystem("icon", new EnumMap<>(Direction.class), CrewType.BROWN_ALIEN);

        assertEquals("Life Support System", lifeSupportSystem.getName());
        assertEquals("icon", lifeSupportSystem.getIcon());
        assertEquals(Direction.UP, lifeSupportSystem.getOrientation());

        EnumMap<Direction, Connector> connectors = lifeSupportSystem.getConnectors();
        assertEquals(4, connectors.size());
        for (Direction d : Direction.values()) {
            assertNotNull(connectors.get(d), "Connector for " + d + " should not be null");
        }

        assertEquals(CrewType.BROWN_ALIEN, lifeSupportSystem.getAlienType());
    }


    @Test
    void testGetAlienType() {
        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        LifeSupportSystem lifeSupport = new LifeSupportSystem("L", connectors, CrewType.BROWN_ALIEN);

        assertEquals(CrewType.BROWN_ALIEN, lifeSupport.getAlienType());
    }

    @Test
    void testTestTypeWithCorrectVisitor() {
        LifeSupportSystem lifeSupport = new LifeSupportSystem("L", new EnumMap<>(Direction.class), CrewType.PURPLE_ALIEN);
        LifeSupportSystemVisitor visitor = new LifeSupportSystemVisitor();

        assertTrue(lifeSupport.testType(visitor));
    }

    @Test
    void testTestTypeWithWrongVisitor() {
        LifeSupportSystem lifeSupport = new LifeSupportSystem("L", new EnumMap<>(Direction.class), CrewType.PURPLE_ALIEN);
        CannonVisitor visitor = new CannonVisitor();

        assertFalse(visitor.visit(lifeSupport));
    }

    @Test
    void testCopy() {
        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        for (Direction dir : Direction.values()) {
            connectors.put(dir, new Connector(ConnectorType.SINGLE));
        }

        LifeSupportSystem original = new LifeSupportSystem("LSS", connectors, CrewType.PURPLE_ALIEN);
        LifeSupportSystem copy = (LifeSupportSystem) original.copy();

        assertNotSame(original, copy);
        assertEquals(original.getName(), copy.getName());
        assertEquals(original.getIcon(), copy.getIcon());
        assertEquals(original.getAlienType(), copy.getAlienType());
        assertEquals(original.getConnectors().keySet(), copy.getConnectors().keySet());

        for (Direction dir : Direction.values()) {
            assertEquals(
                    original.getConnectors().get(dir).getType(),
                    copy.getConnectors().get(dir).getType()
            );
        }
    }


}