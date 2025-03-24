package it.polimi.ingsw.psp52.model;

import java.util.ArrayList;
import java.util.List;

public class Spaceship {
    private final int startingRow;
    private final int startingCol;
    private Tile[][] tiles;
    private String icon;

    public Spaceship(int startingRow, int startingCol, int rows, int cols, String icon) {
        this.startingRow = startingRow;
        this.startingCol = startingCol;
        this.tiles = new Tile[rows][cols];
        this.icon = icon;
    }

    public List<Tile> checkIntegrity(){
        List<Tile> checkIntegrityList = new ArrayList<Tile>();
        for(int i = 0; i < tiles.length; i++){
            for(int j = 0; j < tiles[i].length; j++){
                if(!this.tiles[i][j].checkIntergity(this.tiles)){
                    checkIntegrityList.add(this.tiles[i][j]);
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
}
