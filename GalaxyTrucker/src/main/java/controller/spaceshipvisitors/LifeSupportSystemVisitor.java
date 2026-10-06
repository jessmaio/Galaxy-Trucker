package controller.spaceshipvisitors;

import model.components.LifeSupportSystem;

public class LifeSupportSystemVisitor extends ComponentVisitor {
    @Override
    public boolean isLifeSupportSystem(LifeSupportSystem lss) {
        return true;
    }
}
