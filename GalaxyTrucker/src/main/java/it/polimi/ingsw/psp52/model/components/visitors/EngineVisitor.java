package it.polimi.ingsw.psp52.model.components.visitors;

import it.polimi.ingsw.psp52.model.components.Engine;

public class EngineVisitor extends ComponentVisitor {
    @Override
    public boolean isEngine(Engine engine) {
        return true;
    }
}
