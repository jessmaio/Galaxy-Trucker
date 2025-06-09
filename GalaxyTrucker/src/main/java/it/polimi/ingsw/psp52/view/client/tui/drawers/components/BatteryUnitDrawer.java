package it.polimi.ingsw.psp52.view.client.tui.drawers.components;

import it.polimi.ingsw.psp52.model.components.BatteryUnit;
import it.polimi.ingsw.psp52.util.console.ConsoleColor;
import it.polimi.ingsw.psp52.util.console.ConsoleString;

import java.util.ArrayList;
import java.util.List;

public class BatteryUnitDrawer extends ComponentDrawer {
    private final BatteryUnit batteryUnit;

    public BatteryUnitDrawer(BatteryUnit batteryUnit) {
        this.batteryUnit = batteryUnit;
    }

    @Override
    public ConsoleString[][] getMatrix() {
        List<ConsoleString> batteriesRep = new ArrayList<>(3);
        for (int i = 0; i < batteryUnit.getMaxCapacity(); i++) {
            if (batteryUnit.getBattery(i) == null) {
                batteriesRep.add(new ConsoleString("⬮", ConsoleColor.GREY));
            }
            else {
                batteriesRep.add(new ConsoleString("⬮", ConsoleColor.GREEN));
            }
        }
        while (batteriesRep.size() < 3) {
            batteriesRep.add(1, new ConsoleString(" ", ConsoleColor.WHITE));
        }
        ConsoleString[][] componentMatrix = new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, batteriesRep.get(0), batteriesRep.get(1), batteriesRep.get(2), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        };
        return combineWithConnectors(batteryUnit, componentMatrix);
    }
}
