package it.polimi.ingsw.psp52.model.components;

import it.polimi.ingsw.psp52.model.Direction;
import it.polimi.ingsw.psp52.model.resources.Battery;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.ComponentVisitor;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Objects;

public class BatteryUnit extends Component {
    private final int maxCapacity;
    private final Battery[] batteries;

    public BatteryUnit(String icon,
                       EnumMap<Direction, Connector> connectors,
                       int maxCapacity) {
        super("Battery Unit", icon, connectors);
        this.maxCapacity = maxCapacity;
        this.batteries = new Battery[maxCapacity];
    }

    private BatteryUnit(BatteryUnit batteryUnit) {
        super(batteryUnit);
        this.maxCapacity = batteryUnit.maxCapacity;
        this.batteries = new Battery[batteryUnit.maxCapacity];
    }

    @Override
    public Component copy() {
        BatteryUnit copy = new BatteryUnit(this);
        for (int i = 0; i < maxCapacity; i++) {
            if (batteries[i] != null) {
                copy.batteries[i] = batteries[i].copy();
            }
        }
        return copy;
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }

    /**
     * Gets all the non-null batteries stored in this battery unit.
     * @return          a list of the non-null batteries stored in this battery unit
     */
    public List<Battery> getBatteries() {
        return Arrays.stream(batteries).filter(Objects::nonNull).toList();
    }

    /**
     * Gets the battery in the specified {@code slot}.
     * @param slot      the specified battery unit's slot
     * @return          the battery if present, null if {@code slot} is out of bounds or if the slot is empty
     */
    public Battery getBattery(int slot) {
        if (slot < 0 || slot >= maxCapacity) {
            return null;
        }
        return batteries[slot];
    }

    /**
     * Adds {@code battery} to the specified storage {@code slot}.
     * @param battery   the battery to add
     * @param slot      the specified battery unit's slot
     * @return          true if the add operation has been successful (the slot is valid and empty), false otherwise
     */
    public boolean addBattery(Battery battery, int slot) {
        if (slot < 0 || slot >= batteries.length) {
            return false;
        }
        if (batteries[slot] == null) {
            batteries[slot] = battery;
            return true;
        }
        return false;
    }

    /**
     * Removes the battery from the specified storage {@code slot}.
     * @param slot      the specified battery unit's slot
     * @return          the removed battery if the slot is valid and the battery is present, otherwise null
     */
    public Battery removeBattery(int slot) {
        if (slot < 0 || slot >= batteries.length) {
            return null;
        }
        if (batteries[slot] != null) {
            Battery battery = batteries[slot];
            batteries[slot] = null;
            return battery;
        }
        return null;
    }

    @Override
    public boolean testType(ComponentVisitor visitor) {
        return visitor.isBatteryUnit(this);
    }
}
