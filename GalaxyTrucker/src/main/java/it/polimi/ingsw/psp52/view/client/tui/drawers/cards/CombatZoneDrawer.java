package it.polimi.ingsw.psp52.view.client.tui.drawers.cards;

import it.polimi.ingsw.psp52.model.cards.CombatZoneCard;
import it.polimi.ingsw.psp52.model.cards.IncomingFire;
import it.polimi.ingsw.psp52.util.console.ConsoleColor;
import it.polimi.ingsw.psp52.util.console.ConsoleString;

public class CombatZoneDrawer extends CardDrawer {
    private final CombatZoneCard card;

    public CombatZoneDrawer(CombatZoneCard card) {
        this.card = card;
    }

    @Override
    public ConsoleString[][] getMatrix() {
        ConsoleString[][] cardMatrix = super.getMatrix();
        addNameAndLevel(card, cardMatrix);

        // Adds lines
        for (int i = 2; i < cardMatrix[0].length - 3; i++) {
            cardMatrix[5][i] = new ConsoleString("─", ConsoleColor.WHITE);
            cardMatrix[8][i] = new ConsoleString("─", ConsoleColor.WHITE);
        }

        // Adds conditions
        switch (card.getLevel()) {
            case FIRST_FLIGHT, ONE -> {
                // Crew penalty
                cardMatrix[4][4] = new ConsoleString("\uD83E\uDC47", ConsoleColor.WHITE);
                cardMatrix[4][6] = new ConsoleString("◉", ConsoleColor.WHITE);

                // Engine power penalty
                cardMatrix[7][4] = new ConsoleString("\uD83E\uDC47", ConsoleColor.WHITE);
                cardMatrix[6][6] = new ConsoleString("█", ConsoleColor.GREY);
                cardMatrix[7][6] = new ConsoleString("▲", ConsoleColor.OLIVE);
                // Crew lost
                cardMatrix[7][12] = new ConsoleString(String.valueOf(card.getResourceLost()), ConsoleColor.RED);
                cardMatrix[7][14] = new ConsoleString("◉", ConsoleColor.WHITE);
                cardMatrix[7][15] = new ConsoleString("ₓ", ConsoleColor.RED);

                // Firepower penalty
                cardMatrix[11][4] = new ConsoleString("\uD83E\uDC47", ConsoleColor.WHITE);
                cardMatrix[10][6] = new ConsoleString("║", ConsoleColor.FUCHSIA);
                cardMatrix[11][6] = new ConsoleString("█", ConsoleColor.FUCHSIA);
            }
            case TWO -> {
                // Firepower penalty
                cardMatrix[4][4] = new ConsoleString("\uD83E\uDC47", ConsoleColor.WHITE);
                cardMatrix[3][6] = new ConsoleString("║", ConsoleColor.FUCHSIA);
                cardMatrix[4][6] = new ConsoleString("█", ConsoleColor.FUCHSIA);

                // Engine power penalty
                cardMatrix[7][4] = new ConsoleString("\uD83E\uDC47", ConsoleColor.WHITE);
                cardMatrix[6][6] = new ConsoleString("█", ConsoleColor.GREY);
                cardMatrix[7][6] = new ConsoleString("▲", ConsoleColor.OLIVE);
                // Goods lost
                cardMatrix[7][12] = new ConsoleString(String.valueOf(card.getResourceLost()), ConsoleColor.RED);
                cardMatrix[7][14] = new ConsoleString("■", ConsoleColor.WHITE);
                cardMatrix[7][15] = new ConsoleString("ₓ", ConsoleColor.RED);

                // Crew penalty
                cardMatrix[11][4] = new ConsoleString("\uD83E\uDC47", ConsoleColor.WHITE);
                cardMatrix[11][6] = new ConsoleString("◉", ConsoleColor.WHITE);
            }
        }
        // Flight days lost
        cardMatrix[4][12] = new ConsoleString(String.valueOf(card.getFlightDays()), ConsoleColor.RED);
        cardMatrix[4][14] = new ConsoleString("▽", ConsoleColor.WHITE);

        // Incoming fire
        int leftBoundary = 9;
        int rightBoundary = 18;
        int baseRow = 9;
        for (int i = 0; i < card.getIncomingFire().size(); i++) {
            IncomingFire shot = card.getIncomingFire().get(i);
            ConsoleString[][] shotMatrix = IncomingFireDrawer.draw(shot);
            switch (shot.getDirection()) {
                case UP, DOWN -> {
                    int baseCol = leftBoundary + ((rightBoundary - leftBoundary - shotMatrix[0].length) / 2);
                    for (int j = 0; j < shotMatrix.length; j++) {
                        for (int k = 0; k < shotMatrix[0].length; k++) {
                            cardMatrix[baseRow + j][baseCol + k] = shotMatrix[j][k];
                        }
                    }
                }
                case LEFT -> {
                    for (int j = 0; j < shotMatrix.length; j++) {
                        for (int k = 0; k < shotMatrix[0].length; k++) {
                            cardMatrix[baseRow + j][leftBoundary + k] = shotMatrix[j][k];
                        }
                    }
                }
                case RIGHT -> {
                    int baseCol = rightBoundary - shotMatrix[0].length + 1;
                    for (int j = 0; j < shotMatrix.length; j++) {
                        for (int k = 0; k < shotMatrix[0].length; k++) {
                            cardMatrix[baseRow + j][baseCol + k] = shotMatrix[j][k];
                        }
                    }
                }
            }
            baseRow += shotMatrix.length;
        }

        return cardMatrix;
    }
}
