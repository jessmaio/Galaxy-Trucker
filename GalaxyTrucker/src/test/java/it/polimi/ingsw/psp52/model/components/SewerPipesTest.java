package it.polimi.ingsw.psp52.model.components;

import it.polimi.ingsw.psp52.controller.spaceshipvisitors.CannonVisitor;
import it.polimi.ingsw.psp52.model.Direction;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;

import static org.junit.jupiter.api.Assertions.*;

class SewerPipesTest {

    @Test
    void testConstructorAndGetters() {
        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        SewerPipes pipes = new SewerPipes("icon", connectors);

        assertEquals("Sewer Pipes", pipes.getName());
        assertEquals("icon", pipes.getIcon());
        assertEquals(Direction.UP, pipes.getOrientation());
        assertEquals(connectors, pipes.getConnectors());
    }



    @Test
    void testTestTypeWithWrongVisitor() {
        SewerPipes pipes = new SewerPipes("icon", new EnumMap<>(Direction.class));
        CannonVisitor visitor = new CannonVisitor();

        assertFalse(visitor.visit(pipes));
    }
}
