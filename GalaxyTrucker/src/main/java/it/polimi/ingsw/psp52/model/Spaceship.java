package it.polimi.ingsw.psp52.model;

import java.util.ArrayList;

public class Spaceship {
    int startingRow;
    int startingCol;
    Tile[][] tiles;
    String icon;

    public Spaceship(int startingRow, int startingCol, int rows, int cols, String icon) {
        this.startingRow = startingRow;
        this.startingCol = startingCol;
        this.tiles = new Tile[rows][cols];
        this.icon = icon;
    }

    public boolean addComponent(Component component, int row, int column){
        return this.tiles[row][column].addComponent(this.tiles, component);
    }

    public Component removeComponent(int row, int column){
        return this.tiles[row][column].removeComponent(this.tiles);
    }

    public List<Tile> canStoreResource(Resource resource){
        List<Tile> canStoreResourceList = new ArrayList<Tile>();
        for(int i = 0; i < tiles.length; i++){
            for(int j = 0; j < tiles[i].length; j++){
                if(tiles[i][j].canStoredResource(resource) == true){
                    canStoreResourceList.add(this.tiles[i][j]);
                }
            }
        }
        return canStoreResourceList;
    }

    public float countStoredResource(Resource resource){
        float count = 0;
        for(int i = 0; i < tiles.length; i++){
            for(int j = 0; j < tiles[i].length; j++){
                count += tiles[i][j].countStoredResource(resource);
            }
        }
    }

    public List<Tile> checkIntegrity(){
        List<Tile> checkIntegrityList = new ArrayList<Tile>();
        for(int i = 0; i < tiles.length; i++){
            for(int j = 0; j < tiles[i].length; j++){
                if(this.tiles[i][j].checkIntergity(this.tiles) == false){
                    checkIntegrityList.add(this.tiles[i][j]);
                }
            }
        }
        return checkIntegrityList;
    }

    public Tile[][] getTiles() {
        return tiles;
    }

}
