package it.polimi.ingsw.psp52.model;

import java.util.Map;

public class Board {
    BoardPosition[] path;
    int[] startPositions;
    BoardPosition[] hourglassSlots;
    Credit[] finishOrderReward;
    Map<GoodType, Integer> goodsValue;
    int bestShipAwardPoints;
    int lostComponentPenalty;
    String icon;

    public Board(BoardPosition[] path, int[] startPositions, String icon, int bestShipAwardPoints, int lostComponentPenalty) {
        this.path = path;
        this.startPositions = startPositions;
        this.hourglassSlots = new BoardPosition[4];
        this.finishOrderReward = new Credit[4];
        this.goodsValue = null;
        this.bestShipAwardPoints = bestShipAwardPoints;
        this.lostComponentPenalty = lostComponentPenalty;
        this.icon = icon;
    }

    public BoardPosition[] getPath() {
        return path;
    }

    public int[] getStartPositions() {
        return startPositions;
    }

    public BoardPosition[] getHourglassSlots() {
        return hourglassSlots;
    }

    public Credit[] getFinishOrderReward() {
        return finishOrderReward;
    }

    public int getBestShipAwardPoints() {
        return bestShipAwardPoints;
    }

    public int getLostComponentPenalty() {
        return lostComponentPenalty;
    }

}
