package it.polimi.ingsw.psp52.model;

import it.polimi.ingsw.psp52.controller.spaceshipvisitors.*;
import it.polimi.ingsw.psp52.model.components.*;
import it.polimi.ingsw.psp52.model.resources.CrewType;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class Spaceship implements Serializable {
    private final int startingRow;
    private final int startingCol;
    private final Tile[][] tiles;
    private final String icon;

    public Spaceship(int startingRow, int startingCol, Tile[][] tiles, String icon) {
        this.startingRow = startingRow;
        this.startingCol = startingCol;
        this.icon = icon;
        this.tiles = new Tile[tiles.length][tiles[0].length];
        copyTilesStructure(tiles); // It remains because it's needed for a spaceship piece
    }

    public int getStartingRow() {
        return startingRow;
    }

    public int getStartingCol() {
        return startingCol;
    }

    public String getIcon() {
        return icon;
    }

    public Tile[][] getTiles() {
        return tiles;
    }

    private void copyTilesStructure(Tile[][] tiles) {
        for (int i = 0; i < tiles.length; i++) {
            for (int j = 0; j < tiles[i].length; j++) {
                this.tiles[i][j] = tiles[i][j].copy();
            }
        }
    }

    private Spaceship copyEmpty() {
        return new Spaceship(startingRow, startingCol, tiles, icon);
    }

    public Spaceship copy() {
        Spaceship copy = copyEmpty();
        copy.copyTilesStructure(tiles);
        for (int i = 0; i < tiles.length; i++) {
            for (int j = 0; j < tiles[i].length; j++) {
                if (tiles[i][j].getComponent() != null) {
                    copy.tiles[i][j].addComponent(tiles, tiles[i][j].getComponent().copy(), true);
                }
            }
        }
        return copy;
    }

    public boolean checkIntegrity() {
        for (Tile[] tilesRow : tiles) {
            for (Tile tile : tilesRow) {
                tile.setValid(true);
            }
        }

        for (Tile[] tilesRow : tiles) {
            for (Tile tile : tilesRow) {
                tile.checkIntegrity(tiles);
            }
        }

        for (Tile[] tilesRow : tiles) {
            for (Tile tile : tilesRow) {
                if (!tile.isValid()) {
                    return false;
                }
            }
        }
        return true;
    }

    public List<Spaceship> getSpaceshipPieces(Player player, boolean needsCrew) {
        List<Spaceship> spaceshipPieces = new ArrayList<>();
        int[][] helperMatrix = new int[tiles.length][tiles[0].length];
        boolean stillComponents;
        do {
            int inspectedRow = 0;
            int inspectedCol;
            Component startingComponent;
            stillComponents = false;
            int helperMatrixValue;
            do {
                inspectedCol = 0;
                do {
                    startingComponent = tiles[inspectedRow][inspectedCol].getComponent();
                    helperMatrixValue = helperMatrix[inspectedRow][inspectedCol];
                    inspectedCol++;
                } while ((startingComponent == null || helperMatrixValue != 0) && inspectedCol < tiles[inspectedRow].length);
                inspectedRow++;
            } while ((startingComponent == null || helperMatrixValue != 0) && inspectedRow < tiles.length);
            if (startingComponent != null) {
                stillComponents = true;
                spaceshipPieces.add(copyEmpty());
                expandSpaceship(spaceshipPieces.getLast(), startingComponent, Direction.LEFT, helperMatrix);
            }
        } while (stillComponents);

        //Only spaceships with human crew or with cabins to host them can be selected
        List<Spaceship> removedSpaceshipPieces = new ArrayList<>();
        List<Cabin> cabins = getCabins();
        for (int i = 0; i < spaceshipPieces.size(); i++) {
            boolean flaggedToRemove;
            List<Component> spaceshipPieceComponents = Arrays.stream(spaceshipPieces.get(i).getTiles())
                    .flatMap(Arrays::stream).map(Tile::getComponent).filter(Objects::nonNull).toList();
            List<Cabin> cabinsInPiece = cabins.stream().filter(spaceshipPieceComponents::contains).toList();
            if (needsCrew) {
                flaggedToRemove = cabinsInPiece.stream()
                        .flatMap((c) -> c.getCrew().stream())
                        .noneMatch((c) -> c.getCrewType() == CrewType.HUMAN);
            }
            else {
                flaggedToRemove = cabinsInPiece.isEmpty();
            }
            if (flaggedToRemove) {
                removedSpaceshipPieces.add(spaceshipPieces.remove(i));
                i--;
            }
        }
        for (Spaceship spaceshipPiece : removedSpaceshipPieces) {
            for (Tile[] tileRow : spaceshipPiece.getTiles()) {
                for (Tile tile : tileRow) {
                    Component component = tile.removeComponent(tiles);
                    if (component != null) {
                        player.discardComponent(component.getRow(), component.getColumn());
                    }
                }
            }
        }
        return spaceshipPieces;
    }

    private void expandSpaceship(Spaceship spaceshipPiece, Component component, Direction checkFrom, int[][] helperMatrix) {
        // Exit condition (component is null, shouldn't happen)
        if (component == null) {
            return;
        }

        int row = component.getRow();
        int col = component.getColumn();
        // Exit condition (out of bounds)
        if (row < 0 || row > tiles.length || col < 0 || col > tiles[row].length) {
            return;
        }
        //Component already visited
        if (helperMatrix[row][col] != 0) {
            return;
        }
        helperMatrix[row][col] = 1;
        // Recursively look around to attach new components
        spaceshipPiece.getTiles()[row][col] = tiles[row][col];
        for (Direction direction : Arrays.stream(Direction.values()).filter((d) -> d != checkFrom).toList()) {
            Component neighbor = component.getNeighborComponent(tiles, direction);
            if (component.isConnectedTo(neighbor)) {
                expandSpaceship(spaceshipPiece, neighbor, direction.getOpposite(), helperMatrix);
            }
        }
    }

    public void linkConnectors() {
        for (Tile[] tilesRow : tiles) {
            for (Tile tile : tilesRow) {
                Component component = tile.getComponent();
                if (component != null) {
                    for (Direction direction : component.getConnectors().keySet()) {
                        component.getConnectors().get(direction)
                                .setExposed(!component.isConnectedTo(component.getNeighborComponent(tiles, direction)));
                    }
                }
            }
        }
    }

    public List<Cannon> getCannons() {
        List<Cannon> cannons = new ArrayList<>();
        ComponentVisitor cv = new CannonVisitor();
        for (Tile[] tileRow : tiles) {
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
        for (Tile[] tileRow : tiles) {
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
        for (Tile[] tileRow : tiles) {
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
        for (Tile[] tileRow : tiles) {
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
        for (Tile[] tileRow : tiles) {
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
        for (Tile[] tileRow : tiles) {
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
        for (Tile[] tileRow : tiles) {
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
        for (Tile[] tileRow : tiles) {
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
