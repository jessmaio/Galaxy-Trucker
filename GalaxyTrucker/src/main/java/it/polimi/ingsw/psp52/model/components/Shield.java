package it.polimi.ingsw.psp52.model.components;

import it.polimi.ingsw.psp52.model.Direction;
import it.polimi.ingsw.psp52.model.Player;
import it.polimi.ingsw.psp52.model.resources.Battery;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.ComponentVisitor;

import java.util.HashSet;
import java.util.EnumMap;
import java.util.Set;

public class Shield extends Component {
    private final HashSet<Direction> shieldedDirections;
    private final int requiredCharge;

    public Shield(String icon,
                  EnumMap<Direction, Connector> connectors,
                  Set<Direction> shieldedDirections,
                  int requiredCharge) {
        super("Shield", icon, connectors);
        this.shieldedDirections = new HashSet<>();
        // Deep copy
        this.shieldedDirections.addAll(shieldedDirections);
        this.requiredCharge = requiredCharge;
    }

    private Shield(Shield shield) {
        super(shield);
        this.shieldedDirections = new HashSet<>();
        this.shieldedDirections.addAll(shield.getShieldedDirections());
        this.requiredCharge = shield.requiredCharge;
    }

    public Set<Direction> getShieldedDirections() {
        return shieldedDirections;
    }

    public int getRequiredCharge() {
        return requiredCharge;
    }

    @Override
    public Component copy() {
        return new Shield(this);
    }

    @Override
    public void rotate(Direction direction) {
        super.rotate(direction);
        HashSet<Direction> newShieldedDirections = new HashSet<>();
        for (Direction d : this.shieldedDirections) {
            newShieldedDirections.add(d.getRotated(direction));
        }
        this.shieldedDirections.clear();
        this.shieldedDirections.addAll(newShieldedDirections);
    }

    private boolean alwaysActive() {
        return requiredCharge == 0;
    }

    public boolean activate(Player player, Direction direction) {
        return shieldedDirections.contains(direction) &&
                (alwaysActive() || player.getController().askActivationCost(this, new Battery(), requiredCharge));
    }

    @Override
    public boolean testType(ComponentVisitor visitor) {
        return visitor.isShield(this);
    }
}