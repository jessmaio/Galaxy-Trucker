package it.polimi.ingsw.psp52.view.client.tui.drawers.components;

import it.polimi.ingsw.psp52.model.components.SewerPipes;
import it.polimi.ingsw.psp52.util.console.ConsoleColor;
import it.polimi.ingsw.psp52.util.console.ConsoleString;

public class SewerPipesDrawer extends ComponentDrawer {
    private static final ConsoleString[][] sewerPipesRep = new ConsoleString[][]{
            new ConsoleString[]{ blank, new ConsoleString("╥", ConsoleColor.SILVER), blank, blank, blank },
            new ConsoleString[]{ blank, new ConsoleString("╫", ConsoleColor.SILVER), new ConsoleString("╬", ConsoleColor.SILVER), new ConsoleString("╫", ConsoleColor.SILVER), blank },
            new ConsoleString[]{ blank, blank, blank, new ConsoleString("╨", ConsoleColor.SILVER), blank },
    };

    private final SewerPipes sewerPipes;

    public SewerPipesDrawer(SewerPipes sewerPipes) {
        this.sewerPipes = sewerPipes;
    }

    @Override
    public ConsoleString[][] getMatrix() {
        return combineWithConnectors(sewerPipes, sewerPipesRep);
    }
}
