package it.polimi.ingsw.psp52.view.client.tui.drawers.cards;

import it.polimi.ingsw.psp52.model.cards.AbandonedStationCard;
import it.polimi.ingsw.psp52.util.console.ConsoleColor;
import it.polimi.ingsw.psp52.util.console.ConsoleString;

public class AbandonedStationDrawer extends CardDrawer {
    private final AbandonedStationCard card;

    public AbandonedStationDrawer(AbandonedStationCard card) {
        this.card = card;
    }

    @Override
    public ConsoleString[][] getMatrix() {
        ConsoleString[][] cardMatrix = super.getMatrix();
        addNameAndLevel(card, cardMatrix);
        // Adds crew required
        cardMatrix[4][2] = new ConsoleString("◉", ConsoleColor.WHITE);
        cardMatrix[4][4] = new ConsoleString(String.valueOf(card.getCrewRequired()), ConsoleColor.WHITE);
        // Adds goods
        int goodsLength = card.getGoods().size() * 2 - 1;
        int goodsStartPosition = (cardMatrix[0].length - goodsLength) / 2;
        for (int i = 0; i < card.getGoods().size(); i++) {
            cardMatrix[14][goodsStartPosition + i * 2] = new ConsoleString("■", ConsoleColor.valueOf(card.getGoods().get(i).getGoodType().name()));
        }
        // Adds flight days lost
        cardMatrix[14][16] = new ConsoleString(String.valueOf(card.getFlightDays()), ConsoleColor.WHITE);
        cardMatrix[14][18] = new ConsoleString("▽", ConsoleColor.WHITE);

        return cardMatrix;
    }
}
