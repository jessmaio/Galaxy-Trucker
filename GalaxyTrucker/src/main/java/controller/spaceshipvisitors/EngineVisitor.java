package controller.spaceshipvisitors;

import model.components.Engine;

public class EngineVisitor extends ComponentVisitor {
    @Override
    public boolean isEngine(Engine engine) {
        return true;
    }
}
