package it.polimi.ingsw.psp52.model;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Map;

public class Component {
    String type;
    String icon;
    boolean connected;
    Direction orientation;
    Integer row;
    Integer column;
    EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);

    public Component(String type,
                     String icon,
                     boolean connected,
                     Direction orientation,
                     EnumMap<Direction, Connector> connectors) {
        this.type = type;
        this.icon = icon;
        this.connected = connected;
        this.orientation = orientation;
        // Deep copy
        for (Map.Entry<Direction, Connector> entry : connectors.entrySet()) {
            this.connectors.put(entry.getKey(), entry.getValue().clone());
        }
    }

    public String getType() {
        return type;
    }

    public void discover() {

    }

    public void rotate(Direction direction) {
        Connector temp = connectors.get(Direction.UP);
        switch (direction) {
            case LEFT:
                connectors.put(Direction.UP, connectors.get(Direction.RIGHT));
                connectors.put(Direction.RIGHT, connectors.get(Direction.DOWN));
                connectors.put(Direction.DOWN, connectors.get(Direction.LEFT));
                connectors.put(Direction.LEFT, temp);
                switch (orientation) {
                    case UP -> orientation = Direction.LEFT;
                    case DOWN -> orientation = Direction.RIGHT;
                    case LEFT -> orientation = Direction.DOWN;
                    case RIGHT -> orientation = Direction.UP;
                }
                break;
            case RIGHT:
                connectors.put(Direction.UP, connectors.get(Direction.LEFT));
                connectors.put(Direction.LEFT, connectors.get(Direction.DOWN));
                connectors.put(Direction.DOWN, connectors.get(Direction.RIGHT));
                connectors.put(Direction.RIGHT, temp);
                switch (orientation) {
                    case UP -> orientation = Direction.RIGHT;
                    case DOWN -> orientation = Direction.LEFT;
                    case LEFT -> orientation = Direction.UP;
                    case RIGHT -> orientation = Direction.DOWN;
                }
                break;
            default:
                break;
        }
    }

    public void connect(Tile[][] tiles, int row, int column) {
        this.row = row;
        this.column = column;

        // TODO: see if it's connected to the main body of the ship
    }

    public boolean checkIntegrity(Tile[][] tiles) {
        return checkGeneralConstraints(tiles) && checkSpecificConstraints(tiles);
    }

    protected boolean checkGeneralConstraints(Tile[][] tiles) {
        // Removes errors on edge cases
        if (tiles == null || tiles.length == 0 || tiles[0].length == 0) {
            return true;
        }

        // Iterate through every side
        for (Direction direction: connectors.keySet()) {
            if (!canConnect(tiles, direction)) return false;
        }
        return true;
    }

    protected boolean checkSpecificConstraints(Tile[][] tiles) {
        return true;
    }

    private boolean canConnect(Tile[][] tiles, Direction direction) {
        Component neighbor = getNeighborComponent(tiles, direction);
        return switch (direction) {
            case UP -> neighbor == null || matchedConnectors(connectors.get(Direction.UP), neighbor.connectors.get(Direction.DOWN));
            case DOWN -> neighbor == null || matchedConnectors(connectors.get(Direction.DOWN), neighbor.connectors.get(Direction.UP));
            case LEFT -> neighbor == null || matchedConnectors(connectors.get(Direction.LEFT), neighbor.connectors.get(Direction.RIGHT));
            case RIGHT -> neighbor == null || matchedConnectors(connectors.get(Direction.RIGHT), neighbor.connectors.get(Direction.LEFT));
        };
    }

    protected Component getNeighborComponent(Tile[][] tiles, Direction direction) {
        int maxRow = tiles.length;
        int maxColumn = tiles[0].length;
        Component neighbor = null;
        switch (direction) {
            case UP -> {
                if (row - 1 >= 0) neighbor = tiles[row - 1][column].getComponent();
            }
            case DOWN -> {
                if (row + 1 < maxRow) neighbor = tiles[row + 1][column].getComponent();
            }
            case LEFT -> {
                if (column - 1 >= 0) neighbor = tiles[row][column - 1].getComponent();
            }
            case RIGHT -> {
                if (column + 1 < maxColumn) neighbor = tiles[row][column + 1].getComponent();
            }
        }
        return neighbor;
    }

    // TODO: put in connectors as connector.matches(connector)
    private boolean matchedConnectors(Connector c1, Connector c2) {
        if (c1 == null || c2 == null) return true;

        // Either the two connectors are of equal type or one of the two is universal and the other isn't a smooth side
        return (c1.connectorType == c2.connectorType ||
                (c1.connectorType == ConnectorType.UNIVERSAL && c2.connectorType != ConnectorType.NONE) ||
                (c1.connectorType == ConnectorType.UNIVERSAL && c2.connectorType != ConnectorType.NONE));
    }

    public boolean canStoreResource(Resource resource) {
        return false;
    }

    protected int hasStorageSpace() {
        return 0;
    }

    public float countStoredResource(Resource resource) {
        return 0;
    }

    public List<Resource> getStoredResources() {
        return new ArrayList<Resource>();
    }

    public boolean addResource(Resource resource) {
        return false;
    }

    public Resource removeResource(Resource resource) {
        return null;
    }

    public boolean canShield(Direction direction) {
        return false;
    }
}
