package it.polimi.ingsw.psp52.controller.spaceshipvisitors;

import it.polimi.ingsw.psp52.model.components.BatteryUnit;

public class BatteryUnitVisitor extends ComponentVisitor {
    @Override
    public boolean isBatteryUnit(BatteryUnit batteryUnit) {
        return true;
    }
}
