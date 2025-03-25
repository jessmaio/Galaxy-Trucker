package it.polimi.ingsw.psp52.model;

public class Board {
    private final BoardPosition[] path;
    private final int[] startPositions;
    private final BoardPosition[] hourglassSlots;
    private final int[] finishOrderReward;
    private final int bestShipAwardPoints;
    private final int goodsValueMultiplier;
    private final int lostComponentPenalty;
    private final String icon;

    public Board(BoardPosition[] path,
                 int[] startPositions,
                 int[] finishOrderReward,
                 BoardPosition[] hourglassSlots,
                 int bestShipAwardPoints,
                 int goodsValueMultiplier,
                 int lostComponentPenalty,
                 String icon) {
        this.path = path;
        this.startPositions = startPositions;
        this.finishOrderReward = finishOrderReward;
        this.hourglassSlots = hourglassSlots;
        this.bestShipAwardPoints = bestShipAwardPoints;
        this.goodsValueMultiplier = goodsValueMultiplier;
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

    public int[] getFinishOrderReward() {
        return finishOrderReward;
    }

    public int getBestShipAwardPoints() {
        return bestShipAwardPoints;
    }

    public int getGoodsValueMultiplier() {
        return goodsValueMultiplier;
    }

    public int getLostComponentPenalty() {
        return lostComponentPenalty;
    }

    public String getIcon() {
        return icon;
    }
}
