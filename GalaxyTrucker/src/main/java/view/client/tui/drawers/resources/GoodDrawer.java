package view.client.tui.drawers.resources;

import model.resources.Good;
import util.console.ConsoleColor;
import util.console.ConsoleString;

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
