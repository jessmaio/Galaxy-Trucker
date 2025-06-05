package it.polimi.ingsw.psp52.util.generators;

import it.polimi.ingsw.psp52.model.*;

public final class SpaceshipsGenerator {
    private SpaceshipsGenerator() {

    }

    public synchronized static Spaceship generateSpaceship(GameLevel level, Player player) {
        Spaceship spaceship;
        Tile[][] tiles;
        switch (level) {
            case FIRST_FLIGHT, ONE -> {
                tiles = new Tile[5][7];
                for (int i = 0; i < tiles.length; i++) {
                    for (int j = 0; j < tiles[i].length; j++) {
                        if (i == 0 && j == 3) {
                            tiles[i][j] = new BuildingTile(i, j);
                        }
                        else if (i == 1 && j >= 2 && j <= 4) {
                            tiles[i][j] = new BuildingTile(i, j);
                        }
                        else if (i >= 2 && j >= 1 && j <= 5 && (i != 4 || j != 3)) {
                            tiles[i][j] = new BuildingTile(i, j);
                        }
                        else {
                            tiles[i][j] = new EmptyTile(i, j);
                        }
                    }
                }
                spaceship = new Spaceship(5, 4, tiles, "cardboard/spaceship-first_flight.jpg");
                spaceship.getTiles()[2][3].setPlaceable(true);
                spaceship.getTiles()[2][3].addComponent(spaceship.getTiles(), ComponentsGenerator.getCentralCabin(player.getColor()), false);
            }
            case TWO -> {
                tiles = new Tile[5][7];
                for (int i = 0; i < tiles.length; i++) {
                    for (int j = 0; j < tiles[i].length; j++) {
                        if (i == 0 && (j == 2 || j == 4)) {
                            tiles[i][j] = new BuildingTile(i, j);
                        }
                        else if (i == 1 && j >= 1 && j <= 5) {
                            tiles[i][j] = new BuildingTile(i, j);
                        }
                        else if (i >= 2 && !(i == 4 && j == 3)) {
                            tiles[i][j] = new BuildingTile(i, j);
                        }
                        else {
                            tiles[i][j] = new EmptyTile(i, j);
                        }
                    }
                }
                spaceship = new Spaceship(5, 4, tiles, "cardboard/spaceship-three.jpg");
                spaceship.getTiles()[2][3].setPlaceable(true);
                spaceship.getTiles()[2][3].addComponent(spaceship.getTiles(), ComponentsGenerator.getCentralCabin(player.getColor()), false);
            }
            default -> spaceship = null;
        }
        return spaceship;
    }
}
