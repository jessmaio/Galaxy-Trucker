package it.polimi.ingsw.psp52.model.components;

import it.polimi.ingsw.psp52.controller.spaceshipvisitors.CargoHoldVisitor;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.CannonVisitor;
import it.polimi.ingsw.psp52.model.Direction;
import it.polimi.ingsw.psp52.model.resources.Good;
import it.polimi.ingsw.psp52.model.resources.GoodType;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CargoHoldTest {

    @Test
    void testGetMaxCapacity() {
        CargoHold hold = new CargoHold("H", new EnumMap<>(Direction.class), "Standard", 3);
        assertEquals(3, hold.getMaxCapacity());
    }

    @Test
    void testCanStore_RejectsRed() {
        CargoHold ch = new CargoHold("H", new EnumMap<>(Direction.class), "Standard", 2);
        assertFalse(ch.canStore(GoodType.RED));
    }

    @Test
    void testCanStore_AcceptsRed() {
        CargoHold ch = new CargoHold("H", new EnumMap<>(Direction.class), "Special", 2);
        assertTrue(ch.canStore(GoodType.RED));
    }

    @Test
    void testAddGood_Success() {
        CargoHold ch = new CargoHold("H", new EnumMap<>(Direction.class), "Standard", 2);
        Good good = new Good(GoodType.BLUE);

        assertTrue(ch.addGood(good));
        List<Good> stored = ch.getGoods();
        assertEquals(1, stored.size());
        assertEquals(good, stored.getFirst());
    }

    @Test
    void testAddGood_Full() {
        CargoHold ch = new CargoHold("H", new EnumMap<>(Direction.class), "Standard", 1);
        ch.addGood(new Good(GoodType.GREEN));

        assertFalse(ch.addGood(new Good(GoodType.GREEN)));
        assertEquals(1, ch.getGoods().size());
    }

    @Test
    void testAddGood_InvalidType() {
        CargoHold ch = new CargoHold("H", new EnumMap<>(Direction.class), "Standard", 2);
        assertFalse(ch.addGood(new Good(GoodType.RED)));
    }

    @Test
    void testRemoveGood_ValidIndex() {
        CargoHold ch = new CargoHold("H", new EnumMap<>(Direction.class), "Special", 2);
        Good good = new Good(GoodType.RED);
        ch.addGood(good);

        Good removed = ch.removeGood(0);
        assertEquals(good, removed);
        assertEquals(0, ch.getGoods().size());
    }

    @Test
    void testRemoveGood_InvalidIndex() {
        CargoHold ch = new CargoHold("H", new EnumMap<>(Direction.class), "Standard", 2);
        assertNull(ch.removeGood(-1));
        assertNull(ch.removeGood(5));
    }

    @Test
    void testRemoveGood_EmptySlot() {
        CargoHold ch = new CargoHold("H", new EnumMap<>(Direction.class), "Standard", 2);
        assertNull(ch.removeGood(0));
    }

    @Test
    void testTestTypeWithCorrectVisitor() {
        CargoHold ch = new CargoHold("H", new EnumMap<>(Direction.class), "Standard", 2);
        CargoHoldVisitor visitor = new CargoHoldVisitor();

        assertTrue(ch.testType(visitor));
    }

    @Test
    void testTestTypeWithWrongVisitor() {
        CargoHold ch = new CargoHold("H", new EnumMap<>(Direction.class), "Standard", 2);
        CannonVisitor visitor = new CannonVisitor();

        assertFalse(visitor.visit(ch));
    }

    @Test
    void testCopy() {
        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        for (Direction dir : Direction.values()) {
            connectors.put(dir, new Connector(ConnectorType.SINGLE));
        }

        CargoHold original = new CargoHold("H", connectors, "Special", 3);
        original.addGood(new Good(GoodType.RED)); // valido per Special

        CargoHold copy = (CargoHold) original.copy();

        assertNotSame(original, copy);
        assertEquals(original.getMaxCapacity(), copy.getMaxCapacity());
        assertEquals(original.getName(), copy.getName());
        assertEquals(original.getIcon(), copy.getIcon());


        assertEquals(original.canStore(GoodType.RED), copy.canStore(GoodType.RED));

        //verifica la presenza delle direzioni
        assertEquals(original.getConnectors().keySet(), copy.getConnectors().keySet());
        //Per ogni direzione, controlla che il tipo di connettore sia lo stesso.
        for (Direction dir : Direction.values()) {
            assertEquals(
                    original.getConnectors().get(dir).getType(),
                    copy.getConnectors().get(dir).getType()
            );
        }


        assertTrue(copy.getGoods().isEmpty());
    }

}
