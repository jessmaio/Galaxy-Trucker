package it.polimi.ingsw.psp52.view.client.tui.drawers.cards;

import it.polimi.ingsw.psp52.model.cards.SmugglersCard;
import it.polimi.ingsw.psp52.util.console.ConsoleColor;
import it.polimi.ingsw.psp52.util.console.ConsoleString;

public class SmugglersDrawer extends CardDrawer {
    private final SmugglersCard card;

    public SmugglersDrawer(SmugglersCard card) {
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
        // Adds goods lost
        cardMatrix[4][15] = new ConsoleString(String.valueOf(card.getGoodsLost()), ConsoleColor.RED);
        cardMatrix[4][17] = new ConsoleString("■", ConsoleColor.WHITE);
        cardMatrix[4][18] = new ConsoleString("ₓ", ConsoleColor.RED);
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
