package controller.spaceshipvisitors;

import model.components.Cabin;

public class CabinVisitor extends ComponentVisitor {
    @Override
    public boolean isCabin(Cabin cabin) {
        return true;
    }
}
