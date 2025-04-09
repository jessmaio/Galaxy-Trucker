package it.polimi.ingsw.psp52.model.components;

import static org.junit.jupiter.api.Assertions.*;
import it.polimi.ingsw.psp52.model.Direction;
import it.polimi.ingsw.psp52.model.resources.CrewType;
import org.junit.jupiter.api.Test;
import java.util.EnumMap;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.CannonVisitor;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.LifeSupportSystemVisitor;



class LifeSupportSystemTest {
    // Test the constructor
    @Test
    void testConstructor() {
        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        LifeSupportSystem lifeSupportSystem = new LifeSupportSystem("icon", connectors, CrewType.BROWN_ALIEN);

        assertEquals("Life Support System", lifeSupportSystem.getName());
        assertEquals("icon", lifeSupportSystem.getIcon());
        assertEquals(Direction.UP, lifeSupportSystem.getOrientation());
        assertEquals(connectors, lifeSupportSystem.getConnectors());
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

}