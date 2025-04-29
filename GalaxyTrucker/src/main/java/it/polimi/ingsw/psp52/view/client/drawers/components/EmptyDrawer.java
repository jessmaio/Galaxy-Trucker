package it.polimi.ingsw.psp52.view.client.drawers.components;

import it.polimi.ingsw.psp52.util.console.ConsoleString;

public class EmptyDrawer extends ComponentDrawer {
    private static final ConsoleString[][] blankRep = new ConsoleString[][]{
            new ConsoleString[]{ blank, blank, blank, blank, blank },
            new ConsoleString[]{ blank, blank, blank, blank, blank },
            new ConsoleString[]{ blank, blank, blank, blank, blank },
    };

    public EmptyDrawer() {

    }

    @Override
    public void draw(int baseRow, int baseCol) {
        print(blankRep, baseRow, baseCol);
    }
}
