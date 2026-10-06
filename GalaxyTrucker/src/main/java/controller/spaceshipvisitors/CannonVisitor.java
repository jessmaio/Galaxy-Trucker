package controller.spaceshipvisitors;

import model.components.Cannon;

public class CannonVisitor extends ComponentVisitor {
    @Override
    public boolean isCannon(Cannon cannon) {
        return true;
    }
}
