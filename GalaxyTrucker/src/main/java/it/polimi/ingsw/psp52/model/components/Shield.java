package it.polimi.ingsw.psp52.model.components;

import it.polimi.ingsw.psp52.model.Direction;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.ComponentVisitor;

import java.util.HashSet;
import java.util.EnumMap;
import java.util.Set;

public class Shield extends Component {
    private final HashSet<Direction> shieldedDirections;
    private final int requiredCharge;
    private boolean active;

    public Shield(String icon,
                  EnumMap<Direction, Connector> connectors,
                  Set<Direction> shieldedDirections,
                  int requiredCharge) {
        super("Shield", icon, connectors);
        this.shieldedDirections = new HashSet<>();
        // Deep copy
        this.shieldedDirections.addAll(shieldedDirections);
        this.requiredCharge = requiredCharge;
        this.active = false;
    }

    private Shield(Shield shield) {
        super(shield);
        this.shieldedDirections = new HashSet<>();
        this.shieldedDirections.addAll(shield.getShieldedDirections());
        this.requiredCharge = shield.requiredCharge;
        this.active = shield.active;
    }

    public Set<Direction> getShieldedDirections() {
        return shieldedDirections;
    }

    public int getRequiredCharge() {
        return requiredCharge;
    }

    /**
     * Checks if the shield is protecting the {@code direction}.
     * @param direction     the direction to check
     * @return              true if the shield is active and has {@code direction} in its {@link Shield#shieldedDirections}
     */
    public boolean isShielded(Direction direction) {
        return isActive() && shieldedDirections.contains(direction);
    }

    /**
     * Checks if the shield is active.
     * @return          true if {@link Shield#active} or {@link Shield#isAlwaysActive()} are true
     */
    public boolean isActive() {
        return active || isAlwaysActive();
    }

    /**
     * Checks if the shield is always active.
     * @return          true if the shield's {@link Shield#requiredCharge} is 0
     */
    public boolean isAlwaysActive() {
        return requiredCharge == 0;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public Component copy() {
        return new Shield(this);
    }

    /**
     * Performs the operations in {@link Component#rotate(Direction)}
     * and also rotates {@link Shield#shieldedDirections} along {@code direction}.
     * @param direction     Direction of the rotation.
     *                      Can be {@link Direction#LEFT} (counter-clockwise) or {@link Direction#RIGHT} (clockwise)
     * @see Component#rotate(Direction)
     */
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

    @Override
    public boolean testType(ComponentVisitor visitor) {
        return visitor.isShield(this);
    }
}