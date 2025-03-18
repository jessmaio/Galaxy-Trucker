package it.polimi.ingsw.psp52.model;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.Objects;

public class BatteryUnit extends Component {
    Battery[] slots;

    public BatteryUnit(String icon,
                       boolean connected,
                       Direction orientation,
                       EnumMap<Direction, Connector> connectors,
                       int slotsSize) {
        super("BatteryUnit", icon, connected, orientation, connectors);
        this.slots = new Battery[slotsSize];
    }

    @Override
    public boolean canStoreResource(Resource resource) {
        return resource.getType().equals("Battery");
    }

    @Override
    public int hasStorageSpace() {
        return slots.length - Arrays.stream(slots).filter(Objects::nonNull).toList().size();
    }

    @Override
    public float countStoredResource(Resource resource) {
        return getStoredResources().stream().filter((r) -> r != null && r.getType().equals(resource.getType())).count();
    }

    @Override
    public List<Resource> getStoredResources() {
        return Arrays.stream(slots).toList();
    }

    @Override
    public boolean addResource(Resource resource) {
        if (canStoreResource(resource) && hasStorageSpace() > 0) {
            int storedResources = slots.length - hasStorageSpace();
            if (storedResources < slots.length - 1) {
                slots[storedResources] = (Battery) resource;
                return true;
            }
        }
        return false;
    }

    @Override
    public Resource removeResource(Resource resource) {
        if (canStoreResource(resource) && hasStorageSpace() < slots.length) {
            int storedResources = slots.length - hasStorageSpace();
            Battery battery = slots[storedResources];
            slots[storedResources] = null;
            return battery;
        }
        return null;
    }
}
