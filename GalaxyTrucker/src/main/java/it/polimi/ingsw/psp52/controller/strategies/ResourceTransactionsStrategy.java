package it.polimi.ingsw.psp52.controller.strategies;

import it.polimi.ingsw.psp52.model.Player;
import it.polimi.ingsw.psp52.model.Spaceship;
import it.polimi.ingsw.psp52.model.components.BatteryUnit;
import it.polimi.ingsw.psp52.model.components.Cabin;
import it.polimi.ingsw.psp52.model.components.CargoHold;
import it.polimi.ingsw.psp52.model.resources.Battery;
import it.polimi.ingsw.psp52.model.resources.Crew;
import it.polimi.ingsw.psp52.model.resources.Good;
import it.polimi.ingsw.psp52.model.resources.Resource;
import it.polimi.ingsw.psp52.view.messages.dto.ResourcePlacement;
import it.polimi.ingsw.psp52.view.messages.dto.ResourceTransaction;

import java.util.ArrayList;
import java.util.List;

public class ResourceTransactionsStrategy implements AutoplayStrategy<ResourceTransaction[]> {

    /**
     * Generates simple transactions to store and remove resources: removes the resources needed to be revoked
     * and loads the resources to load if possible.
     * @param param     the player to generate the transactions for
     * @return          the {@link ResourceTransaction} array that orders the resources
     */
    @Override
    public ResourceTransaction[] getDefault(Object param) {
        if (param instanceof Player p) {
            List<ResourceTransaction> transactions = new ArrayList<>();
            Spaceship copiedSpaceship = p.getSpaceship().copy();
            List<Resource> grantedResources = new ArrayList<>(p.getGrantedResources());
            List<BatteryUnit> availableBatteryUnits = new ArrayList<>(copiedSpaceship.getBatteryUnits());
            List<Cabin> availableCabins = new ArrayList<>(copiedSpaceship.getCabins());
            List<CargoHold> availableCargoHolds = new ArrayList<>(copiedSpaceship.getCargoHolds());

            // Stores what can be stored initially (maybe useless)
            transactions.addAll(loadGranted(p, grantedResources, availableBatteryUnits, availableCabins, availableCargoHolds));
            // Removes resources to revoke
            transactions.addAll(unloadRevoked(p, availableBatteryUnits, availableCabins, availableCargoHolds));
            // Tries to store the rest if there's space
            transactions.addAll(loadGranted(p, grantedResources, availableBatteryUnits, availableCabins, availableCargoHolds));

            return transactions.toArray(ResourceTransaction[]::new);
        }
        return new ResourceTransaction[0];
    }

    private List<ResourceTransaction> loadGranted(Player p,
                                                  List<Resource> grantedResources,
                                                  List<BatteryUnit> batteryUnits,
                                                  List<Cabin> cabins,
                                                  List<CargoHold> cargoHolds) {
        List<ResourceTransaction> transactions = new ArrayList<>();
        List<BatteryUnit> availableBatteryUnits = new ArrayList<>(batteryUnits);
        List<Cabin> availableCabins = new ArrayList<>(cabins);
        List<CargoHold> availableCargoHolds = new ArrayList<>(cargoHolds);
        for (int i = 0; i < grantedResources.size(); i++) {
            Resource resource = grantedResources.get(i);
            switch (resource) {
                case Battery b -> {
                    int targetIndex = 0;
                    int row, col, slot;
                    Battery battery;
                    // Loops through all components until it finds an empty slot
                    do {
                        BatteryUnit target = availableBatteryUnits.get(targetIndex);
                        row = target.getRow();
                        col = target.getColumn();
                        slot = 0;
                        // Looks for resource in target's slots
                        do {
                            battery = target.getBattery(slot);
                            if (battery != null) {
                                slot++;
                            }
                        } while (slot < target.getMaxCapacity() && battery != null);
                        // If it finds it go to next target
                        if (battery != null) {
                            targetIndex++;
                        }
                    } while (targetIndex < availableBatteryUnits.size() && battery != null);
                    // If it found it
                    if (targetIndex < availableBatteryUnits.size()) {
                        transactions.add(new ResourceTransaction(
                                ResourcePlacement.GRANTED_BUFFER,
                                ResourcePlacement.COMPONENT,
                                i,
                                row,
                                col,
                                slot
                        ));
                        grantedResources.remove(i);
                        i--;
                        availableBatteryUnits.get(targetIndex).addBattery(b.copy(), slot);
                        if (availableBatteryUnits.get(targetIndex).getBatteries().size() == availableBatteryUnits.get(targetIndex).getMaxCapacity()) {
                            availableBatteryUnits.remove(targetIndex);
                        }
                    }
                    // Else here's no space for this resource, skip
                }
                case Crew c -> {
                    int targetIndex = 0;
                    int row = 0, col = 0, slot = 0;
                    Cabin target;
                    boolean addSuccessful = false;
                    // Loops through all components until it finds one that can house the crew member
                    while (targetIndex < availableCabins.size() && !addSuccessful) {
                        target = availableCabins.get(targetIndex);
                        if (target.canHouse().contains(c.getCrewType())) {
                            row = target.getRow();
                            col = target.getColumn();
                            slot = 0;
                            do {
                                addSuccessful = target.addCrew(c, slot);
                                if (!addSuccessful) {
                                    slot++;
                                }
                            } while (slot < target.getHousingSpace() && !addSuccessful);
                        }
                        if (!addSuccessful) {
                            targetIndex++;
                        }
                    }
                    // If it found it
                    if (addSuccessful) {
                        transactions.add(new ResourceTransaction(
                                ResourcePlacement.GRANTED_BUFFER,
                                ResourcePlacement.COMPONENT,
                                i,
                                row,
                                col,
                                slot
                        ));
                        grantedResources.remove(i);
                        i--;
                        if (availableCabins.get(targetIndex).getCrew().stream().mapToInt(Crew::getHousingSpace).sum() ==
                                availableCabins.get(targetIndex).getHousingSpace()) {
                            availableCabins.remove(targetIndex);
                        }
                    }
                    // Else here's no space for this resource, skip
                }
                case Good g -> {
                    int targetIndex = 0;
                    int row = 0, col = 0, slot = 0;
                    CargoHold target;
                    boolean addSuccessful = false;
                    // Loops through all components until it finds one that can house the crew member
                    while (targetIndex < availableCargoHolds.size() && !addSuccessful) {
                        target = availableCargoHolds.get(targetIndex);
                        if (target.canStore(g.getGoodType())) {
                            row = target.getRow();
                            col = target.getColumn();
                            slot = 0;
                            do {
                                addSuccessful = target.addGood(g, slot);
                                if (!addSuccessful) {
                                    slot++;
                                }
                            } while (slot < target.getMaxCapacity() && !addSuccessful);
                        }
                        if (!addSuccessful) {
                            targetIndex++;
                        }
                    }
                    // If it found it
                    if (addSuccessful) {
                        transactions.add(new ResourceTransaction(
                                ResourcePlacement.GRANTED_BUFFER,
                                ResourcePlacement.COMPONENT,
                                i,
                                row,
                                col,
                                slot
                        ));
                        grantedResources.remove(i);
                        i--;
                        availableCargoHolds.get(targetIndex).addGood(g.copy(), slot);
                        if (availableCargoHolds.get(targetIndex).getGoods().size() == availableCargoHolds.get(targetIndex).getMaxCapacity()) {
                            availableCargoHolds.remove(targetIndex);
                        }
                    }
                    // Else here's no space for this resource, skip
                }
                default -> {
                    // Can't happen
                }
            }
        }
        return transactions;
    }

    private List<ResourceTransaction> unloadRevoked(Player p,
                                                    List<BatteryUnit> batteryUnits,
                                                    List<Cabin> cabins,
                                                    List<CargoHold> cargoHolds) {
        List<ResourceTransaction> transactions = new ArrayList<>();
        List<BatteryUnit> availableBatteryUnits = new ArrayList<>(batteryUnits);
        List<Cabin> availableCabins = new ArrayList<>(cabins);
        List<CargoHold> availableCargoHolds = new ArrayList<>(cargoHolds);
        for (Resource resource : p.getRevokedResources()) {
            switch (resource) {
                case Battery b -> {
                    int targetIndex = 0;
                    int row, col, slot;
                    Battery removed;
                    // Loops through all components until it finds the resource
                    do {
                        BatteryUnit target = availableBatteryUnits.get(targetIndex);
                        row = target.getRow();
                        col = target.getColumn();
                        slot = 0;
                        // Looks for resource in target's slots
                        do {
                            removed = target.getBattery(slot);
                            if (!b.equals(removed)) {
                                slot++;
                            }
                        } while (slot < target.getMaxCapacity() && !b.equals(removed));
                        // If it doesn't find it go to next target
                        if (!b.equals(removed)) {
                            targetIndex++;
                        }
                    } while (targetIndex < availableBatteryUnits.size() && !b.equals(removed));
                    // If it found it (always)
                    if (b.equals(removed)) {
                        transactions.add(new ResourceTransaction(
                                ResourcePlacement.COMPONENT,
                                ResourcePlacement.REVOKED_BUFFER,
                                0,
                                row,
                                col,
                                slot
                        ));
                        availableBatteryUnits.get(targetIndex).removeBattery(slot);
                        if (availableBatteryUnits.get(targetIndex).getBatteries().isEmpty()) {
                            availableBatteryUnits.remove(targetIndex);
                        }
                    }
                    else {
                        System.out.println("Something went wrong");
                    }
                }
                case Crew c -> {
                    int targetIndex = 0;
                    int row, col, slot;
                    Crew removed;
                    // Loops through all components until it finds the resource
                    do {
                        Cabin target = availableCabins.get(targetIndex);
                        row = target.getRow();
                        col = target.getColumn();
                        slot = 0;
                        // Looks for resource in target's slots
                        do {
                            removed = target.getCrew(slot);
                            if (!c.equals(removed)) {
                                slot++;
                            }
                        } while (slot < target.getHousingSpace() && !c.equals(removed));
                        // If it doesn't find it go to next target
                        if (!c.equals(removed)) {
                            targetIndex++;
                        }
                    } while (targetIndex < availableCabins.size() && !c.equals(removed));
                    // If it found it (always)
                    if (c.equals(removed)) {
                        transactions.add(new ResourceTransaction(
                                ResourcePlacement.COMPONENT,
                                ResourcePlacement.REVOKED_BUFFER,
                                0,
                                row,
                                col,
                                slot
                        ));
                        availableCabins.get(targetIndex).removeCrew(slot);
                        if (availableCabins.get(targetIndex).getCrew().isEmpty()) {
                            availableCabins.remove(targetIndex);
                        }
                    }
                    else {
                        System.out.println("Something went wrong");
                    }
                }
                case Good g -> {
                    int targetIndex = 0;
                    int row, col, slot;
                    Good removed;
                    // Loops through all components until it finds the resource
                    do {
                        CargoHold target = availableCargoHolds.get(targetIndex);
                        row = target.getRow();
                        col = target.getColumn();
                        slot = 0;
                        // Looks for resource in target's slots
                        do {
                            removed = target.getGood(slot);
                            if (!g.equals(removed)) {
                                slot++;
                            }
                        } while (slot < target.getMaxCapacity() && !g.equals(removed));
                        // If it doesn't find it go to next target
                        if (!g.equals(removed)) {
                            targetIndex++;
                        }
                    } while (targetIndex < availableCargoHolds.size() && !g.equals(removed));
                    // If it found it (always)
                    if (g.equals(removed)) {
                        transactions.add(new ResourceTransaction(
                                ResourcePlacement.COMPONENT,
                                ResourcePlacement.REVOKED_BUFFER,
                                0,
                                row,
                                col,
                                slot
                        ));
                        availableCargoHolds.get(targetIndex).removeGood(slot);
                        if (availableCargoHolds.get(targetIndex).getGoods().isEmpty()) {
                            availableCargoHolds.remove(targetIndex);
                        }
                    }
                    else {
                        System.out.println("Something went wrong");
                    }
                }
                default -> {
                    // Can't happen
                }
            }
        }
        return transactions;
    }
}
