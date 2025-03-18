package it.polimi.ingsw.psp52.model;

import java.util.EnumMap;

public class Shield extends Component {
    EnumMap<Direction, Boolean> shieldedDirections = new EnumMap<>(Direction.class);
    Resource requiredResource;

    public Shield(String icon,
                  boolean connected,
                  Direction orientation,
                  EnumMap<Direction, Connector> connectors,
                  EnumMap<Direction, Boolean> shieldedDirections,
                  Resource requiredResource) {
        super("Shield", icon, connected, orientation, connectors);
        // Deep copy
        this.shieldedDirections.putAll(shieldedDirections);
        this.requiredResource = requiredResource == null ? null : requiredResource.clone();
    }

    @Override
    public boolean canShield(Direction direction) {
        return shieldedDirections.get(direction) && activate();
    }

    private boolean activate() {
        // TODO: add player control
        // TODO: add method to remove resources in player
        return requiredResource == null;
    }
}
