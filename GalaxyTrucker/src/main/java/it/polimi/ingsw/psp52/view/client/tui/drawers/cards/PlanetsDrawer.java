package it.polimi.ingsw.psp52.view.client.tui.drawers.cards;

import it.polimi.ingsw.psp52.model.cards.Planet;
import it.polimi.ingsw.psp52.model.cards.PlanetsCard;
import it.polimi.ingsw.psp52.util.console.ConsoleColor;
import it.polimi.ingsw.psp52.util.console.ConsoleString;

public class PlanetsDrawer extends CardDrawer {
    private final PlanetsCard card;

    public PlanetsDrawer(PlanetsCard card) {
        this.card = card;
    }

    @Override
    public ConsoleString[][] getMatrix() {
        ConsoleString[][] cardMatrix = super.getMatrix();
        addNameAndLevel(card, cardMatrix);
        // For each planet, adds goods
        int baseRow = 4;
        for (int i = 0; i < card.getPlanets().size(); i++) {
            Planet planet = card.getPlanets().get(i);
            int goodsLength = planet.getGoods().size() * 2 - 1;
            int goodsStartPosition = (cardMatrix[0].length - goodsLength) / 2;
            for (int j = 0; j < planet.getGoods().size(); j++) {
                ConsoleColor goodColor = ConsoleColor.valueOf(planet.getGoods().get(j).getGoodType().name());
                if (planet.isOccupied()) {
                    goodColor = ConsoleColor.GREY;
                }
                cardMatrix[baseRow + i * 3][goodsStartPosition + j * 2] =
                        new ConsoleString("■", goodColor);
            }
        }
        // Adds flight days lost
        cardMatrix[14][16] = new ConsoleString(String.valueOf(card.getFlightDays()), ConsoleColor.WHITE);
        cardMatrix[14][18] = new ConsoleString("▽", ConsoleColor.WHITE);

        return cardMatrix;
    }
}
