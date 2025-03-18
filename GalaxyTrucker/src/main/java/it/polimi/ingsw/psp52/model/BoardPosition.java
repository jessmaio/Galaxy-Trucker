package it.polimi.ingsw.psp52.model;

public class BoardPosition {
    int left;
    int right;
    int rotation;

    public BoardPosition(int left, int right, int rotation) {
        this.left = left;
        this.right = right;
        this.rotation = rotation;
    }

    public void setLeft(int left) {
        this.left = left;
    }

    public int getLeft() {
        return left;
    }

    public void setRight(int right) {
        this.right = right;
    }

    public int getRight() {
        return right;
    }

    public void setRotation(int rotation) {
        this.rotation = rotation;
    }

    public int getRotation() {
        return rotation;
    }
}
