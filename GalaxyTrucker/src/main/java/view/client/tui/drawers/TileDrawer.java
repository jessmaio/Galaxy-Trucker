package view.client.tui.drawers;

import model.BuildingTile;
import model.Tile;
import util.console.ConsoleColor;
import util.console.ConsoleString;
import util.console.ConsoleUtils;
import view.client.tui.drawers.components.ComponentDrawer;
import view.client.tui.drawers.components.ComponentDrawerFactory;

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
