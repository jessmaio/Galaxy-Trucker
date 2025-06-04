package it.polimi.ingsw.psp52.model.components;

import it.polimi.ingsw.psp52.model.Direction;
import it.polimi.ingsw.psp52.model.Tile;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.ComponentVisitor;

import java.util.EnumMap;

public class Cannon extends Component {
    private final float baseFirepower;
    private final int requiredCharge;
    private boolean active;

    public Cannon(String icon,
                  EnumMap<Direction, Connector> connectors,
                  float baseFirepower,
                  int requiredCharge) {
        super(requiredCharge > 0 ? "Double Cannon" : "Cannon", icon, connectors);
        this.baseFirepower = baseFirepower;
        this.requiredCharge = requiredCharge;
        this.active = false;
    }

    private Cannon(Cannon cannon) {
        super(cannon);
        this.baseFirepower = cannon.baseFirepower;
        this.requiredCharge = cannon.requiredCharge;
        this.active = cannon.active;
    }

    public float getFirepower() {
        return isActive() ? (getOrientation() == Direction.UP ? baseFirepower : baseFirepower / 2) : 0;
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
        return new Cannon(this);
    }

    @Override
    protected void checkSpecificConstraints(Tile[][] tiles) {
        Component neighbor = getNeighborComponent(tiles, getOrientation());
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
        return visitor.isCannon(this);
    }
}
