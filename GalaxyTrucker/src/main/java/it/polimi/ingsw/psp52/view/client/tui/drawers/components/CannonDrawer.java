package it.polimi.ingsw.psp52.view.client.tui.drawers.components;

import it.polimi.ingsw.psp52.model.Direction;
import it.polimi.ingsw.psp52.model.components.Cannon;
import it.polimi.ingsw.psp52.util.console.ConsoleColor;
import it.polimi.ingsw.psp52.util.console.ConsoleString;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

public class CannonDrawer extends ComponentDrawer {
    private static final Map<String, Map<Direction, ConsoleString[][]>> cannonsRep = new HashMap<>();
    static {
        cannonsRep.put("Cannon", new EnumMap<>(Direction.class));
        cannonsRep.get("Cannon").put(Direction.UP, new ConsoleString[][]{
                new ConsoleString[]{blank, new ConsoleString("┌", ConsoleColor.GREY), new ConsoleString("║", ConsoleColor.FUCHSIA), new ConsoleString("┐", ConsoleColor.GREY), blank},
                new ConsoleString[]{blank, new ConsoleString("╪", ConsoleColor.FUCHSIA), new ConsoleString("█", ConsoleColor.FUCHSIA), new ConsoleString("╪", ConsoleColor.FUCHSIA), blank},
                new ConsoleString[]{blank, blank, blank, blank, blank},
        });
        cannonsRep.get("Cannon").put(Direction.DOWN, new ConsoleString[][]{
                new ConsoleString[]{blank, blank, blank, blank, blank},
                new ConsoleString[]{blank, new ConsoleString("╪", ConsoleColor.FUCHSIA), new ConsoleString("█", ConsoleColor.FUCHSIA), new ConsoleString("╪", ConsoleColor.FUCHSIA), blank},
                new ConsoleString[]{blank, new ConsoleString("└", ConsoleColor.GREY), new ConsoleString("║", ConsoleColor.FUCHSIA), new ConsoleString("┘", ConsoleColor.GREY), blank},
        });
        cannonsRep.get("Cannon").put(Direction.LEFT, new ConsoleString[][]{
                new ConsoleString[]{blank, blank, blank, blank, blank},
                new ConsoleString[]{new ConsoleString("═", ConsoleColor.FUCHSIA), new ConsoleString("═", ConsoleColor.FUCHSIA), new ConsoleString("█", ConsoleColor.FUCHSIA), new ConsoleString("█", ConsoleColor.FUCHSIA), blank},
                new ConsoleString[]{blank, blank, blank, blank, blank},
        });
        cannonsRep.get("Cannon").put(Direction.RIGHT, new ConsoleString[][]{
                new ConsoleString[]{blank, blank, blank, blank, blank},
                new ConsoleString[]{blank, new ConsoleString("█", ConsoleColor.FUCHSIA), new ConsoleString("█", ConsoleColor.FUCHSIA), new ConsoleString("═", ConsoleColor.FUCHSIA), new ConsoleString("═", ConsoleColor.FUCHSIA)},
                new ConsoleString[]{blank, blank, blank, blank, blank},
        });

        cannonsRep.put("Double Cannon", new EnumMap<>(Direction.class));
        cannonsRep.get("Double Cannon").put(Direction.UP, new ConsoleString[][]{
                new ConsoleString[]{blank, new ConsoleString("║", ConsoleColor.FUCHSIA), new ConsoleString("\u2003", ConsoleColor.WHITE), new ConsoleString("║", ConsoleColor.FUCHSIA), blank},
                new ConsoleString[]{blank, new ConsoleString("█", ConsoleColor.GREEN), new ConsoleString("╦", ConsoleColor.GREEN), new ConsoleString("█", ConsoleColor.GREEN), blank},
                new ConsoleString[]{blank, blank, blank, blank, blank},
        });
        cannonsRep.get("Double Cannon").put(Direction.DOWN, new ConsoleString[][]{
                new ConsoleString[]{blank, blank, blank, blank, blank},
                new ConsoleString[]{blank, new ConsoleString("█", ConsoleColor.GREEN), new ConsoleString("╩", ConsoleColor.GREEN), new ConsoleString("█", ConsoleColor.GREEN), blank},
                new ConsoleString[]{blank, new ConsoleString("║", ConsoleColor.FUCHSIA), new ConsoleString("\u2003", ConsoleColor.WHITE), new ConsoleString("║", ConsoleColor.FUCHSIA), blank},
        });
        cannonsRep.get("Double Cannon").put(Direction.LEFT, new ConsoleString[][]{
                new ConsoleString[]{blank, blank, blank, blank, blank},
                new ConsoleString[]{new ConsoleString("\uD834\uDF06", ConsoleColor.FUCHSIA), new ConsoleString("\uD834\uDF06", ConsoleColor.FUCHSIA), new ConsoleString("█", ConsoleColor.GREEN), new ConsoleString("█", ConsoleColor.GREEN), blank},
                new ConsoleString[]{blank, blank, blank, blank, blank},
        });
        cannonsRep.get("Double Cannon").put(Direction.RIGHT, new ConsoleString[][]{
                new ConsoleString[]{blank, blank, blank, blank, blank},
                new ConsoleString[]{blank, new ConsoleString("█", ConsoleColor.GREEN), new ConsoleString("█", ConsoleColor.GREEN), new ConsoleString("\uD834\uDF06", ConsoleColor.FUCHSIA), new ConsoleString("\uD834\uDF06", ConsoleColor.FUCHSIA)},
                new ConsoleString[]{blank, blank, blank, blank, blank},
        });
    }

    private final Cannon cannon;

    public CannonDrawer(Cannon cannon) {
        this.cannon = cannon;
    }

    @Override
    public ConsoleString[][] getMatrix() {
        ConsoleString[][] blueprintMatrix = cannonsRep.get(cannon.getName()).get(cannon.getOrientation());
        ConsoleString[][] componentMatrix = new ConsoleString[blueprintMatrix.length][blueprintMatrix[0].length];
        for (int i = 0; i < blueprintMatrix.length; i++) {
            for (int j = 0; j < blueprintMatrix[i].length; j++) {
                ConsoleString consoleString = blueprintMatrix[i][j].copy();
                if (!cannon.isActive() && consoleString.color() == ConsoleColor.GREEN) {
                    consoleString.color(ConsoleColor.GREY);
                }
                componentMatrix[i][j] = consoleString;
            }
        }
        return combineWithConnectors(cannon, componentMatrix);
    }
}
