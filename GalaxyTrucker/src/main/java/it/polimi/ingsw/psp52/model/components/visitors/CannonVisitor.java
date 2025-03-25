package it.polimi.ingsw.psp52.model.components.visitors;

import it.polimi.ingsw.psp52.model.components.Cannon;

public class CannonVisitor extends ComponentVisitor {
    @Override
    public boolean isCannon(Cannon cannon) {
        return true;
    }
}
