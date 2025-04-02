package it.polimi.ingsw.psp52.model;

public class EmptyTile extends Tile {
    public EmptyTile(int row, int column) {
        super(row, column);
    }

    @Override
    protected void setPlaceable(boolean placeable) {

    }

    @Override
    public Tile copy() {
        return new EmptyTile(getRow(), getColumn());
    }
}
