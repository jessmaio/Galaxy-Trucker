package it.polimi.ingsw.psp52.view.client.drawers.components;

import it.polimi.ingsw.psp52.model.components.LifeSupportSystem;
import it.polimi.ingsw.psp52.util.console.ConsoleColor;
import it.polimi.ingsw.psp52.util.console.ConsoleString;

public class LifeSupportSystemDrawer extends ComponentDrawer {
    private final LifeSupportSystem lifeSupportSystem;

    public LifeSupportSystemDrawer(LifeSupportSystem lifeSupportSystem) {
        this.lifeSupportSystem = lifeSupportSystem;
    }

    @Override
    public void draw(int baseRow, int baseCol) {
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
        print(combineWithConnectors(lifeSupportSystem, componentMatrix), baseRow, baseCol);
    }
}
