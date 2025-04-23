package it.polimi.ingsw.psp52.model.components;

import it.polimi.ingsw.psp52.controller.spaceshipvisitors.CargoHoldVisitor;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.CannonVisitor;
import it.polimi.ingsw.psp52.model.Direction;
import it.polimi.ingsw.psp52.model.resources.Good;
import it.polimi.ingsw.psp52.model.resources.GoodType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CargoHoldTest {
    CargoHold standard2;
    CargoHold standard3;
    CargoHold special1;
    CargoHold special2;

    @BeforeEach
    void setUp() {
        standard2 = new CargoHold("H", new EnumMap<>(Direction.class), "Standard", 2);
        standard3 = new CargoHold("H", new EnumMap<>(Direction.class), "Standard", 3);
        special1 = new CargoHold("H", new EnumMap<>(Direction.class), "Special", 1);
        special2 = new CargoHold("H", new EnumMap<>(Direction.class), "Special", 2);
    }

    @Test
    void testGetMaxCapacity() {
        assertEquals(2, standard2.getMaxCapacity());
        assertEquals(3, standard3.getMaxCapacity());
        assertEquals(1, special1.getMaxCapacity());
        assertEquals(2, special2.getMaxCapacity());
    }

    @Test
    void testCanStore_RejectsRed() {
        assertFalse(standard2.canStore(GoodType.RED));
        assertFalse(standard3.canStore(GoodType.RED));
    }

    @Test
    void testCanStore_AcceptsRed() {
        assertTrue(special1.canStore(GoodType.RED));
        assertTrue(special2.canStore(GoodType.RED));
    }

    @Test
    void testAddGood_Success() {
        Good good = new Good(GoodType.BLUE);

        assertTrue(standard2.addGood(good, 0));
        List<Good> stored = standard2.getGoods();
        assertEquals(1, stored.size());
        assertEquals(good, stored.getFirst());
    }

    @Test
    void testAddGood_OccupiedIndex() {
        special1.addGood(new Good(GoodType.GREEN), 0);

        assertFalse(special1.addGood(new Good(GoodType.GREEN), 0));
        assertEquals(1, special1.getGoods().size());
    }

    @Test
    void testAddGood_InvalidType() {
        assertFalse(standard2.addGood(new Good(GoodType.RED), 0));
    }

    @Test
    void testRemoveGood_ValidIndex() {
        Good good = new Good(GoodType.RED);
        special2.addGood(good, 0);

        Good removed = special2.removeGood(0);
        assertEquals(good, removed);
        assertEquals(0, special2.getGoods().size());
    }

    @Test
    void testRemoveGood_InvalidIndex() {
        assertNull(standard2.removeGood(-1));
        assertNull(standard2.removeGood(5));
    }

    @Test
    void testRemoveGood_EmptySlot() {
        assertNull(standard2.removeGood(0));
    }

    @Test
    void testTestTypeWithCorrectVisitor() {
        CargoHoldVisitor visitor = new CargoHoldVisitor();
        assertTrue(standard2.testType(visitor));
        assertTrue(standard3.testType(visitor));
        assertTrue(special1.testType(visitor));
        assertTrue(special2.testType(visitor));
    }

    @Test
    void testTestTypeWithWrongVisitor() {
        CannonVisitor visitor = new CannonVisitor();

        assertFalse(visitor.visit(standard2));
        assertFalse(visitor.visit(standard3));
        assertFalse(visitor.visit(special1));
        assertFalse(visitor.visit(special2));
    }

    @Test
    void testCopy() {
        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        for (Direction dir : Direction.values()) {
            connectors.put(dir, new Connector(ConnectorType.SINGLE));
        }

        CargoHold original = new CargoHold("H", connectors, "Special", 2);
        original.addGood(new Good(GoodType.RED), 0); // valido per Special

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

        assertEquals(original.getGoods().size(), copy.getGoods().size());
        for (int i = 0; i < original.getGoods().size(); i++) {
            assertNotSame(original.getGoods().get(i), copy.getGoods().get(i));
            assertEquals(original.getGoods().get(i).getGoodType(), copy.getGoods().get(i).getGoodType());
        }
    }
}
