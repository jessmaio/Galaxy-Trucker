package it.polimi.ingsw.psp52.model.components;

import it.polimi.ingsw.psp52.controller.visitors.BatteryUnitVisitor;
import it.polimi.ingsw.psp52.controller.visitors.CannonVisitor;
import it.polimi.ingsw.psp52.model.Direction;
import it.polimi.ingsw.psp52.model.components.BatteryUnit;
import it.polimi.ingsw.psp52.model.components.Connector;
import it.polimi.ingsw.psp52.model.resources.Battery;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BatteryUnitTest {

    @Test
    void testGetMaxCapacity() {
        BatteryUnit batteryUnit = new BatteryUnit("B", Direction.UP, new EnumMap<>(Direction.class), 3);
        assertEquals(3, batteryUnit.getMaxCapacity());
    }

    @Test
    void testAddBattery_Success() {
        BatteryUnit batteryUnit = new BatteryUnit("B", Direction.UP, new EnumMap<>(Direction.class), 2);
        Battery battery = new Battery();

        assertTrue(batteryUnit.addBattery(battery));
        List<Battery> stored = batteryUnit.getBatteries();
        assertEquals(1, stored.size());
        assertEquals(battery, stored.get(0));
    }

    @Test
    void testAddBattery_FullCapacity() {
        BatteryUnit batteryUnit = new BatteryUnit("B", Direction.UP, new EnumMap<>(Direction.class), 1);
        batteryUnit.addBattery(new Battery());

        assertFalse(batteryUnit.addBattery(new Battery())); // dovrebbe fallire
        assertEquals(1, batteryUnit.getBatteries().size());
    }

    @Test
    void testRemoveBattery_ValidIndex() {
        BatteryUnit batteryUnit = new BatteryUnit("B", Direction.UP, new EnumMap<>(Direction.class), 2);
        Battery battery = new Battery();
        batteryUnit.addBattery(battery);

        Battery removed = batteryUnit.removeBattery(0);
        assertEquals(battery, removed);
        assertEquals(0, batteryUnit.getBatteries().size());
    }

    @Test
    void testRemoveBattery_InvalidIndex() {
        BatteryUnit batteryUnit = new BatteryUnit("B", Direction.UP, new EnumMap<>(Direction.class), 2);

        assertNull(batteryUnit.removeBattery(-1));
        assertNull(batteryUnit.removeBattery(5));
    }

    @Test
    void testRemoveBattery_EmptySlot() {
        BatteryUnit batteryUnit = new BatteryUnit("B", Direction.UP, new EnumMap<>(Direction.class), 2);

        assertNull(batteryUnit.removeBattery(0)); // nessuna batteria
    }

    @Test
    void testTestTypeWithCorrectVisitor() {
        BatteryUnit batteryUnit = new BatteryUnit("B", Direction.DOWN, new EnumMap<>(Direction.class), 2);
        BatteryUnitVisitor visitor = new BatteryUnitVisitor();

        assertTrue(batteryUnit.testType(visitor));
    }

    @Test
    void testTestTypeWithWrongVisitor() {
        BatteryUnit batteryUnit = new BatteryUnit("B", Direction.DOWN, new EnumMap<>(Direction.class), 2);
        CannonVisitor visitor = new CannonVisitor();

        assertFalse(visitor.visit(batteryUnit));
    }
}
