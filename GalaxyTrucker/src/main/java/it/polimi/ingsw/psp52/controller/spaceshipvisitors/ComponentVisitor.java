package it.polimi.ingsw.psp52.controller.spaceshipvisitors;

import it.polimi.ingsw.psp52.model.components.*;

public abstract class ComponentVisitor {
    public boolean isDefault(Component component) {
        return false;
    }

    public boolean isCannon(Cannon cannon) {
        return false;
    }

    public boolean isEngine(Engine engine) {
        return false;
    }

    public boolean isShield(Shield shield) {
        return false;
    }

    public boolean isCargoHold(CargoHold cargoHold) {
        return false;
    }

    public boolean isCabin(Cabin cabin) {
        return false;
    }

    public boolean isBatteryUnit(BatteryUnit batteryUnit) {
        return false;
    }

    public boolean isLifeSupportSystem(LifeSupportSystem lss) {
        return false;
    }

    public boolean visit(Component component) {
        return component.testType(this);
    }
}
