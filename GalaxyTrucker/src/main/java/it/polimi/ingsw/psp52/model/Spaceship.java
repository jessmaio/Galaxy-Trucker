package it.polimi.ingsw.psp52.model;

import it.polimi.ingsw.psp52.model.components.*;
import it.polimi.ingsw.psp52.model.components.visitors.*;

import java.util.ArrayList;
import java.util.List;

public class Spaceship {
    private final int startingRow;
    private final int startingCol;
    private final Tile[][] tiles;
    private final String icon;

    public Spaceship(int startingRow, int startingCol, int rows, int cols, String icon) {
        this.startingRow = startingRow;
        this.startingCol = startingCol;
        this.tiles = new Tile[rows][cols];
        this.icon = icon;
    }

    public List<Tile> checkIntegrity() {
        List<Tile> checkIntegrityList = new ArrayList<>();
        for (Tile[] tileRow : tiles) {
            for (Tile tile : tileRow) {
                if (!tile.checkIntegrity(tiles)) {
                    checkIntegrityList.add(tile);
                }
            }
        }
        return checkIntegrityList;
    }

    public Tile[][] getTiles() {
        return tiles;
    }

    public int getStartingCol() {
        return startingCol;
    }

    public int getStartingRow() {
        return startingRow;
    }

    public List<Cannon> getCannons() {
        List<Cannon> cannons = new ArrayList<>();
        ComponentVisitor cv = new CannonVisitor();
        for (Tile[] tileRow : tiles) {
            for (Tile tile : tileRow) {
                Component c = tile.getComponent();
                if (c != null && c.testType(cv)) {
                    cannons.add((Cannon) c);
                }
            }
        }
        return cannons;
    }

    public List<Engine> getEngines() {
        List<Engine> engines = new ArrayList<>();
        ComponentVisitor cv = new EngineVisitor();
        for (Tile[] tileRow : tiles) {
            for (Tile tile : tileRow) {
                Component c = tile.getComponent();
                if (c != null && c.testType(cv)) {
                    engines.add((Engine) c);
                }
            }
        }
        return engines;
    }

    public List<Shield> getShields() {
        List<Shield> shields = new ArrayList<>();
        ComponentVisitor cv = new ShieldVisitor();
        for (Tile[] tileRow : tiles) {
            for (Tile tile : tileRow) {
                Component c = tile.getComponent();
                if (c != null && c.testType(cv)) {
                    shields.add((Shield) c);
                }
            }
        }
        return shields;
    }

    public List<CargoHold> getCargoHolds() {
        List<CargoHold> cargoHolds = new ArrayList<>();
        ComponentVisitor cv = new CargoHoldVisitor();
        for (Tile[] tileRow : tiles) {
            for (Tile tile : tileRow) {
                Component c = tile.getComponent();
                if (c != null && c.testType(cv)) {
                    cargoHolds.add((CargoHold) c);
                }
            }
        }
        return cargoHolds;
    }

    public List<Cabin> getCabins() {
        List<Cabin> cabins = new ArrayList<>();
        ComponentVisitor cv = new CabinVisitor();
        for (Tile[] tileRow : tiles) {
            for (Tile tile : tileRow) {
                Component c = tile.getComponent();
                if (c != null && c.testType(cv)) {
                    cabins.add((Cabin) c);
                }
            }
        }
        return cabins;
    }

    public List<BatteryUnit> getBatteryUnits() {
        List<BatteryUnit> batteryUnits = new ArrayList<>();
        ComponentVisitor cv = new BatteryUnitVisitor();
        for (Tile[] tileRow : tiles) {
            for (Tile tile : tileRow) {
                Component c = tile.getComponent();
                if (c != null && c.testType(cv)) {
                    batteryUnits.add((BatteryUnit) c);
                }
            }
        }
        return batteryUnits;
    }

    public List<LifeSupportSystem> letLifeSupportSystems() {
        List<LifeSupportSystem> lifeSupportSystems = new ArrayList<>();
        ComponentVisitor cv = new LifeSupportSystemVisitor();
        for (Tile[] tileRow : tiles) {
            for (Tile tile : tileRow) {
                Component c = tile.getComponent();
                if (c != null && c.testType(cv)) {
                    lifeSupportSystems.add((LifeSupportSystem) c);
                }
            }
        }
        return lifeSupportSystems;
    }

    public List<Spaceship> getSpaceshipPieces() {
        List<Spaceship> spaceships = new ArrayList<>();

    }
}
