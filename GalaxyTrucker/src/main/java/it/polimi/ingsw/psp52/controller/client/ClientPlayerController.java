package it.polimi.ingsw.psp52.controller.client;

import it.polimi.ingsw.psp52.controller.server.PlayerController;
import it.polimi.ingsw.psp52.model.Player;
import it.polimi.ingsw.psp52.model.Tile;
import it.polimi.ingsw.psp52.model.components.*;
import it.polimi.ingsw.psp52.model.resources.Resource;
import it.polimi.ingsw.psp52.view.messages.dto.ResourcePlacement;
import it.polimi.ingsw.psp52.view.messages.dto.ResourceTransaction;

import java.util.ArrayList;
import java.util.List;

public class ClientPlayerController extends PlayerController {

    public ClientPlayerController(Player player) {
        super(player);
    }

    @Override
    public boolean storeResources(List<ResourceTransaction> resourceTransactions) {
        // Do transactions on copy to check if they are possible
        Tile[][] tiles = getPlayer().getSpaceship().copy().getTiles();
        List<Resource> grantedResources = new ArrayList<>(getPlayer().getGrantedResources());
        List<Resource> revokedResources = new ArrayList<>(getPlayer().getRevokedResources());
        // Checks if player has done only permitted actions (non-destructive: done on copies)
        if (!storeResourcesProcedure(resourceTransactions, tiles, grantedResources, revokedResources)) {
            return false;
        }
        // Actually removes resources
        return storeResourcesProcedure(
                resourceTransactions,
                getPlayer().getSpaceship().getTiles(),
                getPlayer().getGrantedResources(),
                getPlayer().getRevokedResources()
        );
    }

    /**
     * Procedure to store resources given the starting objects.
     * @param resourceTransactions      the transactions to perform
     * @param tiles                     the spaceship tiles containing the storage components
     * @param grantedResources          the list of granted resources
     * @param revokedResources          the list of resources to revoke
     * @return                          true if all transactions have been successful.
     *                                  Contrary to {@link PlayerController#storeResourcesProcedure(List, Tile[][], List, List)},
     *                                  doesn't return false if {@code revokedResources} has still resources to remove
     */
    private boolean storeResourcesProcedure(List<ResourceTransaction> resourceTransactions,
                                            Tile[][] tiles,
                                            List<Resource> grantedResources,
                                            List<Resource> revokedResources) {
        List<Resource> actuallyRevokedResources = new ArrayList<>();
        for (ResourceTransaction transaction : resourceTransactions) {
            if (transaction.row() < 0 || transaction.row() >= tiles.length ||
                    transaction.col() < 0 || transaction.col() >= tiles[transaction.row()].length ||
                    transaction.index() < 0) {
                return false;
            }
            switch (transaction.from()) {
                case GRANTED_BUFFER -> {
                    if (transaction.index() >= grantedResources.size()) {
                        return false;
                    }
                    Resource resource = grantedResources.remove(transaction.index());
                    if (transaction.to() != ResourcePlacement.COMPONENT) {
                        return false;
                    }
                    Component component = tiles[transaction.row()][transaction.col()].getComponent();
                    if (component == null) {
                        return false;
                    }
                    if (!resource.store(component, transaction.slot())) {
                        return false;
                    }
                }
                case REVOKED_BUFFER -> {
                    if (transaction.index() >= actuallyRevokedResources.size()) {
                        return false;
                    }
                    Resource resource = actuallyRevokedResources.remove(transaction.index());
                    if (transaction.to() != ResourcePlacement.COMPONENT) {
                        return false;
                    }
                    Component component = tiles[transaction.row()][transaction.col()].getComponent();
                    if (component == null) {
                        return false;
                    }
                    if (!resource.store(component, transaction.slot())) {
                        return false;
                    }
                }
                case COMPONENT -> {
                    Component component = tiles[transaction.row()][transaction.col()].getComponent();
                    if (component == null) {
                        return false;
                    }
                    Resource resource;
                    switch (component) {
                        case BatteryUnit batteryUnit -> resource = batteryUnit.removeBattery(transaction.slot());
                        case Cabin cabin -> resource = cabin.removeCrew(transaction.slot());
                        case CargoHold cargoHold -> resource = cargoHold.removeGood(transaction.slot());
                        default -> {
                            return false;
                        }
                    }
                    if (resource == null) {
                        return false;
                    }
                    switch (transaction.to()) {
                        case GRANTED_BUFFER -> grantedResources.add(resource);
                        case REVOKED_BUFFER -> actuallyRevokedResources.add(resource);
                        default -> {
                            return false;
                        }
                    }
                }
            }
        }
        for (int i = 0; i < revokedResources.size(); i++) {
            Resource resource = revokedResources.get(i);
            if (actuallyRevokedResources.contains(resource)) {
                actuallyRevokedResources.remove(resource);
                revokedResources.remove(resource);
                i--;
            }
        }
        return true;
    }
}
