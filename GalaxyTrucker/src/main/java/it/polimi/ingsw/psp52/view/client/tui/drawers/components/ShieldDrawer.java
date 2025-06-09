package it.polimi.ingsw.psp52.view.client.tui.drawers.components;

import it.polimi.ingsw.psp52.model.Direction;
import it.polimi.ingsw.psp52.model.components.Shield;
import it.polimi.ingsw.psp52.util.console.ConsoleColor;
import it.polimi.ingsw.psp52.util.console.ConsoleString;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

public class ShieldDrawer extends ComponentDrawer {
    private static final Map<String, Map<Direction, ConsoleString[][]>> shieldsRep = new HashMap<>();
    static {
        shieldsRep.put("Shield", new EnumMap<>(Direction.class));
        shieldsRep.get("Shield").put(Direction.UP, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("╪", ConsoleColor.SILVER), new ConsoleString("◥", ConsoleColor.GREEN), new ConsoleString("╪", ConsoleColor.SILVER), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        shieldsRep.get("Shield").put(Direction.DOWN, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("╪", ConsoleColor.SILVER), new ConsoleString("◣", ConsoleColor.GREEN), new ConsoleString("╪", ConsoleColor.SILVER), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        shieldsRep.get("Shield").put(Direction.LEFT, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("╪", ConsoleColor.SILVER), new ConsoleString("◤", ConsoleColor.GREEN), new ConsoleString("╪", ConsoleColor.SILVER), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        shieldsRep.get("Shield").put(Direction.RIGHT, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("╪", ConsoleColor.SILVER), new ConsoleString("◢", ConsoleColor.GREEN), new ConsoleString("╪", ConsoleColor.SILVER), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
    }

    private final Shield shield;

    public ShieldDrawer(Shield shield) {
        this.shield = shield;
    }

    @Override
    public ConsoleString[][] getMatrix() {
        ConsoleString[][] blueprintMatrix = shieldsRep.get(shield.getName()).get(shield.getOrientation()).clone();
        ConsoleString[][] componentMatrix = new ConsoleString[blueprintMatrix.length][blueprintMatrix[0].length];
        for (int i = 0; i < blueprintMatrix.length; i++) {
            for (int j = 0; j < blueprintMatrix[i].length; j++) {
                ConsoleString consoleString = blueprintMatrix[i][j].copy();
                if (!shield.isActive() && consoleString.color() == ConsoleColor.GREEN) {
                    consoleString.color(ConsoleColor.GREY);
                }
                componentMatrix[i][j] = consoleString;
            }
        }
        return combineWithConnectors(shield, componentMatrix);
    }
}
