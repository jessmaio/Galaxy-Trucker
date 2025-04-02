package it.polimi.ingsw.psp52.model.components;

import it.polimi.ingsw.psp52.model.Direction;
import it.polimi.ingsw.psp52.model.Player;
import it.polimi.ingsw.psp52.model.Tile;
import it.polimi.ingsw.psp52.model.resources.Battery;
import it.polimi.ingsw.psp52.controller.visitors.ComponentVisitor;

import java.util.EnumMap;

public class Cannon extends Component {
    private final EnumMap<Direction, Float> firepower = new EnumMap<>(Direction.class);
    private final int requiredCharge;

    public Cannon(String icon,
                  Direction orientation,
                  EnumMap<Direction, Connector> connectors,
                  EnumMap<Direction, Float> firepower,
                  int requiredCharge) {
        super("Cannon", icon, orientation, connectors);
        this.firepower.putAll(firepower);
        this.requiredCharge = requiredCharge;
    }

    private Cannon(Cannon cannon) {
        super(cannon);
        for (Direction direction : Direction.values()) {
            firepower.put(direction, cannon.firepower.get(direction));
        }
        this.requiredCharge = cannon.requiredCharge;
    }

    @Override
    public Component copy() {
        return new Cannon(this);
    }

    public float getFirepower(Player player) {
        if (activate(player)) {
            return firepower.get(getOrientation());
        }
        return 0;
    }

    public int getRequiredCharge() {
        return requiredCharge;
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

    private boolean alwaysActive() {
        return requiredCharge == 0;
    }

    public boolean activate(Player player) {
        // Always active or ask player
        return alwaysActive() || player.getController().askActivationCost(this, new Battery(), requiredCharge);
    }

    @Override
    public boolean testType(ComponentVisitor visitor) {
        return visitor.isCannon(this);
    }
}
