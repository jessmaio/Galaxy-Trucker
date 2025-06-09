package it.polimi.ingsw.psp52.view.client.tui.drawers;

import it.polimi.ingsw.psp52.model.BuildingTile;
import it.polimi.ingsw.psp52.model.Tile;
import it.polimi.ingsw.psp52.util.console.ConsoleColor;
import it.polimi.ingsw.psp52.util.console.ConsoleString;
import it.polimi.ingsw.psp52.util.console.ConsoleUtils;
import it.polimi.ingsw.psp52.view.client.tui.drawers.components.ComponentDrawer;
import it.polimi.ingsw.psp52.view.client.tui.drawers.components.ComponentDrawerFactory;

public class TileDrawer implements Drawer {
    private final Tile tile;
    private final boolean highlight;

    public TileDrawer(Tile tile) {
        this(tile, false);
    }

    public TileDrawer(Tile tile, boolean highlight) {
        this.tile = tile;
        this.highlight = highlight;
    }

    @Override
    public void draw(int baseRow, int baseCol) {
        if (tile == null) {
            return;
        }
        switch (tile) {
            case BuildingTile b -> {
                if (b.isPlaceable() && highlight) {
                    ConsoleUtils.saveCursorPosition();
                    ConsoleUtils.saveColor();
                    for (int i = 0; i < 3; i++) {
                        for (int j = 0; j < 5; j++) {
                            ConsoleUtils.printTo(new ConsoleString("█", ConsoleColor.GREEN), baseRow + i, baseCol + j);
                        }
                    }
                    ConsoleUtils.restoreCursorPosition();
                    ConsoleUtils.restoreColor();
                }
                else if (b.getComponent() == null && highlight) {
                    ConsoleUtils.saveCursorPosition();
                    ConsoleUtils.saveColor();
                    for (int i = 0; i < 3; i++) {
                        for (int j = 0; j < 5; j++) {
                            ConsoleUtils.printTo(new ConsoleString("█", ConsoleColor.GREY), baseRow + i, baseCol + j);
                        }
                    }
                    ConsoleUtils.restoreCursorPosition();
                    ConsoleUtils.restoreColor();
                }
                else if (b.getComponent() != null) {
                    ComponentDrawer drawer = ComponentDrawerFactory.factory(b.getComponent());
                    if (b.isValid()) {
                        drawer.draw(baseRow, baseCol);
                    }
                    else {
                        drawer.draw(baseRow, baseCol, ConsoleColor.RED);
                    }
                }
            }
            default -> {

            }
        }
    }
}
