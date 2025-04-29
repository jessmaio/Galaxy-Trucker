package it.polimi.ingsw.psp52.view.client.drawers.components;

import it.polimi.ingsw.psp52.model.Direction;
import it.polimi.ingsw.psp52.model.components.*;
import it.polimi.ingsw.psp52.util.console.ConsoleColor;
import it.polimi.ingsw.psp52.util.console.ConsoleString;
import it.polimi.ingsw.psp52.util.console.ConsoleUtils;

import java.util.HashMap;
import java.util.Map;

public final class ComponentDrawerFactory {

    private static final Map<String, Map<Direction, ConsoleString[][]>> componentsRep = new HashMap<>();

    private ComponentDrawerFactory() {

    }

    static {
        ConsoleString blank = new ConsoleString(" ", ConsoleColor.WHITE);

        componentsRep.put("Sewer Pipes", new HashMap<>());
        componentsRep.get("Sewer Pipes").put(Direction.UP, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("╫", ConsoleColor.WHITE), new ConsoleString("╬", ConsoleColor.WHITE), new ConsoleString("╫", ConsoleColor.WHITE), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        componentsRep.get("Sewer Pipes").put(Direction.DOWN, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("╫", ConsoleColor.WHITE), new ConsoleString("╬", ConsoleColor.WHITE), new ConsoleString("╫", ConsoleColor.WHITE), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        componentsRep.get("Sewer Pipes").put(Direction.LEFT, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("╫", ConsoleColor.WHITE), new ConsoleString("╬", ConsoleColor.WHITE), new ConsoleString("╫", ConsoleColor.WHITE), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        componentsRep.get("Sewer Pipes").put(Direction.RIGHT, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("╫", ConsoleColor.WHITE), new ConsoleString("╬", ConsoleColor.WHITE), new ConsoleString("╫", ConsoleColor.WHITE), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });

        componentsRep.put("Battery Unit 2", new HashMap<>());
        componentsRep.get("Battery Unit 2").put(Direction.UP, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("⬮", ConsoleColor.WHITE), new ConsoleString(" ", ConsoleColor.WHITE), new ConsoleString("⬮", ConsoleColor.WHITE), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        componentsRep.get("Battery Unit 2").put(Direction.DOWN, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("⬮", ConsoleColor.WHITE), new ConsoleString(" ", ConsoleColor.WHITE), new ConsoleString("⬮", ConsoleColor.WHITE), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        componentsRep.get("Battery Unit 2").put(Direction.LEFT, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("⬮", ConsoleColor.WHITE), new ConsoleString(" ", ConsoleColor.WHITE), new ConsoleString("⬮", ConsoleColor.WHITE), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        componentsRep.get("Battery Unit 2").put(Direction.RIGHT, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("⬮", ConsoleColor.WHITE), new ConsoleString(" ", ConsoleColor.WHITE), new ConsoleString("⬮", ConsoleColor.WHITE), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });

        componentsRep.put("Battery Unit 3", new HashMap<>());
        componentsRep.get("Battery Unit 3").put(Direction.UP, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("⬮", ConsoleColor.WHITE), new ConsoleString("⬮", ConsoleColor.WHITE), new ConsoleString("⬮", ConsoleColor.WHITE), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        componentsRep.get("Battery Unit 3").put(Direction.DOWN, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("⬮", ConsoleColor.WHITE), new ConsoleString("⬮", ConsoleColor.WHITE), new ConsoleString("⬮", ConsoleColor.WHITE), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        componentsRep.get("Battery Unit 3").put(Direction.LEFT, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("⬮", ConsoleColor.WHITE), new ConsoleString("⬮", ConsoleColor.WHITE), new ConsoleString("⬮", ConsoleColor.WHITE), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        componentsRep.get("Battery Unit 3").put(Direction.RIGHT, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("⬮", ConsoleColor.WHITE), new ConsoleString("⬮", ConsoleColor.WHITE), new ConsoleString("⬮", ConsoleColor.WHITE), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });

        componentsRep.put("Standard Cabin", new HashMap<>());
        componentsRep.get("Standard Cabin").put(Direction.UP, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString(" ", ConsoleColor.WHITE), new ConsoleString("◉", ConsoleColor.WHITE), new ConsoleString(" ", ConsoleColor.WHITE), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        componentsRep.get("Standard Cabin").put(Direction.DOWN, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString(" ", ConsoleColor.WHITE), new ConsoleString("◉", ConsoleColor.WHITE), new ConsoleString(" ", ConsoleColor.WHITE), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        componentsRep.get("Standard Cabin").put(Direction.LEFT, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString(" ", ConsoleColor.WHITE), new ConsoleString("◉", ConsoleColor.WHITE), new ConsoleString(" ", ConsoleColor.WHITE), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        componentsRep.get("Standard Cabin").put(Direction.RIGHT, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString(" ", ConsoleColor.WHITE), new ConsoleString("◉", ConsoleColor.WHITE), new ConsoleString(" ", ConsoleColor.WHITE), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });

        componentsRep.put("Central Cabin", new HashMap<>());
        componentsRep.get("Central Cabin").put(Direction.UP, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString(" ", ConsoleColor.WHITE), new ConsoleString("◉", ConsoleColor.WHITE), new ConsoleString(" ", ConsoleColor.WHITE), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        componentsRep.get("Central Cabin").put(Direction.DOWN, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("◖", ConsoleColor.RED), new ConsoleString("◉", ConsoleColor.RED), new ConsoleString("◗", ConsoleColor.RED), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        componentsRep.get("Central Cabin").put(Direction.LEFT, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("◖", ConsoleColor.RED), new ConsoleString("◉", ConsoleColor.RED), new ConsoleString("◗", ConsoleColor.RED), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        componentsRep.get("Central Cabin").put(Direction.RIGHT, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("◖", ConsoleColor.RED), new ConsoleString("◉", ConsoleColor.RED), new ConsoleString("◗", ConsoleColor.RED), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });

        componentsRep.put("Alien Module BROWN", new HashMap<>());
        componentsRep.get("Alien Module BROWN").put(Direction.UP, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("╪", ConsoleColor.SILVER), new ConsoleString("▣", ConsoleColor.OLIVE), new ConsoleString("╪", ConsoleColor.SILVER), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        componentsRep.get("Alien Module BROWN").put(Direction.DOWN, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("╪", ConsoleColor.SILVER), new ConsoleString("▣", ConsoleColor.OLIVE), new ConsoleString("╪", ConsoleColor.SILVER), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        componentsRep.get("Alien Module BROWN").put(Direction.LEFT, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("╪", ConsoleColor.SILVER), new ConsoleString("▣", ConsoleColor.OLIVE), new ConsoleString("╪", ConsoleColor.SILVER), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        componentsRep.get("Alien Module BROWN").put(Direction.RIGHT, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("╪", ConsoleColor.SILVER), new ConsoleString("▣", ConsoleColor.OLIVE), new ConsoleString("╪", ConsoleColor.SILVER), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });

        componentsRep.put("Alien Module PURPLE", new HashMap<>());
        componentsRep.get("Alien Module PURPLE").put(Direction.UP, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("╪", ConsoleColor.SILVER), new ConsoleString("▣", ConsoleColor.PURPLE), new ConsoleString("╪", ConsoleColor.SILVER), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        componentsRep.get("Alien Module PURPLE").put(Direction.DOWN, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("╪", ConsoleColor.SILVER), new ConsoleString("▣", ConsoleColor.PURPLE), new ConsoleString("╪", ConsoleColor.SILVER), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        componentsRep.get("Alien Module PURPLE").put(Direction.LEFT, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("╪", ConsoleColor.SILVER), new ConsoleString("▣", ConsoleColor.PURPLE), new ConsoleString("╪", ConsoleColor.SILVER), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        componentsRep.get("Alien Module PURPLE").put(Direction.RIGHT, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("╪", ConsoleColor.SILVER), new ConsoleString("▣", ConsoleColor.PURPLE), new ConsoleString("╪", ConsoleColor.SILVER), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });

        componentsRep.put("Standard Cargo Hold 2", new HashMap<>());
        componentsRep.get("Standard Cargo Hold 2").put(Direction.UP, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("■", ConsoleColor.YELLOW), new ConsoleString(" ", ConsoleColor.WHITE), new ConsoleString("■", ConsoleColor.BLUE), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        componentsRep.get("Standard Cargo Hold 2").put(Direction.DOWN, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("■", ConsoleColor.YELLOW), new ConsoleString(" ", ConsoleColor.WHITE), new ConsoleString("■", ConsoleColor.BLUE), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        componentsRep.get("Standard Cargo Hold 2").put(Direction.LEFT, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("■", ConsoleColor.YELLOW), new ConsoleString(" ", ConsoleColor.WHITE), new ConsoleString("■", ConsoleColor.BLUE), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        componentsRep.get("Standard Cargo Hold 2").put(Direction.RIGHT, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("■", ConsoleColor.YELLOW), new ConsoleString(" ", ConsoleColor.WHITE), new ConsoleString("■", ConsoleColor.BLUE), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });

        componentsRep.put("Standard Cargo Hold 3", new HashMap<>());
        componentsRep.get("Standard Cargo Hold 3").put(Direction.UP, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("▄", ConsoleColor.YELLOW), new ConsoleString("▀", ConsoleColor.GREEN), new ConsoleString("▄", ConsoleColor.BLUE), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        componentsRep.get("Standard Cargo Hold 3").put(Direction.DOWN, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("▄", ConsoleColor.YELLOW), new ConsoleString("▀", ConsoleColor.GREEN), new ConsoleString("▄", ConsoleColor.BLUE), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        componentsRep.get("Standard Cargo Hold 3").put(Direction.LEFT, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("▄", ConsoleColor.YELLOW), new ConsoleString("▀", ConsoleColor.GREEN), new ConsoleString("▄", ConsoleColor.BLUE), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        componentsRep.get("Standard Cargo Hold 3").put(Direction.RIGHT, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("▄", ConsoleColor.YELLOW), new ConsoleString("▀", ConsoleColor.GREEN), new ConsoleString("▄", ConsoleColor.BLUE), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });

        componentsRep.put("Special Cargo Hold 1", new HashMap<>());
        componentsRep.get("Special Cargo Hold 1").put(Direction.UP, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("╬", ConsoleColor.FUCHSIA), new ConsoleString("■", ConsoleColor.RED), new ConsoleString("╬", ConsoleColor.FUCHSIA), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        componentsRep.get("Special Cargo Hold 1").put(Direction.DOWN, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("╬", ConsoleColor.FUCHSIA), new ConsoleString("■", ConsoleColor.RED), new ConsoleString("╬", ConsoleColor.FUCHSIA), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        componentsRep.get("Special Cargo Hold 1").put(Direction.LEFT, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("╬", ConsoleColor.FUCHSIA), new ConsoleString("■", ConsoleColor.RED), new ConsoleString("╬", ConsoleColor.FUCHSIA), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        componentsRep.get("Special Cargo Hold 1").put(Direction.RIGHT, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("╬", ConsoleColor.FUCHSIA), new ConsoleString("■", ConsoleColor.RED), new ConsoleString("╬", ConsoleColor.FUCHSIA), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });

        componentsRep.put("Special Cargo Hold 2", new HashMap<>());
        componentsRep.get("Special Cargo Hold 2").put(Direction.UP, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("■", ConsoleColor.RED), new ConsoleString("╬", ConsoleColor.FUCHSIA), new ConsoleString("■", ConsoleColor.YELLOW), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        componentsRep.get("Special Cargo Hold 2").put(Direction.DOWN, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("■", ConsoleColor.RED), new ConsoleString("╬", ConsoleColor.FUCHSIA), new ConsoleString("■", ConsoleColor.YELLOW), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        componentsRep.get("Special Cargo Hold 2").put(Direction.LEFT, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("■", ConsoleColor.RED), new ConsoleString("╬", ConsoleColor.FUCHSIA), new ConsoleString("■", ConsoleColor.YELLOW), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        componentsRep.get("Special Cargo Hold 2").put(Direction.RIGHT, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("■", ConsoleColor.RED), new ConsoleString("╬", ConsoleColor.FUCHSIA), new ConsoleString("■", ConsoleColor.YELLOW), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });

        componentsRep.put("Engine", new HashMap<>());
        componentsRep.get("Engine").put(Direction.UP, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("╧", ConsoleColor.OLIVE), new ConsoleString("█", ConsoleColor.GREY), new ConsoleString("╧", ConsoleColor.OLIVE), blank },
                new ConsoleString[]{ blank, new ConsoleString("\u2003", ConsoleColor.WHITE), new ConsoleString("▲", ConsoleColor.OLIVE), new ConsoleString("\u2003", ConsoleColor.WHITE), blank },
        });
        componentsRep.get("Engine").put(Direction.DOWN, new ConsoleString[][]{
                new ConsoleString[]{ blank, new ConsoleString("\u2003", ConsoleColor.WHITE), new ConsoleString("▼", ConsoleColor.OLIVE), new ConsoleString("\u2003", ConsoleColor.WHITE), blank },
                new ConsoleString[]{ blank, new ConsoleString("╤", ConsoleColor.OLIVE), new ConsoleString("█", ConsoleColor.GREY), new ConsoleString("╤", ConsoleColor.OLIVE), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        componentsRep.get("Engine").put(Direction.LEFT, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("█", ConsoleColor.GREY), new ConsoleString("█", ConsoleColor.GREY), new ConsoleString("█", ConsoleColor.GREY), new ConsoleString("◀", ConsoleColor.OLIVE) },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        componentsRep.get("Engine").put(Direction.RIGHT, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ new ConsoleString("▶", ConsoleColor.OLIVE), new ConsoleString("█", ConsoleColor.GREY), new ConsoleString("█", ConsoleColor.GREY), new ConsoleString("█", ConsoleColor.GREY), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });

        componentsRep.put("Double Engine", new HashMap<>());
        componentsRep.get("Double Engine").put(Direction.UP, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("█", ConsoleColor.GREEN), new ConsoleString("╩", ConsoleColor.GREEN), new ConsoleString("█", ConsoleColor.GREEN), blank },
                new ConsoleString[]{ blank, new ConsoleString("▲", ConsoleColor.OLIVE), new ConsoleString("\u2003", ConsoleColor.WHITE), new ConsoleString("▲", ConsoleColor.OLIVE), blank },
        });
        componentsRep.get("Double Engine").put(Direction.DOWN, new ConsoleString[][]{
                new ConsoleString[]{ blank, new ConsoleString("▼", ConsoleColor.OLIVE), new ConsoleString("\u2003", ConsoleColor.WHITE), new ConsoleString("▼", ConsoleColor.OLIVE), blank },
                new ConsoleString[]{ blank, new ConsoleString("█", ConsoleColor.GREEN), new ConsoleString("╦", ConsoleColor.GREEN), new ConsoleString("█", ConsoleColor.GREEN), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        componentsRep.get("Double Engine").put(Direction.LEFT, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("█", ConsoleColor.GREEN), new ConsoleString("█", ConsoleColor.GREEN), new ConsoleString("◀", ConsoleColor.OLIVE), new ConsoleString("◀", ConsoleColor.OLIVE) },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        componentsRep.get("Double Engine").put(Direction.RIGHT, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ new ConsoleString("▶", ConsoleColor.OLIVE), new ConsoleString("▶", ConsoleColor.OLIVE), new ConsoleString("█", ConsoleColor.GREEN), new ConsoleString("█", ConsoleColor.GREEN), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });

        componentsRep.put("Cannon", new HashMap<>());
        componentsRep.get("Cannon").put(Direction.UP, new ConsoleString[][]{
                new ConsoleString[]{ blank, new ConsoleString("┌", ConsoleColor.GREY), new ConsoleString("║", ConsoleColor.FUCHSIA), new ConsoleString("┐", ConsoleColor.GREY), blank },
                new ConsoleString[]{ blank, new ConsoleString("╪", ConsoleColor.FUCHSIA), new ConsoleString("█", ConsoleColor.FUCHSIA), new ConsoleString("╪", ConsoleColor.FUCHSIA), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        componentsRep.get("Cannon").put(Direction.DOWN, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("╪", ConsoleColor.FUCHSIA), new ConsoleString("█", ConsoleColor.FUCHSIA), new ConsoleString("╪", ConsoleColor.FUCHSIA), blank },
                new ConsoleString[]{ blank, new ConsoleString("└", ConsoleColor.GREY), new ConsoleString("║", ConsoleColor.FUCHSIA), new ConsoleString("┘", ConsoleColor.GREY), blank },
        });
        componentsRep.get("Cannon").put(Direction.LEFT, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ new ConsoleString("═", ConsoleColor.FUCHSIA), new ConsoleString("═", ConsoleColor.FUCHSIA), new ConsoleString("█", ConsoleColor.FUCHSIA), new ConsoleString("█", ConsoleColor.FUCHSIA), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        componentsRep.get("Cannon").put(Direction.RIGHT, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("█", ConsoleColor.FUCHSIA), new ConsoleString("█", ConsoleColor.FUCHSIA), new ConsoleString("═", ConsoleColor.FUCHSIA), new ConsoleString("═", ConsoleColor.FUCHSIA) },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });

        componentsRep.put("Double Cannon", new HashMap<>());
        componentsRep.get("Double Cannon").put(Direction.UP, new ConsoleString[][]{
                new ConsoleString[]{ blank, new ConsoleString("║", ConsoleColor.FUCHSIA), new ConsoleString("\u2003", ConsoleColor.WHITE), new ConsoleString("║", ConsoleColor.FUCHSIA), blank },
                new ConsoleString[]{ blank, new ConsoleString("█", ConsoleColor.GREEN), new ConsoleString("╦", ConsoleColor.GREEN), new ConsoleString("█", ConsoleColor.GREEN), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        componentsRep.get("Double Cannon").put(Direction.DOWN, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("█", ConsoleColor.GREEN), new ConsoleString("╩", ConsoleColor.GREEN), new ConsoleString("█", ConsoleColor.GREEN), blank },
                new ConsoleString[]{ blank, new ConsoleString("║", ConsoleColor.FUCHSIA), new ConsoleString("\u2003", ConsoleColor.WHITE), new ConsoleString("║", ConsoleColor.FUCHSIA), blank },
        });
        componentsRep.get("Double Cannon").put(Direction.LEFT, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ new ConsoleString("\uD834\uDF06", ConsoleColor.FUCHSIA), new ConsoleString("\uD834\uDF06", ConsoleColor.FUCHSIA), new ConsoleString("█", ConsoleColor.GREEN), new ConsoleString("█", ConsoleColor.GREEN), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        componentsRep.get("Double Cannon").put(Direction.RIGHT, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("█", ConsoleColor.GREEN), new ConsoleString("█", ConsoleColor.GREEN), new ConsoleString("\uD834\uDF06", ConsoleColor.FUCHSIA), new ConsoleString("\uD834\uDF06", ConsoleColor.FUCHSIA) },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });

        componentsRep.put("Shield", new HashMap<>());
        componentsRep.get("Shield").put(Direction.UP, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("╪", ConsoleColor.SILVER), new ConsoleString("◥", ConsoleColor.GREEN), new ConsoleString("╪", ConsoleColor.SILVER), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        componentsRep.get("Shield").put(Direction.DOWN, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("╪", ConsoleColor.SILVER), new ConsoleString("◣", ConsoleColor.GREEN), new ConsoleString("╪", ConsoleColor.SILVER), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        componentsRep.get("Shield").put(Direction.LEFT, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("╪", ConsoleColor.SILVER), new ConsoleString("◤", ConsoleColor.GREEN), new ConsoleString("╪", ConsoleColor.SILVER), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
        componentsRep.get("Shield").put(Direction.RIGHT, new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, new ConsoleString("╪", ConsoleColor.SILVER), new ConsoleString("◢", ConsoleColor.GREEN), new ConsoleString("╪", ConsoleColor.SILVER), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        });
    }

    public static ComponentDrawer factory(Component component) {
        if (component == null) {
            return new EmptyDrawer();
        }
        if (!component.isDiscovered()) {
            return new CoveredComponentDrawer();
        }
        return switch (component) {
            case BatteryUnit bu -> new BatteryUnitDrawer(bu);
            case Cabin c -> new CabinDrawer(c);
            case Cannon c -> new CannonDrawer(c);
            case CargoHold ch -> new CargoHoldDrawer(ch);
            case Engine e -> new EngineDrawer(e);
            case LifeSupportSystem lss -> new LifeSupportSystemDrawer(lss);
            case SewerPipes sp -> new SewerPipesDrawer(sp);
            case Shield s -> new ShieldDrawer(s);
            default -> new ComponentDrawer() {
                @Override
                public void draw(int baseRow, int baseCol) {

                }
            };
        };
    }

    public void draw(Component component, int baseRow, int baseCol, ConsoleColor color) {
        ConsoleString[][] connectorsMatrix = ConnectorDrawer.drawConnectors(component.getConnectors());
        ConsoleString[][] componentMatrix = componentsRep.get(component.getName()).get(component.getOrientation());
        ConsoleString[][] combinedMatrix = new ConsoleString[componentMatrix.length][componentMatrix[0].length];
        for (int i = 0; i < combinedMatrix.length; i++) {
            for (int j = 0; j < combinedMatrix[i].length; j++) {
                if (componentMatrix[i][j].str().equals(" ")) {
                    combinedMatrix[i][j] = connectorsMatrix[i][j];
                }
                else {
                    combinedMatrix[i][j] = componentMatrix[i][j];
                }
                ConsoleUtils.printTo(new ConsoleString(combinedMatrix[i][j].str(), color), baseRow + i, baseCol + j);
            }
        }
        ConsoleUtils.flush();
    }
}
