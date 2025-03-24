package it.polimi.ingsw.psp52.model.visitors;

import it.polimi.ingsw.psp52.model.CargoHold;

public class CargoHoldVisitor extends ComponentVisitor {
    @Override
    public boolean isCargoHold(CargoHold cargoHold) {
        return true;
    }
}
