package it.polimi.ingsw.psp52.model;

import it.polimi.ingsw.psp52.model.components.Component;

import java.io.Serializable;

public abstract class Tile implements Serializable {
    private final int row;
    private final int column;
    private boolean placeable;
    private boolean valid;

    public Tile(int row, int column) {
        this.row = row;
        this.column = column;
        this.placeable = false;
        this.valid = true;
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

    public boolean isValid() {
        return valid;
    }

    public void setValid(boolean valid) {
        this.valid = valid;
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

    public void checkIntegrity(Tile[][] tiles) {
        setValid(true);
    }

    public abstract Tile copy();
}
