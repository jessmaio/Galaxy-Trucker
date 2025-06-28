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

    /**
     * Copies all the Tiles of the parameter's matrix into the spaceship's {@code tiles}.
     * Doesn't add tiles' components as it's defined in {@link Tile#copy()} method.
     * @param tiles         the tiles matrix to copy
     */
    private void copyTilesStructure(Tile[][] tiles) {
        for (int i = 0; i < tiles.length; i++) {
            for (int j = 0; j < tiles[i].length; j++) {
                this.tiles[i][j] = tiles[i][j].copy();
            }
        }
    }

    /**
     * Creates a new spaceship copying all the parameters of the original one.
     * @return              the copied spaceship
     */
    private Spaceship copyEmpty() {
        return new Spaceship(startingRow, startingCol, tiles, icon);
    }

    /**
     * Copies the spaceship's properties, and as opposed to {@link Spaceship#copyEmpty()}, copies the tiles' components.
     * @return              the copied spaceship
     */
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

    /**
     * For each tile in the tiles matrix, invokes {@link Tile#checkIntegrity(Tile[][])}.
     * @return              true if all tiles are marked as valid, false otherwise
     */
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

    /**
     * Divides the main spaceship into sub spaceships.
     * Some sub-spaceships can be excluded since they won't be eligible (the parameter {@code needsCrew} specifies the clauses):
     * in this case, the sub spaceships' components are discarded.
     * @param player        player to assign eventual discarded components
     * @param needsCrew     if true, only spaceships containing at least one crew member of type {@link CrewType#HUMAN} are returned.
     *                      If false, the requirement is that each of the returned spaceships must have at least one {@link Cabin} component
     * @return              the list of spaceships derived from the original spaceship
     */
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

    /**
     * Recursively tries to expand the current {@code spaceshipPiece} starting from the {@code component}.
     * @param spaceshipPiece    the piece to expand
     * @param component         the component
     * @param checkFrom         the direction not to check: it's already been checked by the previous call of this function
     * @param helperMatrix      a helper matrix corresponding to the spaceship's tiles:
     *                          1 signifies that the corresponding tile has already been visited and added to this or to another spaceship piece,
     *                          0 signifies a tile that has never been visited
     */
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

    /**
     * Links connectors of each of the spaceship's components to nearby components, if possible.
     */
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

    /**
     * Gets all the {@link Cannon} components of the spaceship.
     * @return              the list of all the spaceship's cannons
     */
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

    /**
     * Gets all the {@link Engine} components of the spaceship.
     * @return              the list of all the spaceship's engines
     */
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

    /**
     * Gets all the {@link Shield} components of the spaceship.
     * @return              the list of all the spaceship's shields
     */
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

    /**
     * Gets all the {@link CargoHold} components of the spaceship.
     * @return              The list of all the spaceship's cargo holds
     */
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

    /**
     * Gets all the {@link Cabin} components of the spaceship.
     * @return              the list of all the spaceship's cabins
     */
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

    /**
     * Gets all the {@link BatteryUnit} components of the spaceship.
     * @return              the list of all the spaceship's battery units
     */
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

    /**
     * Gets all the {@link LifeSupportSystem} components of the spaceship.
     * @return              the list of all the spaceship's life support systems
     */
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

    /**
     * Counts the components' exposed connectors.
     * @return              the number of exposed connectors
     */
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
