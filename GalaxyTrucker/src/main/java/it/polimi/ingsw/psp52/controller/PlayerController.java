package it.polimi.ingsw.psp52.controller;

import it.polimi.ingsw.psp52.controller.visitors.*;
import it.polimi.ingsw.psp52.model.Player;
import it.polimi.ingsw.psp52.model.Tile;
import it.polimi.ingsw.psp52.model.cards.Card;
import it.polimi.ingsw.psp52.model.components.*;
import it.polimi.ingsw.psp52.model.resources.Resource;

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
        return rand.nextInt(6) + rand.nextInt(6) + 2;
    }

    public boolean chooseToUse(Card card) {
        return true; // TODO: implement view request
    }

    public boolean askActivationCost(Component component, Resource resource, int quantity) {
        // TODO: implement view request
        boolean viewResponse = true;
        if (viewResponse) {
            resource.revoke(player, quantity);
            // TODO: controller method to remove resource from buffer
        }
        return viewResponse;
    }

    public int chooseOne(String[] options) {
        // TODO: implement view request
        if(options.length > 0){
            int viewResponse = rand.nextInt(options.length);
            if (viewResponse >= 0 && viewResponse < options.length) {
                return viewResponse;
            }
            return -1;
        }
        return -1;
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

    public List<LifeSupportSystem> letLifeSupportSystems() {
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
}
