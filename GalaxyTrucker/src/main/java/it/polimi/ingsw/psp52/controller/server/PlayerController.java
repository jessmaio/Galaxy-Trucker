package it.polimi.ingsw.psp52.controller.server;

import it.polimi.ingsw.psp52.controller.spaceshipvisitors.*;
import it.polimi.ingsw.psp52.model.Player;
import it.polimi.ingsw.psp52.model.Tile;
import it.polimi.ingsw.psp52.model.components.*;
import it.polimi.ingsw.psp52.model.resources.*;
import it.polimi.ingsw.psp52.view.messages.dto.ResourcePlacement;
import it.polimi.ingsw.psp52.view.messages.dto.ResourceTransaction;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class PlayerController {

    private final Player player;

    private final Random rand = new Random();

    public PlayerController(Player player) {
        this.player = player;
        player.bindController(this);
    }

    public Player getPlayer() {
        return player;
    }

    public int throwDice() {
        return rand.nextInt(6) + 1;
    }

    public boolean storeResources(List<ResourceTransaction> resourceTransaction) {
        // Do transactions on copy to check if they are possible
        Tile[][] tiles = player.getSpaceship().copy().getTiles();
        List<Resource> grantedResources = new ArrayList<>(player.getGrantedResources());
        List<Resource> revokedResources = new ArrayList<>(player.getRevokedResources());
        // Checks if player has done only permitted actions (non-destructive: done on copies)
        if (!storeResourcesProcedure(resourceTransaction, tiles, grantedResources, revokedResources)) { //se non e vero entra nel if
            return false;
        }
        // Actually removes resources
        return storeResourcesProcedure(
                resourceTransaction,
                player.getSpaceship().getTiles(),
                player.getGrantedResources(),
                player.getRevokedResources()
        );
    }

    private boolean storeResourcesProcedure(List<ResourceTransaction> resourceTransaction, Tile[][] tiles, List<Resource> grantedResources, List<Resource> revokedResources) {
        List<Resource> actuallyRevokedResources = new ArrayList<>();
        for (ResourceTransaction transaction : resourceTransaction) {
            if (transaction.row() < 0 || transaction.row() >= tiles.length ||
                    transaction.col() < 0 || transaction.col() >= tiles[transaction.row()].length ||
                    transaction.index() < 0) {// questo if controlla se la riga e la colonna sono valide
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
                    }
                }
            }
        }

        for (Resource resource : revokedResources) {
            if (actuallyRevokedResources.contains(resource)) {
                actuallyRevokedResources.remove(resource);
            }
            else {
                return false;
            }
        }
        grantedResources.clear();
        revokedResources.clear();
        return true;
    }

    public List<Cannon> getCannons() {
        List<Cannon> cannons = new ArrayList<>();
        ComponentVisitor cv = new CannonVisitor();
        for (Tile[] tileRow : getPlayer().getSpaceship().getTiles()) {
            for (Tile tile : tileRow) {
                Component c = tile.getComponent();
                if (c != null && cv.visit(c)) {
                    cannons.add((Cannon) c);
                }
            }
        }
        return cannons;
    }

    public List<Engine> getEngines() {
        List<Engine> engines = new ArrayList<>();
        ComponentVisitor cv = new EngineVisitor();
        for (Tile[] tileRow : getPlayer().getSpaceship().getTiles()) {
            for (Tile tile : tileRow) {
                Component c = tile.getComponent();
                if (c != null && cv.visit(c)) {
                    engines.add((Engine) c);
                }
            }
        }
        return engines;
    }

    public List<Shield> getShields() {
        List<Shield> shields = new ArrayList<>();
        ComponentVisitor cv = new ShieldVisitor();
        for (Tile[] tileRow : getPlayer().getSpaceship().getTiles()) {
            for (Tile tile : tileRow) {
                Component c = tile.getComponent();
                if (c != null && cv.visit(c)) {
                    shields.add((Shield) c);
                }
            }
        }
        return shields;
    }

    public List<CargoHold> getCargoHolds() {
        List<CargoHold> cargoHolds = new ArrayList<>();
        ComponentVisitor cv = new CargoHoldVisitor();
        for (Tile[] tileRow : getPlayer().getSpaceship().getTiles()) {
            for (Tile tile : tileRow) {
                Component c = tile.getComponent();
                if (c != null && cv.visit(c)) {
                    cargoHolds.add((CargoHold) c);
                }
            }
        }
        return cargoHolds;
    }

    public List<Cabin> getCabins() {
        List<Cabin> cabins = new ArrayList<>();
        ComponentVisitor cv = new CabinVisitor();
        for (Tile[] tileRow : getPlayer().getSpaceship().getTiles()) {
            for (Tile tile : tileRow) {
                Component c = tile.getComponent();
                if (c != null && cv.visit(c)) {
                    cabins.add((Cabin) c);
                }
            }
        }
        return cabins;
    }

    public List<BatteryUnit> getBatteryUnits() {
        List<BatteryUnit> batteryUnits = new ArrayList<>();
        ComponentVisitor cv = new BatteryUnitVisitor();
        for (Tile[] tileRow : getPlayer().getSpaceship().getTiles()) {
            for (Tile tile : tileRow) {
                Component c = tile.getComponent();
                if (c != null && cv.visit(c)) {
                    batteryUnits.add((BatteryUnit) c);
                }
            }
        }
        return batteryUnits;
    }

    public List<LifeSupportSystem> getLifeSupportSystems() {
        List<LifeSupportSystem> lifeSupportSystems = new ArrayList<>();
        ComponentVisitor cv = new LifeSupportSystemVisitor();
        for (Tile[] tileRow : getPlayer().getSpaceship().getTiles()) {
            for (Tile tile : tileRow) {
                Component c = tile.getComponent();
                if (c != null && cv.visit(c)) {
                    lifeSupportSystems.add((LifeSupportSystem) c);
                }
            }
        }
        return lifeSupportSystems;
    }

    public int countExposedConnectors() {
        int count = 0;
        for (Tile[] tileRow : getPlayer().getSpaceship().getTiles()) {
            for (Tile tile : tileRow) {
                Component c = tile.getComponent();
                if (c != null) {
                    for (Connector connector : c.getConnectors().values()) {
                        if (connector.isExposed()) {
                            count++;
                        }
                    }
                }
            }
        }
        return count;
    }
}
