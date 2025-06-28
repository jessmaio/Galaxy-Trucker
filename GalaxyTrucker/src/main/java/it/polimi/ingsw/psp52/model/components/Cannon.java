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

    /**
     * Gets the cannon's firepower.
     * @return          the cannon's firepower if the cannon is active, otherwise 0
     */
    public float getFirepower() {
        return isActive() ? (getOrientation() == Direction.UP ? baseFirepower : baseFirepower / 2) : 0;
    }

    public int getRequiredCharge() {
        return requiredCharge;
    }

    /**
     * Checks if the cannon is active.
     * @return          true if {@link Cannon#active} or {@link Cannon#isAlwaysActive()} are true
     */
    public boolean isActive() {
        return active || isAlwaysActive();
    }

    /**
     * Checks if the cannon is always active.
     * @return          true if the cannon's {@link Cannon#requiredCharge} is 0
     */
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

    /**
     * Checks specific cannon's constraints: no component must be in front of the cannon along its orientation.
     * @param tiles         the tiles matrix the component is inserted into
     */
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
