package it.polimi.ingsw.psp52.model;

public abstract class Tile {
    final int row;
    final int column;

    public Tile(int row, int column) {
        this.row = row;
        this.column = column;
    }

    public Component getComponent() {
        return null;
    }

    protected boolean canStoreComponent() {
        return false;
    }

    public boolean addComponent(Tile[][] tiles, Component component) {
        return canStoreComponent();
    }

    public Component removeComponent(Tile[][] tiles) {
        return null;
    }

    public boolean checkIntegrity(Tile[][] tiles) {
        return true;
    }

    public boolean canStoreResource(Resource resource) {
        return false;
    }

    public int countStoredResource(Resource resource) {
        return 0;
    }

    public boolean addResource(Resource resource) {
        return false;
    }

    public Resource removeResource(Resource resource) {
        return null;
    }
}
