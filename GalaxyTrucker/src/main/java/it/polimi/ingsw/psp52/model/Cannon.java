package it.polimi.ingsw.psp52.model;

import java.util.EnumMap;

public class Cannon extends Component {
    private final EnumMap<Direction, Float> firepower = new EnumMap<>(Direction.class);
    private final Resource requiredResource;

    public Cannon(String icon,
                  boolean connected,
                  Direction orientation,
                  EnumMap<Direction, Connector> connectors,
                  EnumMap<Direction, Float> firepower,
                  Resource requiredResource) {
        super("Cannon", icon, connected, orientation, connectors);
        // Deep copy
        this.firepower.putAll(firepower);
        this.requiredResource = requiredResource == null ? null : requiredResource.clone();
    }

    @Override
    protected boolean checkSpecificConstraints(Tile[][] tiles) {
        return getNeighborComponent(tiles, orientation) == null;
    }

    @Override
    public boolean canStoreResource(Resource resource) {
        return resource.getType().equals("Firepower");
    }

    @Override
    public float countStoredResource(Resource resource) {
        return activate() ? firepower.get(orientation) : 0;
    }

    private boolean activate() {
        // TODO: add player control
        // TODO: add method to remove resources in player
        return requiredResource == null;
    }
}
