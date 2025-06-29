package it.polimi.ingsw.psp52.model.components;

import it.polimi.ingsw.psp52.controller.spaceshipvisitors.BatteryUnitVisitor;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.CannonVisitor;
import it.polimi.ingsw.psp52.model.Direction;
import it.polimi.ingsw.psp52.model.resources.Battery;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BatteryUnitTest {

    @Test
    void testGetMaxCapacity() {
        BatteryUnit batteryUnit = new BatteryUnit("B", new EnumMap<>(Direction.class), 3);
        assertEquals(3, batteryUnit.getMaxCapacity());
    }

    @Test
    void testAddBattery_Success() {
        BatteryUnit batteryUnit = new BatteryUnit("B", new EnumMap<>(Direction.class), 2);
        Battery battery = new Battery();

        assertTrue(batteryUnit.addBattery(battery, 0));
        List<Battery> stored = batteryUnit.getBatteries();
        assertEquals(1, stored.size());
        assertEquals(battery, stored.getFirst());
    }

    @Test
    void testRemoveBattery_ValidIndex() {
        BatteryUnit batteryUnit = new BatteryUnit("B", new EnumMap<>(Direction.class), 2);
        Battery battery = new Battery();
        batteryUnit.addBattery(battery, 0);

        Battery removed = batteryUnit.removeBattery(0);
        assertEquals(battery, removed);
        assertEquals(0, batteryUnit.getBatteries().size());
    }

    @Test
    void testAddBattery_OccupiedIndex() {
        BatteryUnit batteryUnit = new BatteryUnit("B", new EnumMap<>(Direction.class), 1);
        batteryUnit.addBattery(new Battery(), 0);

        assertFalse(batteryUnit.addBattery(new Battery(), 0)); // dovrebbe fallire
        assertEquals(1, batteryUnit.getBatteries().size());
    }

    @Test
    void testRemoveBattery_InvalidIndex() {
        BatteryUnit batteryUnit = new BatteryUnit("B", new EnumMap<>(Direction.class), 2);

        assertNull(batteryUnit.removeBattery(-1));
        assertNull(batteryUnit.removeBattery(5));
    }

    @Test
    void testRemoveBattery_EmptySlot() {
        BatteryUnit batteryUnit = new BatteryUnit("B", new EnumMap<>(Direction.class), 2);

        assertNull(batteryUnit.removeBattery(0)); // nessuna batteria
    }

    @Test
    void testTestTypeWithCorrectVisitor() {
        BatteryUnit batteryUnit = new BatteryUnit("B", new EnumMap<>(Direction.class), 2);
        BatteryUnitVisitor visitor = new BatteryUnitVisitor();

        assertTrue(batteryUnit.testType(visitor));
    }

    @Test
    void testTestTypeWithWrongVisitor() {
        BatteryUnit batteryUnit = new BatteryUnit("B", new EnumMap<>(Direction.class), 2);
        CannonVisitor visitor = new CannonVisitor();

        assertFalse(visitor.visit(batteryUnit));
    }

    @Test
    void testCopy() {
        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        for (Direction dir : Direction.values()) {
            connectors.put(dir, new Connector(ConnectorType.SINGLE));
        }

        BatteryUnit original = new BatteryUnit("B", connectors, 3);
        original.addBattery(new Battery(), 0);

        BatteryUnit copy = (BatteryUnit) original.copy();

        assertNotSame(original, copy);
        assertEquals(original.getMaxCapacity(), copy.getMaxCapacity());
        assertEquals(original.getName(), copy.getName());
        assertEquals(original.getConnectors().keySet(), copy.getConnectors().keySet());

        for (Direction dir : Direction.values()) {
            assertEquals(
                    original.getConnectors().get(dir).getType(),
                    copy.getConnectors().get(dir).getType()
            );
        }

        for (int i = 0; i < original.getBatteries().size(); i++) {
            assertNotSame(original.getBatteries().get(i), copy.getBatteries().get(i));
        }
    }
}
