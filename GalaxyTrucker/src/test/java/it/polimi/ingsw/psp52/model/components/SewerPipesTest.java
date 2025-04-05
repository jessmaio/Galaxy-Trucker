package it.polimi.ingsw.psp52.model.components;

import it.polimi.ingsw.psp52.controller.visitors.CannonVisitor;
import it.polimi.ingsw.psp52.model.Direction;
import it.polimi.ingsw.psp52.controller.visitors.ComponentVisitor;
import it.polimi.ingsw.psp52.model.components.Connector;
import it.polimi.ingsw.psp52.model.components.SewerPipes;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;

import static org.junit.jupiter.api.Assertions.*;

class SewerPipesTest {

    @Test
    void testConstructorAndGetters() {
        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        SewerPipes pipes = new SewerPipes("icon", Direction.RIGHT, connectors);

        assertEquals("Sewer Pipes", pipes.getName());
        assertEquals("icon", pipes.getIcon());
        assertEquals(Direction.RIGHT, pipes.getOrientation());
        assertEquals(connectors, pipes.getConnectors());
    }



    @Test
    void testTestTypeWithWrongVisitor() {
        SewerPipes pipes = new SewerPipes("icon", Direction.UP, new EnumMap<>(Direction.class));
        CannonVisitor visitor = new CannonVisitor();

        assertFalse(visitor.visit(pipes));
    }
}
