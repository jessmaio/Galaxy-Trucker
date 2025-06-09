package it.polimi.ingsw.psp52.view.client.tui.drawers.components;

import it.polimi.ingsw.psp52.model.components.*;
import it.polimi.ingsw.psp52.util.console.ConsoleString;

public final class ComponentDrawerFactory {

    private ComponentDrawerFactory() {

    }

    public static ComponentDrawer factory(Component component) {
        if (!component.isDiscovered()) {
            return new CoveredComponentDrawer();
        }
        return switch (component) {
            case BatteryUnit bu -> new BatteryUnitDrawer(bu);
            case Cabin c -> new CabinDrawer(c);
            case Cannon c -> new CannonDrawer(c);
            case CargoHold ch -> new CargoHoldDrawer(ch);
            case Engine e -> new EngineDrawer(e);
            case LifeSupportSystem lss -> new LifeSupportSystemDrawer(lss);
            case SewerPipes sp -> new SewerPipesDrawer(sp);
            case Shield s -> new ShieldDrawer(s);
            default -> new ComponentDrawer() {
                @Override
                public ConsoleString[][] getMatrix() {
                    return new ConsoleString[0][0];
                }
            };
        };
    }
}
