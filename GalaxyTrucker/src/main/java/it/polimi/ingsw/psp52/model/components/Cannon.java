package it.polimi.ingsw.psp52.model.components;

import it.polimi.ingsw.psp52.model.Direction;
import it.polimi.ingsw.psp52.model.Tile;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.ComponentVisitor;

import java.util.EnumMap;

public class Cannon extends Component {
    private final EnumMap<Direction, Float> firepower = new EnumMap<>(Direction.class);
    private final int requiredCharge;
    private boolean active;

    public Cannon(String icon,
                  EnumMap<Direction, Connector> connectors,
                  EnumMap<Direction, Float> firepower,
                  int requiredCharge) {
        super("Cannon", icon, connectors);
        this.firepower.putAll(firepower);
        this.requiredCharge = requiredCharge;
        this.active = false;
    }

    private Cannon(Cannon cannon) {
        super(cannon);
        for (Direction direction : Direction.values()) {
            firepower.put(direction, cannon.firepower.get(direction));
        }
        this.requiredCharge = cannon.requiredCharge;
        this.active = cannon.active;
    }

    public float getFirepower() {
        return isAlwaysActive() || active ? firepower.get(getOrientation()) : 0;
    }

    public int getRequiredCharge() {
        return requiredCharge;
    }

    public boolean isActive() {
        return active;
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

    public boolean isAlwaysActive() {
        return requiredCharge == 0;
    }

    @Override
    public boolean testType(ComponentVisitor visitor) {
        return visitor.isCannon(this);
    }
}
