package it.polimi.ingsw.psp52.controller.spaceshipvisitors;

import it.polimi.ingsw.psp52.model.components.Shield;

public class ShieldVisitor extends ComponentVisitor {
    @Override
    public boolean isShield(Shield shield) {
        return true;
    }
}
