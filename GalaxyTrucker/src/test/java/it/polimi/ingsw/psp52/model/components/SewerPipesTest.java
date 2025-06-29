package it.polimi.ingsw.psp52.model.components;

import it.polimi.ingsw.psp52.controller.spaceshipvisitors.CannonVisitor;
import it.polimi.ingsw.psp52.model.Direction;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;

import static org.junit.jupiter.api.Assertions.*;

class SewerPipesTest {

    @Test
    void testConstructorAndGetters() {
        SewerPipes pipes = new SewerPipes("icon", new EnumMap<>(Direction.class));

        assertEquals("Sewer Pipes", pipes.getName());
        assertEquals("icon", pipes.getIcon());
        assertEquals(Direction.UP, pipes.getOrientation());
        assertEquals(4, pipes.getConnectors().size());
        for (Direction dir : Direction.values()) {
            assertNotNull(pipes.getConnectors().get(dir));
        }
    }



    @Test
    void testTestTypeWithWrongVisitor() {
        SewerPipes pipes = new SewerPipes("icon", new EnumMap<>(Direction.class));
        CannonVisitor visitor = new CannonVisitor();

        assertFalse(visitor.visit(pipes));
    }

    @Test
    void testCopy() {
        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        for (Direction dir : Direction.values()) {
            connectors.put(dir, new Connector(ConnectorType.SINGLE));
        }

        SewerPipes original = new SewerPipes("SP", connectors);
        SewerPipes copy = (SewerPipes) original.copy();

        assertNotSame(original, copy);
        assertEquals(original.getName(), copy.getName());
        assertEquals(original.getIcon(), copy.getIcon());
        assertEquals(original.getOrientation(), copy.getOrientation());
        assertEquals(original.getConnectors().keySet(), copy.getConnectors().keySet());

        for (Direction dir : Direction.values()) {
            assertEquals(
                    original.getConnectors().get(dir).getType(),
                    copy.getConnectors().get(dir).getType()
            );
        }
    }

}
