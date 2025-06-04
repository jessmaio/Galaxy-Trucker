package it.polimi.ingsw.psp52.model.components;

import it.polimi.ingsw.psp52.model.Direction;
import it.polimi.ingsw.psp52.model.Tile;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.ComponentVisitor;

import java.util.EnumMap;

public class Engine extends Component {
    private final int enginePower;
    private final int requiredCharge;
    private boolean active;

    public Engine(String icon,
                  EnumMap<Direction, Connector> connectors,
                  int enginePower,
                  int requiredCharge) {
        super(requiredCharge > 0 ? "Double Engine" : "Engine", icon, connectors);
        this.enginePower = enginePower;
        this.requiredCharge = requiredCharge;
        this.active = false;
    }

    private Engine(Engine engine) {
        super(engine);
        this.enginePower = engine.enginePower;
        this.requiredCharge = engine.requiredCharge;
        this.active = engine.active;
    }

    public int getEnginePower() {
        return isActive() ? enginePower : 0;
    }

    public int getRequiredCharge() {
        return requiredCharge;
    }

    public boolean isActive() {
        return active || isAlwaysActive();
    }

    public boolean isAlwaysActive() {
        return requiredCharge == 0;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public Component copy() {
        return new Engine(this);
    }

    @Override
    protected void checkSpecificConstraints(Tile[][] tiles) {
        if (getOrientation() != Direction.UP) {
            tiles[getRow()][getColumn()].setValid(false);
            return;
        }
        Component neighbor = getNeighborComponent(tiles, getOrientation().getOpposite());
        if (neighbor == null) {
            tiles[getRow()][getColumn()].setValid(true);
        }
        else {
            tiles[getRow()][getColumn()].setValid(false);
            tiles[neighbor.getRow()][neighbor.getColumn()].setValid(false);
        }
    }

    @Override
    public boolean testType(ComponentVisitor visitor) {
        return visitor.isEngine(this);
    }
}
