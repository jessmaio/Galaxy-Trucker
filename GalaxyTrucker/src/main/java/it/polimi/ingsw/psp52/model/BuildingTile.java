package it.polimi.ingsw.psp52.model;

public class BuildingTile extends Tile {
    Component component;

    public BuildingTile(int row, int column) {
        super(row, column);
    }

    @Override
    public Component getComponent() {
        return component;
    }

    @Override
    protected boolean canStoreComponent() {
        return component != null;
    }

    @Override
    public boolean addComponent(Tile[][] tiles, Component component) {
        if (!canStoreComponent()) return false;
        this.component = component;
        this.component.connect(tiles, row, column);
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
    public boolean canStoreResource(Resource resource) {
        return component != null && component.canStoreResource(resource);
    }

    @Override
    public int countStoredResource(Resource resource) {
        if (component == null) return 0;
        return component.countStoredResource(resource);
    }

    @Override
    public boolean addResource(Resource resource) {
        return component != null && component.addResource(resource);
    }

    @Override
    public Resource removeResource(Resource resource) {
        if (component == null) return null;
        return component.removeResource(resource);
    }
}
