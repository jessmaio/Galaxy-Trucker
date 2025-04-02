package it.polimi.ingsw.psp52.model.components;

import it.polimi.ingsw.psp52.model.Direction;
import it.polimi.ingsw.psp52.model.Player;
import it.polimi.ingsw.psp52.model.resources.Battery;
import it.polimi.ingsw.psp52.controller.visitors.ComponentVisitor;

import java.util.EnumMap;

public class Shield extends Component {
    private final EnumMap<Direction, Boolean> shieldedDirections = new EnumMap<>(Direction.class);
    private final int requiredCharge;

    public Shield(String icon,
                  Direction orientation,
                  EnumMap<Direction, Connector> connectors,
                  EnumMap<Direction, Boolean> shieldedDirections,
                  int requiredCharge) {
        super("Shield", icon, orientation, connectors);
        // Deep copy
        this.shieldedDirections.putAll(shieldedDirections);
        this.requiredCharge = requiredCharge;
    }

    private Shield(Shield shield) {
        super(shield);
        for (Direction direction : Direction.values()) {
            this.shieldedDirections.put(direction, shield.shieldedDirections.get(direction));
        }
        this.requiredCharge = shield.requiredCharge;
    }

    @Override
    public Component copy() {
        return new Shield(this);
    }

    private boolean alwaysActive() {
        return requiredCharge == 0;
    }

    public boolean activate(Player player, Direction direction) {
        // Can actually shield direction, then always active or ask player
        return shieldedDirections.get(direction) && (alwaysActive() || player.getController().askActivationCost(this, new Battery(), requiredCharge));
    }

    @Override
    public boolean testType(ComponentVisitor visitor) {
        return visitor.isShield(this);
    }
}
