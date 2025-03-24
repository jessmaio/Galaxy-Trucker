package it.polimi.ingsw.psp52.model;

import java.util.HashMap;
import java.util.Map;

public class Board {
    private BoardPosition[] path;
    private int[] startPositions;
    private BoardPosition[] hourglassSlots;
    private Credit[] finishOrderReward;
    private Map<GoodType, Integer> goodsValue = new HashMap<GoodType, Integer>();
    private int bestShipAwardPoints;
    private int lostComponentPenalty = -1;
    private String icon;

    public Board(int pathLength, int[] startPositions, Credit[] finishOrderReward, BoardPosition[] hourglassSlots, int bestShipAwardPoints, String icon, ) {
        this.path = new BoardPosition[pathLength];
        this.setStartPositions(startPositions);
        this.finishOrderReward = finishOrderReward;
        this.setGoodsValue();
        this.hourglassSlots = hourglassSlots;
        this.bestShipAwardPoints = bestShipAwardPoints;
        this.icon = icon;
    }

    private void setGoodsValue() {
        this.goodsValue.put(RED, 4);
        this.goodsValue.put(YELLOW, 3);
        this.goodsValue.put(GREEN, 2);
        this.goodsValue.put(BLUE, 1);
    }

    public BoardPosition[] getPath() {
        return path;
    }

    public int[] getStartPositions() {
        return startPositions;
    }

    private void setStartPositions(int[] startPositions) {
        this.startPositions = startPositions;
        for (int i = 0; i < startPositions.length; i++) {
            this.path[startPositions[i]].setOccupied(true);
        }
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
