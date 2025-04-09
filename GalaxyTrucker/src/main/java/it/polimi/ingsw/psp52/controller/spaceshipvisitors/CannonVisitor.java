package it.polimi.ingsw.psp52.controller.spaceshipvisitors;

import it.polimi.ingsw.psp52.model.components.Cannon;

public class CannonVisitor extends ComponentVisitor {
    @Override
    public boolean isCannon(Cannon cannon) {
        return true;
    }
}
