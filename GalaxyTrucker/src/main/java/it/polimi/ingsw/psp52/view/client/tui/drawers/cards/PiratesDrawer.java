package it.polimi.ingsw.psp52.view.client.tui.drawers.cards;

import it.polimi.ingsw.psp52.model.cards.PiratesCard;
import it.polimi.ingsw.psp52.util.console.ConsoleColor;
import it.polimi.ingsw.psp52.util.console.ConsoleString;

public class PiratesDrawer extends CardDrawer {
    private final PiratesCard card;

    public PiratesDrawer(PiratesCard card) {
        this.card = card;
    }

    @Override
    public ConsoleString[][] getMatrix() {
        ConsoleString[][] cardMatrix = super.getMatrix();
        addNameAndLevel(card, cardMatrix);
        // Adds firepower required
        cardMatrix[3][2] = new ConsoleString("║", ConsoleColor.FUCHSIA);
        cardMatrix[4][2] = new ConsoleString("█", ConsoleColor.FUCHSIA);
        cardMatrix[4][4] = new ConsoleString(String.valueOf(card.getRequiredFirepower()), ConsoleColor.WHITE);
        // Adds shots
        int baseRow = 3;
        int baseCol = 17;
        for (int i = 0; i < card.getIncomingFire().size(); i++) {
            ConsoleString[][] incomingFireMatrix = IncomingFireDrawer.draw(card.getIncomingFire().get(i));
            for (int j = 0; j < incomingFireMatrix.length; j++) {
                for (int k = 0; k < incomingFireMatrix[j].length; k++) {
                    cardMatrix[baseRow + j][baseCol + k] = incomingFireMatrix[j][k];
                }
            }
            baseRow += incomingFireMatrix.length;
        }
        // Adds credits
        cardMatrix[14][9] = new ConsoleString(String.valueOf(card.getCredits()), ConsoleColor.WHITE);
        cardMatrix[14][11] = new ConsoleString("¢", ConsoleColor.WHITE);
        // Adds flight days lost
        cardMatrix[14][16] = new ConsoleString(String.valueOf(card.getFlightDays()), ConsoleColor.WHITE);
        cardMatrix[14][18] = new ConsoleString("▽", ConsoleColor.WHITE);

        return cardMatrix;
    }
}
