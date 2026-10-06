package view.client.tui.drawers.resources;

import model.resources.Battery;
import util.console.ConsoleColor;
import util.console.ConsoleString;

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
