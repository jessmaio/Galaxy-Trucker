package controller.spaceshipvisitors;

import model.components.Shield;

public class ShieldVisitor extends ComponentVisitor {
    @Override
    public boolean isShield(Shield shield) {
        return true;
    }
}
