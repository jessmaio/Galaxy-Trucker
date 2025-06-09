package it.polimi.ingsw.psp52.view.client.tui.drawers;

import it.polimi.ingsw.psp52.model.Deck;
import it.polimi.ingsw.psp52.model.GameLevel;
import it.polimi.ingsw.psp52.util.console.ConsoleColor;
import it.polimi.ingsw.psp52.util.console.ConsoleString;
import it.polimi.ingsw.psp52.util.console.ConsoleUtils;

import java.util.EnumMap;

public class DeckDrawer implements Drawer {
    protected static final ConsoleString blank = new ConsoleString(" ", ConsoleColor.WHITE);

    protected static final ConsoleString[][] baseTemplate;

    protected static final EnumMap<GameLevel, ConsoleString[][]> levelsRep = new EnumMap<>(GameLevel.class);

    static {
        int cardRows = 16;
        int cardCols = 21;
        baseTemplate = new ConsoleString[cardRows][cardCols];
        for (int i = 0; i < cardRows; i++) {
            for (int j = 0; j < cardCols; j++) {
                ConsoleString print;
                if (i == 0 && j == 0) {
                    print = new ConsoleString("╔", ConsoleColor.WHITE);
                }
                else if (i == 0 && j == cardCols - 1) {
                    print = new ConsoleString("╗", ConsoleColor.WHITE);
                }
                else if (i == cardRows - 1 && j == 0) {
                    print = new ConsoleString("╚", ConsoleColor.WHITE);
                }
                else if (i == cardRows - 1 && j == cardCols - 1) {
                    print = new ConsoleString("╝", ConsoleColor.WHITE);
                }
                else if (i == 0 || i == cardRows - 1) {
                    print = new ConsoleString("═", ConsoleColor.WHITE);
                }
                else if (j == 0 || j == cardCols - 1) {
                    print = new ConsoleString("║", ConsoleColor.WHITE);
                }
                else {
                    print = blank;
                }
                baseTemplate[i][j] = print;
            }
        }
        levelsRep.put(GameLevel.FIRST_FLIGHT, new ConsoleString[][]{
                { blank, new ConsoleString("▄", ConsoleColor.BLUE), new ConsoleString("▄", ConsoleColor.BLUE), new ConsoleString("▄", ConsoleColor.BLUE), blank },
                { blank, blank, new ConsoleString("█", ConsoleColor.BLUE), blank, blank },
                { blank, blank, new ConsoleString("█", ConsoleColor.BLUE), blank, blank },
                { blank, blank, new ConsoleString("█", ConsoleColor.BLUE), blank, blank },
                { blank, blank, new ConsoleString("█", ConsoleColor.BLUE), blank, blank },
                { blank, new ConsoleString("▀", ConsoleColor.BLUE), new ConsoleString("▀", ConsoleColor.BLUE), new ConsoleString("▀", ConsoleColor.BLUE), blank }
        });
        levelsRep.put(GameLevel.ONE, new ConsoleString[][]{
                { blank, new ConsoleString("▄", ConsoleColor.BLUE), new ConsoleString("▄", ConsoleColor.BLUE), new ConsoleString("▄", ConsoleColor.BLUE), blank },
                { blank, blank, new ConsoleString("█", ConsoleColor.BLUE), blank, blank },
                { blank, blank, new ConsoleString("█", ConsoleColor.BLUE), blank, blank },
                { blank, blank, new ConsoleString("█", ConsoleColor.BLUE), blank, blank },
                { blank, blank, new ConsoleString("█", ConsoleColor.BLUE), blank, blank },
                { blank, new ConsoleString("▀", ConsoleColor.BLUE), new ConsoleString("▀", ConsoleColor.BLUE), new ConsoleString("▀", ConsoleColor.BLUE), blank }
        });
        levelsRep.put(GameLevel.TWO, new ConsoleString[][]{
                { new ConsoleString("▄", ConsoleColor.PURPLE), new ConsoleString("▄", ConsoleColor.PURPLE), new ConsoleString("▄", ConsoleColor.PURPLE), new ConsoleString("▄", ConsoleColor.PURPLE), new ConsoleString("▄", ConsoleColor.PURPLE) },
                { blank, new ConsoleString("█", ConsoleColor.PURPLE), blank, new ConsoleString("█", ConsoleColor.PURPLE), blank },
                { blank, new ConsoleString("█", ConsoleColor.PURPLE), blank, new ConsoleString("█", ConsoleColor.PURPLE), blank },
                { blank, new ConsoleString("█", ConsoleColor.PURPLE), blank, new ConsoleString("█", ConsoleColor.PURPLE), blank },
                { blank, new ConsoleString("█", ConsoleColor.PURPLE), blank, new ConsoleString("█", ConsoleColor.PURPLE), blank },
                { new ConsoleString("▀", ConsoleColor.PURPLE), new ConsoleString("▀", ConsoleColor.PURPLE), new ConsoleString("▀", ConsoleColor.PURPLE), new ConsoleString("▀", ConsoleColor.PURPLE), new ConsoleString("▀", ConsoleColor.PURPLE) }
        });
    }

    private final Deck deck;

    public DeckDrawer(Deck deck) {
        this.deck = deck;
    }

    @Override
    public void draw(int baseRow, int baseCol) {
        ConsoleString[][] matrix = new ConsoleString[baseTemplate.length][baseTemplate[0].length];
        for (int i = 0; i < matrix.length; i++) {
            for (int j = 0; j < matrix[0].length; j++) {
                matrix[i][j] = new ConsoleString(baseTemplate[i][j].str(), baseTemplate[i][j].color());
            }
        }
        ConsoleString[][] levelRep = levelsRep.get(deck.getTopLevel());
        int baseLevelRow = 5;
        int baseLevelCol = 8;
        for (int i = 0; i < levelRep.length; i++) {
            for (int j = 0; j < levelRep[i].length; j++) {
                matrix[baseLevelRow + i][baseLevelCol + j] = levelRep[i][j];
            }
        }
        ConsoleUtils.saveCursorPosition();
        ConsoleUtils.saveColor();
        for (int i = 0; i < matrix.length; i++) {
            for (int j = 0; j < matrix[i].length; j++) {
                ConsoleUtils.printTo(matrix[i][j], baseRow + i, baseCol + j);
            }
        }
        ConsoleUtils.restoreCursorPosition();
        ConsoleUtils.restoreColor();
        ConsoleUtils.flush();
    }
}
