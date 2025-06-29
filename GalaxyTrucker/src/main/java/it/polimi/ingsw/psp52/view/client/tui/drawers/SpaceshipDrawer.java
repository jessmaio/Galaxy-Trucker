package it.polimi.ingsw.psp52.view.client.tui.drawers;

import it.polimi.ingsw.psp52.model.Spaceship;
import it.polimi.ingsw.psp52.util.console.ConsoleUtils;

public class SpaceshipDrawer implements Drawer {
    private final Spaceship spaceship;
    private final boolean highlight;

    public SpaceshipDrawer(Spaceship spaceship) {
        this(spaceship, false);
    }

    public SpaceshipDrawer(Spaceship spaceship, boolean highlight) {
        this.spaceship = spaceship;
        this.highlight = highlight;
    }

    @Override
    public void draw(int baseRow, int baseCol) {
        for (int row = 0; row < spaceship.getTiles().length; row++) {
            ConsoleUtils.printToAndRestore(String.valueOf(row + spaceship.getStartingRow()), baseRow + 2 + row * 3, baseCol);
            for (int col = 0; col < spaceship.getTiles()[row].length; col++) {
                if (row == 0) {
                    ConsoleUtils.printToAndRestore(String.valueOf(col + spaceship.getStartingCol()), baseRow, baseCol + 4 + col * 5);
                }
                TileDrawer drawer = new TileDrawer(spaceship.getTiles()[row][col], highlight);
                drawer.draw(baseRow + 1 + row * 3, baseCol + 2 + col * 5);
            }
        }
    }
}
