package it.polimi.ingsw.psp52.view.client.tui.drawers.resources;

import it.polimi.ingsw.psp52.util.console.ConsoleString;
import it.polimi.ingsw.psp52.util.console.ConsoleUtils;
import it.polimi.ingsw.psp52.view.client.tui.drawers.Drawer;

public abstract class ResourceDrawer implements Drawer {
    protected abstract ConsoleString getRep();

    @Override
    public void draw(int baseRow, int baseCol) {
        ConsoleUtils.printToAndRestore(getRep(), baseRow, baseCol);
    }
}
