package it.polimi.ingsw.psp52.controller.spaceshipvisitors;

import it.polimi.ingsw.psp52.model.components.LifeSupportSystem;

public class LifeSupportSystemVisitor extends ComponentVisitor {
    @Override
    public boolean isLifeSupportSystem(LifeSupportSystem lss) {
        return true;
    }
}
