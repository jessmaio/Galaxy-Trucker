package it.polimi.ingsw.psp52.model.components;

import it.polimi.ingsw.psp52.model.Direction;
import it.polimi.ingsw.psp52.model.Player;
import it.polimi.ingsw.psp52.model.resources.Battery;
import it.polimi.ingsw.psp52.controller.visitors.ComponentVisitor;

import java.util.HashSet;
import java.util.EnumMap;

public class Shield extends Component {
    private final HashSet<Direction> shieldedDirections;
    private final int requiredCharge;

    //TODO: required charge sempre 1
    public Shield(String icon,
                  Direction orientation,
                  EnumMap<Direction, Connector> connectors,
                  Direction direction1, Direction direction2,
                  int requiredCharge) {
        super("Shield", icon, orientation, connectors);
        this.shieldedDirections = new HashSet<>();
        // Deep copy
        this.shieldedDirections.add(direction1);
        this.shieldedDirections.add(direction2);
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

    /*public boolean activate(Player player, Direction direction) {
        // Can actually shield direction, then always active or ask player
        return shieldedDirections.get(direction) && (alwaysActive() || player.getController().askActivationCost(this, new Battery(), requiredCharge));
    }*/

    public boolean activate(Player player, Direction direction) {
        return Boolean.TRUE.equals(shieldedDirections.get(direction)) &&
                (alwaysActive() || player.getController().askActivationCost(this, new Battery(), requiredCharge));
    }


    @Override
    public boolean testType(ComponentVisitor visitor) {
        return visitor.isShield(this);
    }
}