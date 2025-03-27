package it.polimi.ingsw.psp52.model;

import it.polimi.ingsw.psp52.model.components.Component;

public class BuildingTile extends Tile {
    private Component component;

    public BuildingTile(int row, int column) {
        super(row, column);
    }

    @Override
    public Component getComponent() {
        return component;
    }

    @Override
    public boolean addComponent(Tile[][] tiles, Component component, boolean forced) {
        if (!(forced || isPlaceable())) {
            return false;
        }
        this.component = component;
        this.component.connect(getRow(), getColumn());
        setPlaceable(false);
        if (getRow() > 0) {
            tiles[getRow() - 1][getColumn()].setPlaceable(true);
        }
        if (getRow() < tiles.length - 1) {
            tiles[getRow() + 1][getColumn()].setPlaceable(true);
        }
        if (getColumn() > 0) {
            tiles[getRow()][getColumn() - 1].setPlaceable(true);
        }
        if (getColumn() < tiles[getRow()].length - 1) {
            tiles[getRow()][getColumn() + 1].setPlaceable(true);
        }
        return true;
    }

    @Override
    public Component removeComponent(Tile[][] tiles) {
        Component removed = this.component;
        this.component = null;
        return removed;
    }

    @Override
    public boolean checkIntegrity(Tile[][] tiles) {
        return component == null || component.checkIntegrity(tiles);
    }

    @Override
    public Tile copy() {
        return new BuildingTile(getRow(), getColumn());
    }
}
