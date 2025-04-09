package it.polimi.ingsw.psp52.controller.spaceshipvisitors;

import it.polimi.ingsw.psp52.model.components.Cabin;

public class CabinVisitor extends ComponentVisitor {
    @Override
    public boolean isCabin(Cabin cabin) {
        return true;
    }
}
