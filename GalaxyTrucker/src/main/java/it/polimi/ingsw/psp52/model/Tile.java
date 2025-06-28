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

    public boolean isPlaceable() {
        return placeable;
    }

    public boolean isValid() {
        return valid;
    }

    public void setValid(boolean valid) {
        this.valid = valid;
    }

    public void setPlaceable(boolean placeable) {
        this.placeable = placeable;
    }

    public Component getComponent() {
        return null;
    }

    /**
     * Adds a component to this tile, and if the operation was successful and not forced, sets the nearby tiles as placeable.
     * @param tiles     tiles structure of which this tile is part of
     * @param component the component to add to the current tile
     * @param forced    if true and the cell is a {@link BuildingTile}, the component is added even if the tile is marked as not placeable
     * @return          true if the component has been successfully added
     */
    public boolean addComponent(Tile[][] tiles, Component component, boolean forced) {
        return false;
    }

    /**
     * Removes the component from this tile, and sets the tile as not placeable.
     * @param tiles     tiles structure of which this tile is part of
     * @return          the removed component if it was present, otherwise null
     */
    public Component removeComponent(Tile[][] tiles) {
        return null;
    }

    /**
     * Checks the tile integrity by the rules of the tile component.
     * The tile isn't checked if it's already marked as invalid.
     * If the component is null, the method returns immediately and the tile is marked as valid.
     * @param tiles     tiles structure of which this tile is part of
     */
    public void checkIntegrity(Tile[][] tiles) {
        setValid(true);
    }

    /**
     * Creates a new {@link Tile} copying all attributes except the component.
     * @return          the new copied tile
     */
    public abstract Tile copy();
}
