package it.polimi.ingsw.psp52.model;

import java.io.Serializable;

public class BoardPosition implements Serializable {
    private final int x;
    private final int y;
    private final int rotation;
    private boolean occupied;

    public BoardPosition(int x, int y, int rotation) {
        this.x = x;
        this.y = y;
        this.rotation = rotation;
        occupied = false;
    }

    public BoardPosition copy() {
        return new BoardPosition(x, y, rotation);
    }

    public boolean isOccupied() {
        return occupied;
    }

    public void setOccupied(boolean occupied) {
        this.occupied = occupied;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getRotation() {
        return rotation;
    }
}
