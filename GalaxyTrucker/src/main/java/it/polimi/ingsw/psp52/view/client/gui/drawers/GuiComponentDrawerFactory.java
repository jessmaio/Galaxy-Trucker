package it.polimi.ingsw.psp52.view.client.gui.drawers;

import it.polimi.ingsw.psp52.model.components.*;

public final class GuiComponentDrawerFactory {

    private GuiComponentDrawerFactory(){

    }

    public static GuiComponentDrawer factory(Component component) {
        if(component != null){
            return switch (component) {
                case BatteryUnit bu -> new GuiBatteryUnitDrawer(bu);
                case Cabin c -> new GuiCabinDrawer(c);
                case CargoHold ch -> new GuiCargoHoldDrawer(ch);
                case Cannon c -> new GuiCannonDrawer(c);
                case Engine e -> new GuiEngineDrawer(e);
                case Shield s -> new GuiShieldDrawer(s);
                default -> new GuiComponentDrawer();
            };
        }
        return new GuiComponentDrawer();
    }
}
