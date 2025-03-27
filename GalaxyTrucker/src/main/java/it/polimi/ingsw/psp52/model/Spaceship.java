package it.polimi.ingsw.psp52.model;

import it.polimi.ingsw.psp52.model.components.Component;
import it.polimi.ingsw.psp52.model.resources.CrewType;

import java.util.ArrayList;
import java.util.Arrays;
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

    public Tile[][] getTiles() {
        return tiles;
    }

    public int getStartingCol() {
        return startingCol;
    }

    public int getStartingRow() {
        return startingRow;
    }

    private Spaceship copyEmpty() {
        Spaceship copy = new Spaceship(startingRow, startingCol, tiles.length, tiles[0].length, icon);
        for (int i = 0; i < tiles.length; i++) {
            for (int j = 0; j < tiles[i].length; j++) {
                copy.tiles[i][j] = tiles[i][j].copy();
            }
        }
        return copy;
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

    public List<Spaceship> getSpaceshipPieces(Player player) {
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

        //Only spaceships with human crew can be selected
        for (int i = 0; i < spaceshipPieces.size(); i++) {
            int humansCount = player.getController().getCabins().stream()
                    .flatMap((c) -> c.getCrew().stream())
                    .filter((c) -> c.getCrewType() == CrewType.HUMAN)
                    .mapToInt((c) -> 1).sum();
            if (humansCount == 0) {
                spaceshipPieces.remove(i);
                i--;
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
}
