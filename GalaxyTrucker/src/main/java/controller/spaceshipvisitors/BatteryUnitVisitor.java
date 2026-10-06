package controller.spaceshipvisitors;

import model.components.BatteryUnit;

public class BatteryUnitVisitor extends ComponentVisitor {
    @Override
    public boolean isBatteryUnit(BatteryUnit batteryUnit) {
        return true;
    }
}
