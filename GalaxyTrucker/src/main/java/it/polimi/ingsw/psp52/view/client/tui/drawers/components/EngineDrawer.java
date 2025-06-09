package it.polimi.ingsw.psp52.view.client.tui.drawers.components;

import it.polimi.ingsw.psp52.model.Direction;
import it.polimi.ingsw.psp52.model.components.Engine;
import it.polimi.ingsw.psp52.util.console.ConsoleColor;
import it.polimi.ingsw.psp52.util.console.ConsoleString;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

public class EngineDrawer extends ComponentDrawer {
    private static final Map<String, Map<Direction, ConsoleString[][]>> enginesRep = new HashMap<>();

    static {
        enginesRep.put("Engine", new EnumMap<>(Direction.class));
        enginesRep.get("Engine").put(Direction.UP, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("╧", ConsoleColor.OLIVE), new ConsoleString("█", ConsoleColor.GREY), new ConsoleString("╧", ConsoleColor.OLIVE), blank },
                new ConsoleString[]{ blank, new ConsoleString("\u2003", ConsoleColor.WHITE), new ConsoleString("▲", ConsoleColor.OLIVE), new ConsoleString("\u2003", ConsoleColor.WHITE), blank },
        });
        enginesRep.get("Engine").put(Direction.DOWN, new ConsoleString[][]{
                new ConsoleString[]{ blank, new ConsoleString("\u2003", ConsoleColor.WHITE), new ConsoleString("▼", ConsoleColor.OLIVE), new ConsoleString("\u2003", ConsoleColor.WHITE), blank },
                new ConsoleString[]{ blank, new ConsoleString("╤", ConsoleColor.OLIVE), new ConsoleString("█", ConsoleColor.GREY), new ConsoleString("╤", ConsoleColor.OLIVE), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        enginesRep.get("Engine").put(Direction.LEFT, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("█", ConsoleColor.GREY), new ConsoleString("█", ConsoleColor.GREY), new ConsoleString("█", ConsoleColor.GREY), new ConsoleString("◀", ConsoleColor.OLIVE) },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        enginesRep.get("Engine").put(Direction.RIGHT, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ new ConsoleString("▶", ConsoleColor.OLIVE), new ConsoleString("█", ConsoleColor.GREY), new ConsoleString("█", ConsoleColor.GREY), new ConsoleString("█", ConsoleColor.GREY), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });

        enginesRep.put("Double Engine", new EnumMap<>(Direction.class));
        enginesRep.get("Double Engine").put(Direction.UP, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("█", ConsoleColor.GREEN), new ConsoleString("╩", ConsoleColor.GREEN), new ConsoleString("█", ConsoleColor.GREEN), blank },
                new ConsoleString[]{ blank, new ConsoleString("▲", ConsoleColor.OLIVE), new ConsoleString("\u2003", ConsoleColor.WHITE), new ConsoleString("▲", ConsoleColor.OLIVE), blank },
        });
        enginesRep.get("Double Engine").put(Direction.DOWN, new ConsoleString[][]{
                new ConsoleString[]{ blank, new ConsoleString("▼", ConsoleColor.OLIVE), new ConsoleString("\u2003", ConsoleColor.WHITE), new ConsoleString("▼", ConsoleColor.OLIVE), blank },
                new ConsoleString[]{ blank, new ConsoleString("█", ConsoleColor.GREEN), new ConsoleString("╦", ConsoleColor.GREEN), new ConsoleString("█", ConsoleColor.GREEN), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        enginesRep.get("Double Engine").put(Direction.LEFT, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("█", ConsoleColor.GREEN), new ConsoleString("█", ConsoleColor.GREEN), new ConsoleString("◀", ConsoleColor.OLIVE), new ConsoleString("◀", ConsoleColor.OLIVE) },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        enginesRep.get("Double Engine").put(Direction.RIGHT, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ new ConsoleString("▶", ConsoleColor.OLIVE), new ConsoleString("▶", ConsoleColor.OLIVE), new ConsoleString("█", ConsoleColor.GREEN), new ConsoleString("█", ConsoleColor.GREEN), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
    }
    private final Engine engine;

    public EngineDrawer(Engine engine) {
        this.engine = engine;
    }


    @Override
    public ConsoleString[][] getMatrix() {
        ConsoleString[][] blueprintMatrix = enginesRep.get(engine.getName()).get(engine.getOrientation()).clone();
        ConsoleString[][] componentMatrix = new ConsoleString[blueprintMatrix.length][blueprintMatrix[0].length];
        for (int i = 0; i < blueprintMatrix.length; i++) {
            for (int j = 0; j < blueprintMatrix[i].length; j++) {
                ConsoleString consoleString = blueprintMatrix[i][j].copy();
                if (!engine.isActive() && consoleString.color() == ConsoleColor.GREEN) {
                    consoleString.color(ConsoleColor.GREY);
                }
                componentMatrix[i][j] = consoleString;
            }
        }
        return combineWithConnectors(engine, componentMatrix);
    }
}
