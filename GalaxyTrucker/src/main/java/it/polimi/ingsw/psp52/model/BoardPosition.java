package it.polimi.ingsw.psp52.model;

import java.io.Serializable;

public class BoardPosition implements Serializable {
    private final int left;
    private final int right;
    private final int rotation;
    private boolean occupied = false;

    public BoardPosition(int left, int right, int rotation) {
        this.left = left;
        this.right = right;
        this.rotation = rotation;
    }

    public BoardPosition copy() {
        return new BoardPosition(left, right, rotation);
    }

    public boolean isOccupied() {
        return occupied;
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
