package it.polimi.ingsw.psp52.view.client.tui.drawers.cards;

import it.polimi.ingsw.psp52.model.Direction;
import it.polimi.ingsw.psp52.model.cards.IncomingFire;
import it.polimi.ingsw.psp52.model.cards.MeteorsCard;
import it.polimi.ingsw.psp52.util.console.ConsoleString;

import java.util.ArrayList;
import java.util.List;

public class MeteorsDrawer extends CardDrawer {
    private final MeteorsCard card;

    public MeteorsDrawer(MeteorsCard card) {
        this.card = card;
    }

    @Override
    public ConsoleString[][] getMatrix() {
        ConsoleString[][] cardMatrix = super.getMatrix();
        addNameAndLevel(card, cardMatrix);

        // Meteors
        int leftBoundary = 3;
        int rightBoundary = 18;
        int baseRow = 5;

        List<List<IncomingFire>> meteorsByLine = new ArrayList<>();
        meteorsByLine.add(new ArrayList<>());
        meteorsByLine.getFirst().add(card.getMeteors().getFirst());
        for (int i = 1; i < card.getMeteors().size(); i++) {
            IncomingFire meteor = card.getMeteors().get(i);
            IncomingFire previousMeteor = card.getMeteors().get(i - 1);
            if (meteor.getDirection() == Direction.LEFT || meteor.getDirection() == Direction.RIGHT ||
                    meteor.getDirection() != previousMeteor.getDirection()) {
                meteorsByLine.add(new ArrayList<>());
            }
            meteorsByLine.getLast().add(meteor);
        }

        for (List<IncomingFire> meteorsLine : meteorsByLine) {
            switch (meteorsLine.getFirst().getDirection()) {
                case UP, DOWN -> {
                    int baseCol = leftBoundary + ((rightBoundary - leftBoundary - meteorsLine.size() * 2) / 2);
                    for (IncomingFire shot : meteorsLine) {
                        ConsoleString[][] shotMatrix = IncomingFireDrawer.draw(shot);
                        for (int j = 0; j < shotMatrix.length; j++) {
                            for (int k = 0; k < shotMatrix[0].length; k++) {
                                cardMatrix[baseRow + j][baseCol + k] = shotMatrix[j][k];
                            }
                        }
                        baseCol += 2;
                    }
                    baseRow += 2;
                }
                case LEFT -> {
                    for (IncomingFire shot : meteorsLine) {
                        ConsoleString[][] shotMatrix = IncomingFireDrawer.draw(shot);
                        for (int j = 0; j < shotMatrix.length; j++) {
                            for (int k = 0; k < shotMatrix[0].length; k++) {
                                cardMatrix[baseRow + j][leftBoundary + k] = shotMatrix[j][k];
                            }
                        }
                        baseRow += 2;
                    }
                }
                case RIGHT -> {
                    for (IncomingFire shot : meteorsLine) {
                        ConsoleString[][] shotMatrix = IncomingFireDrawer.draw(shot);
                        int baseCol = rightBoundary - shotMatrix[0].length + 1;
                        for (int j = 0; j < shotMatrix.length; j++) {
                            for (int k = 0; k < shotMatrix[0].length; k++) {
                                cardMatrix[baseRow + j][baseCol + k] = shotMatrix[j][k];
                            }
                        }
                        baseRow += 2;
                    }
                }
            }
        }

        return cardMatrix;
    }
}
