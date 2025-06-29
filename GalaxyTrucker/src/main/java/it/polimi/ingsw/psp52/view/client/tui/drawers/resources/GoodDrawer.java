package it.polimi.ingsw.psp52.view.client.tui.drawers.resources;

import it.polimi.ingsw.psp52.model.resources.Good;
import it.polimi.ingsw.psp52.util.console.ConsoleColor;
import it.polimi.ingsw.psp52.util.console.ConsoleString;

public class GoodDrawer extends ResourceDrawer {
    private final Good good;

    public GoodDrawer(Good good) {
        this.good = good;
    }

    @Override
    protected ConsoleString getRep() {
        return new ConsoleString("■", ConsoleColor.valueOf(good.getGoodType().name()));
    }
}
