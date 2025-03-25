package it.polimi.ingsw.psp52.model;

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

    public List<Spaceship> getSpaceshipPieces() {
        List<Spaceship> spaceships = new ArrayList<>();
        // TODO: implement algorithm
        return spaceships;
    }
}
