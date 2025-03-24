package it.polimi.ingsw.psp52.model.components;

import it.polimi.ingsw.psp52.model.Direction;
import it.polimi.ingsw.psp52.model.Tile;
import it.polimi.ingsw.psp52.model.visitors.ComponentVisitor;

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

    public float getFirepower() {
        return firepower.get(getOrientation());
    }

    public int getRequiredCharge() {
        return requiredCharge;
    }

    @Override
    protected boolean checkSpecificConstraints(Tile[][] tiles) {
        return getNeighborComponent(tiles, getOrientation()) == null;
    }

    private boolean alwaysActive() {
        return requiredCharge == 0;
    }

    public boolean activate(Player player) {
        // Always active or ask player
        return alwaysActive() || player.getController().askActivationCost(this, new Battery());
    }

    @Override
    public boolean testType(ComponentVisitor visitor) {
        return visitor.isCannon(this);
    }
}
