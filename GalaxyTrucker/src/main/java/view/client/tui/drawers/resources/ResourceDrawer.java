package view.client.tui.drawers.resources;

import util.console.ConsoleString;
import util.console.ConsoleUtils;
import view.client.tui.drawers.Drawer;

public abstract class ResourceDrawer implements Drawer {
    protected abstract ConsoleString getRep();

    @Override
    public void draw(int baseRow, int baseCol) {
        ConsoleUtils.printToAndRestore(getRep(), baseRow, baseCol);
    }
}
