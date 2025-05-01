package it.polimi.ingsw.psp52.view.client.drawers;

import it.polimi.ingsw.psp52.model.Spaceship;
import it.polimi.ingsw.psp52.util.console.ConsoleUtils;

public class SpaceshipDrawer implements Drawer {
    private final Spaceship spaceship;

    public SpaceshipDrawer(Spaceship spaceship) {
        this.spaceship = spaceship;
    }

    @Override
    public void draw(int baseRow, int baseCol) {
        ConsoleUtils.saveCursorPosition();
        ConsoleUtils.saveColor();
        for (int row = 0; row < spaceship.getTiles().length; row++) {
            ConsoleUtils.printToAndRestore(String.valueOf(row + spaceship.getStartingRow()), baseRow + 2 + row * 3, baseCol);
            for (int col = 0; col < spaceship.getTiles()[row].length; col++) {
                if (row == 0) {
                    ConsoleUtils.printToAndRestore(String.valueOf(col + spaceship.getStartingCol()), baseRow, baseCol + 4 + col * 5);
                }
                TileDrawer drawer = new TileDrawer(spaceship.getTiles()[row][col]);
                drawer.draw(baseRow + 1 + row * 3, baseCol + 2 + col * 5);
            }
        }
        ConsoleUtils.restoreCursorPosition();
        ConsoleUtils.restoreColor();
    }
}
