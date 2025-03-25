package it.polimi.ingsw.psp52.model.components.visitors;

import it.polimi.ingsw.psp52.model.components.Shield;

public class ShieldVisitor extends ComponentVisitor {
    @Override
    public boolean isShield(Shield shield) {
        return true;
    }
}
