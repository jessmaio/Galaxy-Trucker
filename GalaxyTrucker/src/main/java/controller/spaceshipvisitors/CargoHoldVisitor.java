package controller.spaceshipvisitors;

import model.components.CargoHold;

public class CargoHoldVisitor extends ComponentVisitor {
    @Override
    public boolean isCargoHold(CargoHold cargoHold) {
        return true;
    }
}
