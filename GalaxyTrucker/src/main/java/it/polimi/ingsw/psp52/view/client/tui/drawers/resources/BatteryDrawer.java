package it.polimi.ingsw.psp52.view.client.tui.drawers.resources;

import it.polimi.ingsw.psp52.model.resources.Battery;
import it.polimi.ingsw.psp52.util.console.ConsoleColor;
import it.polimi.ingsw.psp52.util.console.ConsoleString;

public class BatteryDrawer extends ResourceDrawer {
    private final Battery battery;

    public BatteryDrawer(Battery battery) {
        this.battery = battery;
    }

    @Override
    protected ConsoleString getRep() {
        return new ConsoleString("⬮", ConsoleColor.GREEN);
    }
}
