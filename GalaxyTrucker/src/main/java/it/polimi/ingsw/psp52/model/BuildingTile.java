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
        // Component can't be placed
        if (!(forced || isPlaceable()) || component == null) {
            return false;
        }
        this.component = component;
        this.component.connect(getRow(), getColumn());
        setPlaceable(false);

        if (forced) {
            return true;
        }

        // tiles "doesn't exist"
        if (tiles != null && tiles.length != 0 && tiles[0].length != 0) {
            // Tile is in tiles: can access neighbor tiles
            if ((getRow() >= 0) && (getColumn() >= 0) && (getRow() < tiles.length) && (getColumn() < tiles[getRow()].length)) {
                if (getRow() > 0 && tiles[getRow() - 1][getColumn()].getComponent() == null) {
                    tiles[getRow() - 1][getColumn()].setPlaceable(true);
                }
                if (getRow() < tiles.length - 1 && tiles[getRow() + 1][getColumn()].getComponent() == null) {
                    tiles[getRow() + 1][getColumn()].setPlaceable(true);
                }
                if (getColumn() > 0 && tiles[getRow()][getColumn() - 1].getComponent() == null) {
                    tiles[getRow()][getColumn() - 1].setPlaceable(true);
                }
                if (getColumn() < tiles[getRow()].length - 1 && tiles[getRow()][getColumn() + 1].getComponent() == null) {
                    tiles[getRow()][getColumn() + 1].setPlaceable(true);

                }
            }
        }
        return true;
    }

    @Override
    public Component removeComponent(Tile[][] tiles) {
        Component removed = this.component;
        this.component = null;
        setPlaceable(false);
        return removed;
    }

    @Override
    public void checkIntegrity(Tile[][] tiles) {
        if (!isValid()) {
            return;
        }
        if (component != null) {
            component.checkIntegrity(tiles);
        }
    }

    @Override
    public Tile copy() {
        return new BuildingTile(getRow(), getColumn());
    }
}
