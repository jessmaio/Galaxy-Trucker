package it.polimi.ingsw.psp52.view.client.tui.drawers.cards;

import it.polimi.ingsw.psp52.model.GameLevel;
import it.polimi.ingsw.psp52.model.cards.Card;
import it.polimi.ingsw.psp52.util.console.ConsoleColor;
import it.polimi.ingsw.psp52.util.console.ConsoleString;
import it.polimi.ingsw.psp52.util.console.ConsoleUtils;
import it.polimi.ingsw.psp52.view.client.tui.drawers.Drawer;

public abstract class CardDrawer implements Drawer {
    protected static final ConsoleString blank = new ConsoleString(" ", ConsoleColor.WHITE);

    protected static final ConsoleString[][] baseTemplate;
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
                else if (i == 2 && j == 0) {
                    print = new ConsoleString("╠", ConsoleColor.WHITE);
                }
                else if (i == 2 && j == cardCols - 1) {
                    print = new ConsoleString("╣", ConsoleColor.WHITE);
                }
                else if (i == 0 || i == 2 || i == cardRows - 1) {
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
    }

    public ConsoleString[][] getMatrix() {
        ConsoleString[][] matrix = new ConsoleString[baseTemplate.length][baseTemplate[0].length];
        for (int i = 0; i < matrix.length; i++) {
            for (int j = 0; j < matrix[0].length; j++) {
                matrix[i][j] = new ConsoleString(baseTemplate[i][j].str(), baseTemplate[i][j].color());
            }
        }

        return matrix;
    }

    protected void addNameAndLevel(Card card, ConsoleString[][] cardMatrix) {
        int nameRow = 1;
        String cardName = card.getName().toUpperCase();
        int nameStartPosition = (cardMatrix[nameRow].length - 2 - cardName.length()) / 2 + 1;
        for (int i = 0; i < cardName.length() && i < cardMatrix[nameRow].length - nameStartPosition; i++) {
            cardMatrix[nameRow][nameStartPosition + i] = new ConsoleString(String.valueOf(cardName.charAt(i)), ConsoleColor.WHITE);
        }
        // First flight
        if (card.getLevel() == GameLevel.FIRST_FLIGHT) {
            cardMatrix[14][2] = new ConsoleString("L", ConsoleColor.WHITE);
        }

    }

    @Override
    public void draw(int baseRow, int baseCol) {
        ConsoleString[][] matrix = getMatrix();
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
