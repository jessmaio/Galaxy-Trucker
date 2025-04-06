package it.polimi.ingsw.psp52.model.components;

import it.polimi.ingsw.psp52.controller.visitors.CargoHoldVisitor;
import it.polimi.ingsw.psp52.controller.visitors.CannonVisitor;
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
        CargoHold hold = new CargoHold("H", Direction.UP, new EnumMap<>(Direction.class), "Standard", 3);
        assertEquals(3, hold.getMaxCapacity());
    }

    @Test
    void testCanStore_RejectsRed() {
        CargoHold ch = new CargoHold("H", Direction.UP, new EnumMap<>(Direction.class), "Standard", 2);
        assertFalse(ch.canStore(GoodType.RED));
    }

    @Test
    void testCanStore_AcceptsRed() {
        CargoHold ch = new CargoHold("H", Direction.UP, new EnumMap<>(Direction.class), "Special", 2);
        assertTrue(ch.canStore(GoodType.RED));
    }

    @Test
    void testAddGood_Success() {
        CargoHold ch = new CargoHold("H", Direction.UP, new EnumMap<>(Direction.class), "Standard", 2);
        Good good = new Good(GoodType.BLUE);

        assertTrue(ch.addGood(good));
        List<Good> stored = ch.getGoods();
        assertEquals(1, stored.size());
        assertEquals(good, stored.getFirst());
    }

    @Test
    void testAddGood_Full() {
        CargoHold ch = new CargoHold("H", Direction.UP, new EnumMap<>(Direction.class), "Standard", 1);
        ch.addGood(new Good(GoodType.GREEN));

        assertFalse(ch.addGood(new Good(GoodType.GREEN)));
        assertEquals(1, ch.getGoods().size());
    }

    @Test
    void testAddGood_InvalidType() {
        CargoHold ch = new CargoHold("H", Direction.UP, new EnumMap<>(Direction.class), "Standard", 2);
        assertFalse(ch.addGood(new Good(GoodType.RED)));
    }

    @Test
    void testRemoveGood_ValidIndex() {
        CargoHold ch = new CargoHold("H", Direction.UP, new EnumMap<>(Direction.class), "Special", 2);
        Good good = new Good(GoodType.RED);
        ch.addGood(good);

        Good removed = ch.removeGood(0);
        assertEquals(good, removed);
        assertEquals(0, ch.getGoods().size());
    }

    @Test
    void testRemoveGood_InvalidIndex() {
        CargoHold ch = new CargoHold("H", Direction.UP, new EnumMap<>(Direction.class), "Standard", 2);
        assertNull(ch.removeGood(-1));
        assertNull(ch.removeGood(5));
    }

    @Test
    void testRemoveGood_EmptySlot() {
        CargoHold ch = new CargoHold("H", Direction.UP, new EnumMap<>(Direction.class), "Standard", 2);
        assertNull(ch.removeGood(0));
    }

    @Test
    void testTestTypeWithCorrectVisitor() {
        CargoHold ch = new CargoHold("H", Direction.UP, new EnumMap<>(Direction.class), "Standard", 2);
        CargoHoldVisitor visitor = new CargoHoldVisitor();

        assertTrue(ch.testType(visitor));
    }

    @Test
    void testTestTypeWithWrongVisitor() {
        CargoHold ch = new CargoHold("H", Direction.UP, new EnumMap<>(Direction.class), "Standard", 2);
        CannonVisitor visitor = new CannonVisitor();

        assertFalse(visitor.visit(ch));
    }
}
