package it.polimi.ingsw.psp52.model;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.Objects;
import java.util.stream.IntStream;

public class CargoHold extends Component {
    String cargoHoldType;
    Good[] slots;

    public CargoHold(String icon,
                     boolean connected,
                     Direction orientation,
                     EnumMap<Direction, Connector> connectors,
                     String cargoHoldType,
                     int slotsSize) {
        super("CargoHold", icon, connected, orientation, connectors);
        this.cargoHoldType = cargoHoldType;
        this.slots = new Good[slotsSize];
    }

    @Override
    public boolean canStoreResource(Resource resource) {
        if (resource.getType().equals("Good")) {
            Good good = (Good) resource;
            return cargoHoldType.equals("Special") || good.getGoodType() != GoodType.RED;
        }
        return false;
    }

    @Override
    public int hasStorageSpace() {
        return slots.length - Arrays.stream(slots).filter(Objects::nonNull).toList().size();
    }

    @Override
    public float countStoredResource(Resource resource) {
        return getStoredResources().stream().filter((g) -> {
            if (g != null && g.getType().equals(resource.getType())) {
                Good good = (Good) resource;
                return good.getGoodType() == g.getGoodType();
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
            if (storedResources < slots.length - 1) {
                slots[Arrays.asList(slots).indexOf(null)] = (Good) resource;
                return true;
            }
        }
        return false;
    }

    @Override
    public Resource removeResource(Resource resource) {
        if (canStoreResource(resource) && hasStorageSpace() < slots.length) {
            Good good = (Good) resource;
            Good finalGood = good;
            int index = IntStream.range(0, slots.length)
                    .filter(i -> slots[i].getGoodType().equals(finalGood.getGoodType())) // TODO: add 'any' remover in game logic
                    .findFirst()
                    .orElse(-1);
            if (index >= 0) {
                good = slots[index];
                slots[index] = null;
                return good;
            }
        }
        return null;
    }
}
