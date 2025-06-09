package it.polimi.ingsw.psp52.view.client.tui.drawers.cards;

import it.polimi.ingsw.psp52.model.cards.StardustCard;
import it.polimi.ingsw.psp52.util.console.ConsoleColor;
import it.polimi.ingsw.psp52.util.console.ConsoleString;

public class StardustDrawer extends CardDrawer {
    private final StardustCard card;

    private static final ConsoleString[][] matrix = {
            new ConsoleString[]{ blank, blank, blank, blank, blank, new ConsoleString("┬", ConsoleColor.SILVER), new ConsoleString("╥", ConsoleColor.SILVER), new ConsoleString("┬", ConsoleColor.SILVER), new ConsoleString("┬", ConsoleColor.SILVER), new ConsoleString("┬", ConsoleColor.SILVER), blank, blank, blank, blank, blank },
            new ConsoleString[]{ new ConsoleString("1", ConsoleColor.RED), blank, new ConsoleString("▽", ConsoleColor.WHITE), blank, blank, new ConsoleString("╞", ConsoleColor.SILVER), new ConsoleString("╫", ConsoleColor.SILVER), new ConsoleString("╬", ConsoleColor.SILVER), new ConsoleString("╫", ConsoleColor.SILVER), new ConsoleString("╪", ConsoleColor.SILVER), blank, blank, new ConsoleString("1", ConsoleColor.RED), blank, new ConsoleString("▽", ConsoleColor.WHITE) },
            new ConsoleString[]{ blank, blank, blank, blank, blank, new ConsoleString("┼", ConsoleColor.SILVER), new ConsoleString("┴", ConsoleColor.SILVER), new ConsoleString("╫", ConsoleColor.SILVER), new ConsoleString("╨", ConsoleColor.SILVER), new ConsoleString("┼", ConsoleColor.SILVER), blank, blank, blank, blank, blank },
            new ConsoleString[]{ blank, blank, blank, blank, blank, new ConsoleString("├", ConsoleColor.SILVER), new ConsoleString("┬", ConsoleColor.SILVER), new ConsoleString("╫", ConsoleColor.SILVER), new ConsoleString("┬", ConsoleColor.SILVER), new ConsoleString("┤", ConsoleColor.SILVER), blank, blank, blank, blank, blank },
            new ConsoleString[]{ blank, blank, blank, blank, blank, new ConsoleString("╞", ConsoleColor.SILVER), new ConsoleString(" ", ConsoleColor.SILVER), new ConsoleString("◎", ConsoleColor.WHITE), new ConsoleString(" ", ConsoleColor.SILVER), new ConsoleString("╡", ConsoleColor.SILVER), blank, blank, blank, blank, blank },
            new ConsoleString[]{ blank, blank, blank, blank, blank, new ConsoleString("└", ConsoleColor.SILVER), new ConsoleString("┴", ConsoleColor.SILVER), new ConsoleString("╨", ConsoleColor.SILVER), new ConsoleString("┴", ConsoleColor.SILVER), new ConsoleString("┘", ConsoleColor.SILVER), blank, blank, blank, blank, blank },
    };

    public StardustDrawer(StardustCard card) {
        this.card = card;
    }

    @Override
    public ConsoleString[][] getMatrix() {
        ConsoleString[][] cardMatrix = super.getMatrix();
        addNameAndLevel(card, cardMatrix);
        int baseRow = 6;
        int baseCol = 3;
        for (int i = 0; i < matrix.length; i++) {
            for (int j = 0; j < matrix[i].length; j++) {
                cardMatrix[i + baseRow][j + baseCol] = matrix[i][j];
            }
        }

        return cardMatrix;
    }
}
