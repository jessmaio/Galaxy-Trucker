package it.polimi.ingsw.psp52.model;

import it.polimi.ingsw.psp52.model.components.Component;

public abstract class Tile {
    private final int row;
    private final int column;
    private boolean placeable;

    public Tile(int row, int column) {
        this.row = row;
        this.column = column;
        this.placeable = false;
    }

    public int getRow() {
        return row;
    }

    public int getColumn() {
        return column;
    }

    protected boolean isPlaceable() {
        return placeable;
    }

    protected void setPlaceable(boolean placeable) {
        this.placeable = placeable;
    }

    public Component getComponent() {
        return null;
    }

    public boolean addComponent(Tile[][] tiles, Component component, boolean forced) {
        return false;
    }

    public Component removeComponent(Tile[][] tiles) {
        return null;
    }

    public boolean checkIntegrity(Tile[][] tiles) {
        return true;
    }

    public abstract Tile copy();
}
