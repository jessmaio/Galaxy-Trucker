package it.polimi.ingsw.psp52.view.client.tui.drawers.components;

import it.polimi.ingsw.psp52.util.console.ConsoleColor;
import it.polimi.ingsw.psp52.util.console.ConsoleString;

public class CoveredComponentDrawer extends ComponentDrawer {
    @Override
    public ConsoleString[][] getMatrix() {
        ConsoleString[][] componentCovered = new ConsoleString[][]{
                new ConsoleString[]{ new ConsoleString("┌", ConsoleColor.WHITE), new ConsoleString("─", ConsoleColor.WHITE), new ConsoleString("─", ConsoleColor.WHITE), new ConsoleString("─", ConsoleColor.WHITE), new ConsoleString("┐", ConsoleColor.WHITE) },
                new ConsoleString[]{ new ConsoleString("│", ConsoleColor.WHITE), blank, blank, blank, new ConsoleString("│", ConsoleColor.WHITE) },
                new ConsoleString[]{ new ConsoleString("└", ConsoleColor.WHITE), new ConsoleString("─", ConsoleColor.WHITE), new ConsoleString("─", ConsoleColor.WHITE), new ConsoleString("─", ConsoleColor.WHITE), new ConsoleString("┘", ConsoleColor.WHITE) },
        };

        return componentCovered;
    }
}
