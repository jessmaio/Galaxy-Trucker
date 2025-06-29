package it.polimi.ingsw.psp52.view.client.tui.drawers.cards;

import it.polimi.ingsw.psp52.model.cards.AbandonedShipCard;
import it.polimi.ingsw.psp52.util.console.ConsoleColor;
import it.polimi.ingsw.psp52.util.console.ConsoleString;

public class AbandonedShipDrawer extends CardDrawer {
    private final AbandonedShipCard card;

    public AbandonedShipDrawer(AbandonedShipCard card) {
        this.card = card;
    }

    @Override
    public ConsoleString[][] getMatrix() {
        ConsoleString[][] cardMatrix = super.getMatrix();
        addNameAndLevel(card, cardMatrix);
        // Adds crew lost
        cardMatrix[14][4] = new ConsoleString(String.valueOf(card.getCrewLost()), ConsoleColor.RED);
        cardMatrix[14][6] = new ConsoleString("◉", ConsoleColor.WHITE);
        cardMatrix[14][7] = new ConsoleString("ₓ", ConsoleColor.RED);
        // Adds credits gained
        cardMatrix[14][10] = new ConsoleString(String.valueOf(card.getCredits()), ConsoleColor.WHITE);
        cardMatrix[14][12] = new ConsoleString("¢", ConsoleColor.WHITE);
        // Adds flight days lost
        cardMatrix[14][16] = new ConsoleString(String.valueOf(card.getFlightDays()), ConsoleColor.WHITE);
        cardMatrix[14][18] = new ConsoleString("▽", ConsoleColor.WHITE);

        return cardMatrix;
    }
}
