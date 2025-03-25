package it.polimi.ingsw.psp52.model.components.visitors;

import it.polimi.ingsw.psp52.model.components.Cabin;

public class CabinVisitor extends ComponentVisitor {
    @Override
    public boolean isCabin(Cabin cabin) {
        return true;
    }
}
