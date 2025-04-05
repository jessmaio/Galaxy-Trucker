package it.polimi.ingsw.psp52.model.components;

import it.polimi.ingsw.psp52.model.Direction;
import it.polimi.ingsw.psp52.model.resources.Battery;
import it.polimi.ingsw.psp52.controller.visitors.ComponentVisitor;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Objects;

public class BatteryUnit extends Component {
    private final int maxCapacity;
    private int capacity;
    private final Battery[] batteries;

    public BatteryUnit(String icon,
                       Direction orientation,
                       EnumMap<Direction, Connector> connectors,
                       int maxCapacity) {
        super("Battery Unit", icon, orientation, connectors);
        this.maxCapacity = maxCapacity;
        this.capacity = 0;
        this.batteries = new Battery[maxCapacity];
    }

    private BatteryUnit(BatteryUnit batteryUnit) {
        super(batteryUnit);
        this.maxCapacity = batteryUnit.maxCapacity;
        this.capacity = 0;
        this.batteries = new Battery[batteryUnit.maxCapacity];
    }

    @Override
    public Component copy() {
        return new BatteryUnit(this);
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }

    public List<Battery> getBatteries() {
        return Arrays.stream(batteries).filter(Objects::nonNull).toList();
    }

    public boolean addBattery(Battery battery) {
        if (capacity < maxCapacity) {
            for (int i = 0; i < maxCapacity; i++) {
                if (batteries[i] == null) {
                    batteries[i] = battery;
                    capacity++;
                    return true;
                }
            }
        }
        return false;
    }

    public Battery removeBattery(int index) {
        if (index < 0 || index >= batteries.length) {
            return null;
        }
        if (batteries[index] != null) {
            Battery battery = batteries[index];
            batteries[index] = null;
            capacity--;
            return battery;
        }
        return null;
    }

    @Override
    public boolean testType(ComponentVisitor visitor) {
        return visitor.isBatteryUnit(this);
    }
}
