package view.client.tui.drawers.cards;

import model.cards.OpenSpaceCard;
import util.console.ConsoleColor;
import util.console.ConsoleString;

public class OpenSpaceDrawer extends CardDrawer {
    private final OpenSpaceCard card;

    private static final ConsoleString[][] matrix = {
            new ConsoleString[] { new ConsoleString("╧", ConsoleColor.OLIVE), new ConsoleString("█", ConsoleColor.GREY), new ConsoleString("╧", ConsoleColor.OLIVE), blank, blank, blank, blank, blank, new ConsoleString("╱", ConsoleColor.WHITE), new ConsoleString("╲", ConsoleColor.WHITE), blank },
            new ConsoleString[] { blank, new ConsoleString("▲", ConsoleColor.OLIVE), blank, blank, blank, blank, blank, new ConsoleString("╱", ConsoleColor.WHITE), blank, blank, new ConsoleString("╲", ConsoleColor.WHITE) },
            new ConsoleString[] { new ConsoleString("▕", ConsoleColor.RED), new ConsoleString("█", ConsoleColor.YELLOW), new ConsoleString("▏", ConsoleColor.RED), blank, blank, blank, blank, new ConsoleString("▔", ConsoleColor.WHITE), new ConsoleString("▔", ConsoleColor.WHITE), new ConsoleString("▔", ConsoleColor.WHITE), new ConsoleString("▔", ConsoleColor.WHITE) }
    };

    public OpenSpaceDrawer(OpenSpaceCard card) {
        this.card = card;
    }

    @Override
    public ConsoleString[][] getMatrix() {
        ConsoleString[][] cardMatrix = super.getMatrix();
        addNameAndLevel(card, cardMatrix);
        int baseRow = 8;
        int baseCol = 5;
        for (int i = 0; i < matrix.length; i++) {
            for (int j = 0; j < matrix[i].length; j++) {
                cardMatrix[i + baseRow][j + baseCol] = matrix[i][j];
            }
        }

        return cardMatrix;
    }
}
