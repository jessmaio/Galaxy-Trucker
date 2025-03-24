package it.polimi.ingsw.psp52.model;

public class BoardPosition {
    private int left;
    private int right;
    private int rotation;
    private boolean occupied = false;

    public BoardPosition(int left, int right, int rotation) {
        this.left = left;
        this.right = right;
        this.rotation = rotation;
    }

    public void setBoardPosition(int left, int right, int rotation) {
        this.left = left;
        this.right = right;
        this.rotation = rotation;
    }

    public BoardPosition getBoardPosition() {
        return new BoardPosition(left, right, rotation);
    }

    public boolean getOccupied(){
        return this.occupied;
    }

    public void setOccupied(boolean occupied) {
        this.occupied = occupied;
    }

    public int getLeft() {
        return left;
    }

    public int getRight() {
        return right;
    }

    public int getRotation() {
        return rotation;
    }
}
