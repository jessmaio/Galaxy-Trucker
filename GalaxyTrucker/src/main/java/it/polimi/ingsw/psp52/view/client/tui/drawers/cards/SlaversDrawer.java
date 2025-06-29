package it.polimi.ingsw.psp52.view.client.tui.drawers.cards;

import it.polimi.ingsw.psp52.model.cards.SlaversCard;
import it.polimi.ingsw.psp52.util.console.ConsoleColor;
import it.polimi.ingsw.psp52.util.console.ConsoleString;

public class SlaversDrawer extends CardDrawer {
    private final SlaversCard card;

    public SlaversDrawer(SlaversCard card) {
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
        // Adds crew lost
        cardMatrix[4][15] = new ConsoleString(String.valueOf(card.getCrewLost()), ConsoleColor.RED);
        cardMatrix[4][17] = new ConsoleString("◉", ConsoleColor.WHITE);
        cardMatrix[4][18] = new ConsoleString("ₓ", ConsoleColor.RED);
        // Adds credits
        cardMatrix[14][9] = new ConsoleString(String.valueOf(card.getCredits()), ConsoleColor.WHITE);
        cardMatrix[14][11] = new ConsoleString("¢", ConsoleColor.WHITE);
        // Adds flight days lost
        cardMatrix[14][16] = new ConsoleString(String.valueOf(card.getFlightDays()), ConsoleColor.WHITE);
        cardMatrix[14][18] = new ConsoleString("▽", ConsoleColor.WHITE);

        return cardMatrix;
    }
}
