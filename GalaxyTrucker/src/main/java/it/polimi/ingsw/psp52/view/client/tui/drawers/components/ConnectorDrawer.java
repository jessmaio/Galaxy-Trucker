package it.polimi.ingsw.psp52.view.client.tui.drawers.components;

import it.polimi.ingsw.psp52.model.Direction;
import it.polimi.ingsw.psp52.model.components.Connector;
import it.polimi.ingsw.psp52.model.components.ConnectorType;
import it.polimi.ingsw.psp52.util.console.ConsoleColor;
import it.polimi.ingsw.psp52.util.console.ConsoleString;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

public final class ConnectorDrawer {
    private static final Map<ConnectorType, Map<Direction, ConsoleString[][]>> connectorsRep = new HashMap<>();

    private static final Map<Character, Integer> charToMask = new HashMap<>();
    private static final Map<Integer, Character> maskToChar = new HashMap<>();

    static {
        // Mapping of characters to connection bitmasks
        charToMask.put(' ',  0b0000); // No connections
        charToMask.put('│',  0b0011); // Up-Down
        charToMask.put('─',  0b1100); // Left-Right
        charToMask.put('┌',  0b1010); // Right-Down
        charToMask.put('┐',  0b0110); // Left-Down
        charToMask.put('└',  0b1001); // Right-Up
        charToMask.put('┘',  0b0101); // Left-Up
        charToMask.put('├',  0b1011); // Right-Up-Down
        charToMask.put('┤',  0b0111); // Left-Up-Down
        charToMask.put('┬',  0b1110); // Left-Right-Down
        charToMask.put('┴',  0b1101); // Left-Right-Up
        charToMask.put('┼',  0b1111); // Left-Right-Up-Down

        // Inverse mapping
        for (Map.Entry<Character, Integer> entry : charToMask.entrySet()) {
            maskToChar.put(entry.getValue(), entry.getKey());
        }

        ConsoleString blank = new ConsoleString(" ", ConsoleColor.WHITE);

        connectorsRep.put(ConnectorType.NONE, new HashMap<>());

        connectorsRep.get(ConnectorType.NONE).put(Direction.UP, new ConsoleString[][]{
                new ConsoleString[]{ new ConsoleString("┌", ConsoleColor.SILVER), new ConsoleString("┬", ConsoleColor.SILVER), new ConsoleString("╥", ConsoleColor.SILVER), new ConsoleString("┬", ConsoleColor.SILVER), new ConsoleString("┐", ConsoleColor.SILVER) },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        connectorsRep.get(ConnectorType.NONE).put(Direction.DOWN, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ new ConsoleString("└", ConsoleColor.SILVER), new ConsoleString("┴", ConsoleColor.SILVER), new ConsoleString("╨", ConsoleColor.SILVER), new ConsoleString("┴", ConsoleColor.SILVER), new ConsoleString("┘", ConsoleColor.SILVER) },
        });
        connectorsRep.get(ConnectorType.NONE).put(Direction.LEFT, new ConsoleString[][]{
                new ConsoleString[]{ new ConsoleString("┌", ConsoleColor.SILVER), blank, blank, blank, blank },
                new ConsoleString[]{ new ConsoleString("╞", ConsoleColor.SILVER), blank, blank, blank, blank },
                new ConsoleString[]{ new ConsoleString("└", ConsoleColor.SILVER), blank, blank, blank, blank },
        });
        connectorsRep.get(ConnectorType.NONE).put(Direction.RIGHT, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, new ConsoleString("┐", ConsoleColor.SILVER) },
                new ConsoleString[]{ blank, blank, blank, blank, new ConsoleString("╡", ConsoleColor.SILVER) },
                new ConsoleString[]{ blank, blank, blank, blank, new ConsoleString("┘", ConsoleColor.SILVER) },
        });

        connectorsRep.put(ConnectorType.SINGLE, new HashMap<>());
        connectorsRep.get(ConnectorType.SINGLE).put(Direction.UP, new ConsoleString[][]{
                new ConsoleString[]{ new ConsoleString("┌", ConsoleColor.SILVER), new ConsoleString("┬", ConsoleColor.SILVER), new ConsoleString("╫", ConsoleColor.SILVER), new ConsoleString("┬", ConsoleColor.SILVER), new ConsoleString("┐", ConsoleColor.SILVER) },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        connectorsRep.get(ConnectorType.SINGLE).put(Direction.DOWN, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ new ConsoleString("└", ConsoleColor.SILVER), new ConsoleString("┴", ConsoleColor.SILVER), new ConsoleString("╫", ConsoleColor.SILVER), new ConsoleString("┴", ConsoleColor.SILVER), new ConsoleString("┘", ConsoleColor.SILVER) },
        });
        connectorsRep.get(ConnectorType.SINGLE).put(Direction.LEFT, new ConsoleString[][]{
                new ConsoleString[]{ new ConsoleString("┌", ConsoleColor.SILVER), blank, blank, blank, blank },
                new ConsoleString[]{ new ConsoleString("╪", ConsoleColor.SILVER), blank, blank, blank, blank },
                new ConsoleString[]{ new ConsoleString("└", ConsoleColor.SILVER), blank, blank, blank, blank },
        });
        connectorsRep.get(ConnectorType.SINGLE).put(Direction.RIGHT, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, new ConsoleString("┐", ConsoleColor.SILVER) },
                new ConsoleString[]{ blank, blank, blank, blank, new ConsoleString("╪", ConsoleColor.SILVER) },
                new ConsoleString[]{ blank, blank, blank, blank, new ConsoleString("┘", ConsoleColor.SILVER) },
        });

        connectorsRep.put(ConnectorType.DOUBLE, new HashMap<>());
        connectorsRep.get(ConnectorType.DOUBLE).put(Direction.UP, new ConsoleString[][]{
                new ConsoleString[]{ new ConsoleString("├", ConsoleColor.SILVER), new ConsoleString("┬", ConsoleColor.SILVER), new ConsoleString("╥", ConsoleColor.SILVER), new ConsoleString("┬", ConsoleColor.SILVER), new ConsoleString("┤", ConsoleColor.SILVER) },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        connectorsRep.get(ConnectorType.DOUBLE).put(Direction.DOWN, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ new ConsoleString("├", ConsoleColor.SILVER), new ConsoleString("┴", ConsoleColor.SILVER), new ConsoleString("╨", ConsoleColor.SILVER), new ConsoleString("┴", ConsoleColor.SILVER), new ConsoleString("┤", ConsoleColor.SILVER) },
        });
        connectorsRep.get(ConnectorType.DOUBLE).put(Direction.LEFT, new ConsoleString[][]{
                new ConsoleString[]{ new ConsoleString("┬", ConsoleColor.SILVER), blank, blank, blank, blank },
                new ConsoleString[]{ new ConsoleString("╞", ConsoleColor.SILVER), blank, blank, blank, blank },
                new ConsoleString[]{ new ConsoleString("┴", ConsoleColor.SILVER), blank, blank, blank, blank },
        });
        connectorsRep.get(ConnectorType.DOUBLE).put(Direction.RIGHT, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, new ConsoleString("┬", ConsoleColor.SILVER) },
                new ConsoleString[]{ blank, blank, blank, blank, new ConsoleString("╡", ConsoleColor.SILVER) },
                new ConsoleString[]{ blank, blank, blank, blank, new ConsoleString("┴", ConsoleColor.SILVER) },
        });

        connectorsRep.put(ConnectorType.UNIVERSAL, new HashMap<>());
        connectorsRep.get(ConnectorType.UNIVERSAL).put(Direction.UP, new ConsoleString[][]{
                new ConsoleString[]{ new ConsoleString("├", ConsoleColor.SILVER), new ConsoleString("┬", ConsoleColor.SILVER), new ConsoleString("╫", ConsoleColor.SILVER), new ConsoleString("┬", ConsoleColor.SILVER), new ConsoleString("┤", ConsoleColor.SILVER) },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        connectorsRep.get(ConnectorType.UNIVERSAL).put(Direction.DOWN, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ new ConsoleString("├", ConsoleColor.SILVER), new ConsoleString("┴", ConsoleColor.SILVER), new ConsoleString("╫", ConsoleColor.SILVER), new ConsoleString("┴", ConsoleColor.SILVER), new ConsoleString("┤", ConsoleColor.SILVER) },
        });
        connectorsRep.get(ConnectorType.UNIVERSAL).put(Direction.LEFT, new ConsoleString[][]{
                new ConsoleString[]{ new ConsoleString("┬", ConsoleColor.SILVER), blank, blank, blank, blank },
                new ConsoleString[]{ new ConsoleString("╪", ConsoleColor.SILVER), blank, blank, blank, blank },
                new ConsoleString[]{ new ConsoleString("┴", ConsoleColor.SILVER), blank, blank, blank, blank },
        });
        connectorsRep.get(ConnectorType.UNIVERSAL).put(Direction.RIGHT, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, new ConsoleString("┬", ConsoleColor.SILVER) },
                new ConsoleString[]{ blank, blank, blank, blank, new ConsoleString("╪", ConsoleColor.SILVER) },
                new ConsoleString[]{ blank, blank, blank, blank, new ConsoleString("┴", ConsoleColor.SILVER) },
        });
    }

    private ConnectorDrawer() {

    }

    public static ConsoleString[][] draw(EnumMap<Direction, Connector> connectors) {
        ConsoleString[][] rep = new ConsoleString[3][5];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 5; j++) {
                rep[i][j] = new ConsoleString(" ", ConsoleColor.WHITE);
            }
        }
        for (Direction direction : connectors.keySet()) {
            ConsoleString[][] connectorRep = connectorsRep.get(connectors.get(direction).getType()).get(direction);
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 5; j++) {
                    String str = mergeBoxDrawingChars(rep[i][j].str().charAt(0), connectorRep[i][j].str().charAt(0));
                    rep[i][j].str(str);
                    if (str.equals(connectorRep[i][j].str())) {
                        rep[i][j].color(connectorRep[i][j].color());
                    }
                }
            }
        }
        return rep;
    }

    private static String mergeBoxDrawingChars(char c1, char c2) {
        if (c1 == ' ') {
            return String.format("%c", c2);
        }
        if (c2 == ' ') {
            return String.format("%c", c1);
        }

        int mask1 = charToMask.getOrDefault(c1, 0);
        int mask2 = charToMask.getOrDefault(c2, 0);
        int mergedMask = mask1 | mask2; // Merge connections

        return String.format("%c", maskToChar.getOrDefault(mergedMask, c2));
    }
}
