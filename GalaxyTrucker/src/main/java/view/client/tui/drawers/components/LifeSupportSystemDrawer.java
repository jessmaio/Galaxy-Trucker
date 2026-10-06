package view.client.tui.drawers.components;

import model.components.LifeSupportSystem;
import util.console.ConsoleColor;
import util.console.ConsoleString;

public class LifeSupportSystemDrawer extends ComponentDrawer {
    private final LifeSupportSystem lifeSupportSystem;

    public LifeSupportSystemDrawer(LifeSupportSystem lifeSupportSystem) {
        this.lifeSupportSystem = lifeSupportSystem;
    }

    @Override
    public ConsoleString[][] getMatrix() {
        ConsoleString lssRep;
        switch (lifeSupportSystem.getAlienType()) {
            case PURPLE_ALIEN -> lssRep = new ConsoleString("▣", ConsoleColor.PURPLE);
            case BROWN_ALIEN -> lssRep = new ConsoleString("▣", ConsoleColor.OLIVE);
            default -> lssRep = new ConsoleString(" ", ConsoleColor.WHITE);
        }
        ConsoleString[][] componentMatrix = new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("╪", ConsoleColor.SILVER), lssRep, new ConsoleString("╪", ConsoleColor.SILVER), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        };
        return combineWithConnectors(lifeSupportSystem, componentMatrix);
    }
}
