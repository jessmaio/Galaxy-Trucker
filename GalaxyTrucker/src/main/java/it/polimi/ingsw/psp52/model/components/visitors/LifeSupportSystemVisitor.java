package it.polimi.ingsw.psp52.model.components.visitors;

import it.polimi.ingsw.psp52.model.components.LifeSupportSystem;

public class LifeSupportSystemVisitor extends ComponentVisitor {
    @Override
    public boolean isLifeSupportSystem(LifeSupportSystem lss) {
        return true;
    }
}
