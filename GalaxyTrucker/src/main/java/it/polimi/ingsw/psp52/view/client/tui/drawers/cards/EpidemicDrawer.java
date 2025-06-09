package it.polimi.ingsw.psp52.view.client.tui.drawers.cards;

import it.polimi.ingsw.psp52.model.cards.EpidemicCard;
import it.polimi.ingsw.psp52.util.console.ConsoleColor;
import it.polimi.ingsw.psp52.util.console.ConsoleString;

public class EpidemicDrawer extends CardDrawer {
    private final EpidemicCard card;

    private static final ConsoleString[][] matrix = {
            new ConsoleString[]{ new ConsoleString("┌", ConsoleColor.SILVER), new ConsoleString("┬", ConsoleColor.SILVER), new ConsoleString("┬", ConsoleColor.SILVER), new ConsoleString("┬", ConsoleColor.SILVER), new ConsoleString("┐", ConsoleColor.SILVER), blank, blank, blank },
            new ConsoleString[]{ new ConsoleString("╞", ConsoleColor.SILVER), new ConsoleString("◉", ConsoleColor.WHITE), new ConsoleString("◎", ConsoleColor.WHITE), new ConsoleString("◉", ConsoleColor.WHITE), new ConsoleString("╡", ConsoleColor.SILVER), blank, new ConsoleString("◉", ConsoleColor.WHITE), new ConsoleString("ₓ", ConsoleColor.RED) },
            new ConsoleString[]{ new ConsoleString("├", ConsoleColor.SILVER), new ConsoleString("┴", ConsoleColor.SILVER), new ConsoleString("╫", ConsoleColor.SILVER), new ConsoleString("┴", ConsoleColor.SILVER), new ConsoleString("┼", ConsoleColor.SILVER), blank, blank, blank},
            new ConsoleString[]{ new ConsoleString("├", ConsoleColor.SILVER), new ConsoleString("┬", ConsoleColor.SILVER), new ConsoleString("╫", ConsoleColor.SILVER), new ConsoleString("┬", ConsoleColor.SILVER), new ConsoleString("┤", ConsoleColor.SILVER), blank, blank, blank },
            new ConsoleString[]{ new ConsoleString("╞", ConsoleColor.SILVER), new ConsoleString("◉", ConsoleColor.PURPLE), new ConsoleString("◎", ConsoleColor.WHITE), new ConsoleString(" ", ConsoleColor.SILVER), new ConsoleString("╡", ConsoleColor.SILVER), blank, new ConsoleString("◉", ConsoleColor.WHITE), new ConsoleString("ₓ", ConsoleColor.RED) },
            new ConsoleString[]{ new ConsoleString("└", ConsoleColor.SILVER), new ConsoleString("┴", ConsoleColor.SILVER), new ConsoleString("╨", ConsoleColor.SILVER), new ConsoleString("┴", ConsoleColor.SILVER), new ConsoleString("┘", ConsoleColor.SILVER), blank, blank, blank },
    };

    public EpidemicDrawer(EpidemicCard card) {
        this.card = card;
    }

    @Override
    public ConsoleString[][] getMatrix() {
        ConsoleString[][] cardMatrix = super.getMatrix();
        addNameAndLevel(card, cardMatrix);
        int baseRow = 6;
        int baseCol = 7;
        for (int i = 0; i < matrix.length; i++) {
            for (int j = 0; j < matrix[i].length; j++) {
                cardMatrix[i + baseRow][j + baseCol] = matrix[i][j];
            }
        }

        return cardMatrix;
    }
}
