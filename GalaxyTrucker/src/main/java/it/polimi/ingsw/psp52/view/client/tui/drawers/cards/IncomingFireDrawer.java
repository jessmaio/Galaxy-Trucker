package it.polimi.ingsw.psp52.view.client.tui.drawers.cards;

import it.polimi.ingsw.psp52.model.Direction;
import it.polimi.ingsw.psp52.model.cards.IncomingFire;
import it.polimi.ingsw.psp52.model.cards.IncomingFireType;
import it.polimi.ingsw.psp52.util.console.ConsoleColor;
import it.polimi.ingsw.psp52.util.console.ConsoleString;

import java.util.HashMap;
import java.util.Map;

public final class IncomingFireDrawer {
    private static final Map<IncomingFireType, Map<Direction, ConsoleString[][]>> incomingFireRep = new HashMap<>();

    static {
        ConsoleString blank = new ConsoleString(" ", ConsoleColor.WHITE);

        incomingFireRep.put(IncomingFireType.METEOR_SMALL, new HashMap<>());
        incomingFireRep.get(IncomingFireType.METEOR_SMALL).put(Direction.UP, new ConsoleString[][]{
                new ConsoleString[] { blank, new ConsoleString("▴", ConsoleColor.RED), blank },
                new ConsoleString[] { blank, new ConsoleString("⬮", ConsoleColor.OLIVE), blank },
        });incomingFireRep.get(IncomingFireType.METEOR_SMALL).put(Direction.DOWN, new ConsoleString[][]{
                new ConsoleString[] { blank, new ConsoleString("⬮", ConsoleColor.OLIVE), blank },
                new ConsoleString[] { blank, new ConsoleString("▾", ConsoleColor.RED), blank },
        });
        incomingFireRep.get(IncomingFireType.METEOR_SMALL).put(Direction.LEFT, new ConsoleString[][]{
                new ConsoleString[] { new ConsoleString("◂", ConsoleColor.RED), blank, new ConsoleString("⬬", ConsoleColor.OLIVE) },
        });
        incomingFireRep.get(IncomingFireType.METEOR_SMALL).put(Direction.RIGHT, new ConsoleString[][]{
                new ConsoleString[] { new ConsoleString("⬬", ConsoleColor.OLIVE), blank, new ConsoleString("▸", ConsoleColor.RED) },
        });

        incomingFireRep.put(IncomingFireType.METEOR_BIG, new HashMap<>());
        incomingFireRep.get(IncomingFireType.METEOR_BIG).put(Direction.UP, new ConsoleString[][]{
                new ConsoleString[] { blank, new ConsoleString("▴", ConsoleColor.RED), blank },
                new ConsoleString[] { blank, new ConsoleString("⬤", ConsoleColor.OLIVE), blank },
        });incomingFireRep.get(IncomingFireType.METEOR_BIG).put(Direction.DOWN, new ConsoleString[][]{
                new ConsoleString[] { blank, new ConsoleString("⬤", ConsoleColor.OLIVE), blank },
                new ConsoleString[] { blank, new ConsoleString("▾", ConsoleColor.RED), blank },
        });
        incomingFireRep.get(IncomingFireType.METEOR_BIG).put(Direction.LEFT, new ConsoleString[][]{
                new ConsoleString[] { new ConsoleString("◂", ConsoleColor.RED), blank, new ConsoleString("⬤", ConsoleColor.OLIVE) },
        });
        incomingFireRep.get(IncomingFireType.METEOR_BIG).put(Direction.RIGHT, new ConsoleString[][]{
                new ConsoleString[] { new ConsoleString("⬤", ConsoleColor.OLIVE), blank, new ConsoleString("▸", ConsoleColor.RED) },
        });

        incomingFireRep.put(IncomingFireType.CANNON_LIGHT, new HashMap<>());
        incomingFireRep.get(IncomingFireType.CANNON_LIGHT).put(Direction.UP, new ConsoleString[][]{
                new ConsoleString[] { blank, new ConsoleString("▲", ConsoleColor.PURPLE), blank },
                new ConsoleString[] { blank, new ConsoleString("█", ConsoleColor.RED), blank },
        });incomingFireRep.get(IncomingFireType.CANNON_LIGHT).put(Direction.DOWN, new ConsoleString[][]{
                new ConsoleString[] { blank, new ConsoleString("█", ConsoleColor.RED), blank },
                new ConsoleString[] { blank, new ConsoleString("▼", ConsoleColor.PURPLE), blank },
        });
        incomingFireRep.get(IncomingFireType.CANNON_LIGHT).put(Direction.LEFT, new ConsoleString[][]{
                new ConsoleString[] { new ConsoleString("◀", ConsoleColor.PURPLE), new ConsoleString("■", ConsoleColor.RED), new ConsoleString("■", ConsoleColor.RED) },
        });
        incomingFireRep.get(IncomingFireType.CANNON_LIGHT).put(Direction.RIGHT, new ConsoleString[][]{
                new ConsoleString[] { new ConsoleString("■", ConsoleColor.RED), new ConsoleString("■", ConsoleColor.RED), new ConsoleString("▶", ConsoleColor.PURPLE) },
        });

        incomingFireRep.put(IncomingFireType.CANNON_HEAVY, new HashMap<>());
        incomingFireRep.get(IncomingFireType.CANNON_HEAVY).put(Direction.UP, new ConsoleString[][]{
                new ConsoleString[] { blank, new ConsoleString("▲", ConsoleColor.PURPLE), blank },
                new ConsoleString[] { new ConsoleString("▐", ConsoleColor.RED), new ConsoleString("█", ConsoleColor.RED), new ConsoleString("▌", ConsoleColor.RED) },
        });incomingFireRep.get(IncomingFireType.CANNON_HEAVY).put(Direction.DOWN, new ConsoleString[][]{
                new ConsoleString[] { new ConsoleString("▐", ConsoleColor.RED), new ConsoleString("█", ConsoleColor.RED), new ConsoleString("▌", ConsoleColor.RED) },
                new ConsoleString[] { blank, new ConsoleString("▼", ConsoleColor.PURPLE), blank },
        });
        incomingFireRep.get(IncomingFireType.CANNON_HEAVY).put(Direction.LEFT, new ConsoleString[][]{
                new ConsoleString[] { new ConsoleString("◀", ConsoleColor.PURPLE), new ConsoleString("█", ConsoleColor.RED), new ConsoleString("█", ConsoleColor.RED) },
        });
        incomingFireRep.get(IncomingFireType.CANNON_HEAVY).put(Direction.RIGHT, new ConsoleString[][]{
                new ConsoleString[] { new ConsoleString("█", ConsoleColor.RED), new ConsoleString("█", ConsoleColor.RED), new ConsoleString("▶", ConsoleColor.PURPLE) },
        });
    }

    private IncomingFireDrawer() {

    }

    public static ConsoleString[][] draw(IncomingFire incomingFire) {
        return incomingFireRep.get(incomingFire.getIncomingFireType()).get(incomingFire.getDirection());
    }
}
