package it.polimi.ingsw.psp52.model;

import java.util.EnumMap;

public class Engine extends Component {
    private final int enginePower;
    private final Resource requiredResource;

    public Engine(String icon,
                  boolean connected,
                  Direction orientation,
                  EnumMap<Direction, Connector> connectors,
                  int enginePower,
                  Resource requiredResource) {
        super("Engine", icon, connected, orientation, connectors);
        this.enginePower = enginePower;
        this.requiredResource = requiredResource == null ? null : requiredResource.clone();
    }

    @Override
    protected boolean checkSpecificConstraints(Tile[][] tiles) {
        return orientation == Direction.DOWN && getNeighborComponent(tiles, orientation) == null;
    }

    @Override
    public boolean canStoreResource(Resource resource) {
        return resource.getType().equals("EnginePower");
    }

    @Override
    public float countStoredResource(Resource resource) {
        return activate() ? enginePower : 0;
    }

    private boolean activate() {
        // TODO: add player control
        // TODO: add method to remove resources in player
        return requiredResource == null;
    }
}
