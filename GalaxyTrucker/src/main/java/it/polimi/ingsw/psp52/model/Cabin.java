package it.polimi.ingsw.psp52.model;

import java.util.*;
import java.util.stream.IntStream;

public class Cabin extends Component {
    String cabinType;
    int housingSpace;
    Crew[] slots;
    Set<String> connectedToAlienModules;

    public Cabin(String icon,
                 boolean connected,
                 Direction orientation,
                 EnumMap<Direction, Connector> connectors,
                 String cabinType,
                 int housingSpace) {
        super("Cabin", icon, connected, orientation, connectors);
        this.cabinType = cabinType;
        this.housingSpace = housingSpace;
        this.slots = new Crew[housingSpace];
        this.connectedToAlienModules = new HashSet<>();
    }

    @Override
    public void connect(Tile[][] tiles, int row, int column) {
        super.connect(tiles, row, column);

        connectedToAlienModules.clear();
        for (Direction direction : Direction.values()) {
            Component neighbor = getNeighborComponent(tiles, direction);
            if (connectors.get(direction) != null &&
                    connectors.get(direction) != ConnectorType.NONE &&
                    neighbor != null &&
                    neighbor.getType().equals("LifeSupportSystem")) {
                LifeSupportSystem attachedLSS = (LifeSupportSystem) neighbor;
                connectedToAlienModules.add(attachedLSS.getAlienColor());
            }
        }
    }

    @Override
    public boolean canStoreResource(Resource resource) {
        if (resource.getType().equals("Crew")) {
            Crew crew = (Crew) resource;
            return crew.getCrewType().equals("Human") || connectedToAlienModules.contains(crew.getCrewType());
        }
        return false;
    }

    @Override
    public int hasStorageSpace() {
        return housingSpace - Arrays.stream(slots).filter(Objects::nonNull).mapToInt((c) -> c.getHousingSpace()).sum();
    }

    @Override
    public float countStoredResource(Resource resource) {
        return getStoredResources().stream().filter((c) -> {
            if (c != null && c.getType().equals(resource.getType())) {
                Crew crew = (Crew) resource;
                return crew.getGoodType() == c.getGoodType();
            }
            return false;
        }).count();
    }

    @Override
    public List<Resource> getStoredResources() {
        return Arrays.stream(slots).toList();
    }

    @Override
    public boolean addResource(Resource resource) {
        if (canStoreResource(resource) && hasStorageSpace() > 0) {
            int storedResources = slots.length - hasStorageSpace();
            slots[storedResources] = (Crew) resource;
            return true;
        }
        return false;
    }

    @Override
    public Resource removeResource(Resource resource) {
        if (canStoreResource(resource) && hasStorageSpace() < slots.length) {
            Crew crew = (Crew) resource;
            Crew finalCrew = crew;
            int index = IntStream.range(0, slots.length)
                    .filter(i -> slots[i].getCrewType().equals(finalCrew.getCrewType())) // TODO: add 'any' remover in game logic
                    .findFirst()
                    .orElse(-1);
            if (index >= 0) {
                crew = slots[index];
                slots[index] = null;
                return crew;
            }
        }
        return null;
    }
}
