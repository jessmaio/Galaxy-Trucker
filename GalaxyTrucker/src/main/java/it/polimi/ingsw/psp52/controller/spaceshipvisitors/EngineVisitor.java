package it.polimi.ingsw.psp52.controller.spaceshipvisitors;

import it.polimi.ingsw.psp52.model.components.Engine;

public class EngineVisitor extends ComponentVisitor {
    @Override
    public boolean isEngine(Engine engine) {
        return true;
    }
}
