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
                 BoardPosition[] hourglassSlots,
                 int[] finishOrderReward,
                 int bestShipAwardPoints,
                 int goodsValueMultiplier,
                 int lostComponentPenalty,
                 String icon) {
        this.path = new BoardPosition[path.length];
        for (int i = 0; i < path.length; i++) {
            this.path[i] = new BoardPosition(path[i].getLeft(), path[i].getRight(), path[i].getRotation());
        }
        this.startPositions = startPositions;
        this.finishOrderReward = finishOrderReward;
        this.hourglassSlots = new BoardPosition[hourglassSlots.length];
        for (int i = 0; i < hourglassSlots.length; i++) {
            this.hourglassSlots[i] = new BoardPosition(hourglassSlots[i].getLeft(), hourglassSlots[i].getRight(), hourglassSlots[i].getRotation());
        }
        this.bestShipAwardPoints = bestShipAwardPoints;
        this.goodsValueMultiplier = goodsValueMultiplier;
        this.lostComponentPenalty = lostComponentPenalty;
        this.icon = icon;
    }

    private Board(Board board) {
        this.path = new BoardPosition[board.getPath().length];
        for (int i = 0; i < board.getPath().length; i++) {
            this.path[i] = board.getPath()[i].copy();
        }
        this.startPositions = new int[board.getStartPositions().length];
        for (int i = 0; i < board.getStartPositions().length; i++) {
            this.startPositions[i] = board.getStartPositions()[i];
        }
        this.hourglassSlots = new BoardPosition[board.getHourglassSlots().length];
        for (int i = 0; i < board.getHourglassSlots().length; i++) {
            this.hourglassSlots[i] = board.getHourglassSlots()[i].copy();
        }
        this.finishOrderReward = new int[board.getFinishOrderReward().length];
        for (int i = 0; i < board.getFinishOrderReward().length; i++) {
            this.finishOrderReward[i] = board.getFinishOrderReward()[i];
        }
        this.bestShipAwardPoints = board.getBestShipAwardPoints();
        this.goodsValueMultiplier = board.getGoodsValueMultiplier();
        this.lostComponentPenalty = board.getLostComponentPenalty();
        this.icon = board.getIcon();
    }

    public Board copy() {
        return new Board(this);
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
