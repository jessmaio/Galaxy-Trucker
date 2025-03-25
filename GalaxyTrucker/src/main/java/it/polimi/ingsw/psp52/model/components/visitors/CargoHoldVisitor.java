package it.polimi.ingsw.psp52.model.components.visitors;

import it.polimi.ingsw.psp52.model.components.CargoHold;

public class CargoHoldVisitor extends ComponentVisitor {
    @Override
    public boolean isCargoHold(CargoHold cargoHold) {
        return true;
    }
}
