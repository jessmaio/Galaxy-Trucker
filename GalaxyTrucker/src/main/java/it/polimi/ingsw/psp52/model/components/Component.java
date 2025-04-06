package it.polimi.ingsw.psp52.model.components;

import it.polimi.ingsw.psp52.model.Direction;
import it.polimi.ingsw.psp52.model.Tile;
import it.polimi.ingsw.psp52.controller.visitors.ComponentVisitor;

import java.util.EnumMap;
import java.util.Objects;

public abstract class Component {
    private final String name;
    private final String icon;
    private boolean discovered;
    private Direction orientation;
    private boolean connected;
    private Integer row;
    private Integer column;
    private final EnumMap<Direction, Connector> connectors;

    public Component(String name,
                     String icon,
                     Direction orientation,
                     EnumMap<Direction, Connector> connectors) {
        this.name = name;
        this.icon = icon;
        this.discovered = false;
        this.orientation = orientation;
        this.connected = false;
        this.connectors = Objects.requireNonNullElseGet(connectors, () -> new EnumMap<>(Direction.class));
    }

    protected Component(Component component) {
        this.name = component.getName();
        this.icon = component.getIcon();
        this.discovered = component.isDiscovered();
        this.orientation = component.getOrientation();
        this.connected = component.isConnected();
        this.row = component.getRow();
        this.column = component.getColumn();
        this.connectors = new EnumMap<>(Direction.class);
        for (Direction direction : Direction.values()) {
            this.connectors.put(direction, component.getConnectors().get(direction).copy());
        }
    }

    public abstract Component copy();

    public String getName() {
        return name;
    }

    public String getIcon() {
        return icon;
    }

    public Direction getOrientation() {
        return orientation;
    }

    public EnumMap<Direction, Connector> getConnectors() {
        return connectors;
    }

    public boolean isDiscovered() {
        return discovered;
    }

    public boolean isConnected() {
        return connected;
    }

    public Integer getRow() {
        return row;
    }

    public Integer getColumn() {
        return column;
    }

    public void discover() {
        discovered = true;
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

    public void connect(int row, int column) {
        this.row = row;
        this.column = column;

        connected = true;
    }

    public void checkIntegrity(Tile[][] tiles) {
        checkGeneralConstraints(tiles);
        if (tiles[row][column].isValid()) {
            checkSpecificConstraints(tiles);
        }
    }

    protected void checkGeneralConstraints(Tile[][] tiles) {
        // Removes errors on edge cases
        if (tiles == null || tiles.length == 0 || tiles[0].length == 0) {
            return;
        }

        // Iterate through every side
        for (Direction direction: connectors.keySet()) {
            Component neighbor = getNeighborComponent(tiles, direction);
            if (!(neighbor == null || canConnect(tiles, direction))) {
                tiles[row][column].setValid(false);
                tiles[neighbor.getRow()][neighbor.getColumn()].setValid(false);
            }
        }
    }

    protected void checkSpecificConstraints(Tile[][] tiles) {
        tiles[row][column].setValid(true);
    }

    private boolean canConnect(Tile[][] tiles, Direction direction) {
        Component neighbor = getNeighborComponent(tiles, direction);
        return switch (direction) {
            case UP -> neighbor == null || connectors.get(Direction.UP).matches(neighbor.connectors.get(Direction.DOWN));
            case DOWN -> neighbor == null || connectors.get(Direction.DOWN).matches(neighbor.connectors.get(Direction.UP));
            case LEFT -> neighbor == null || connectors.get(Direction.LEFT).matches(neighbor.connectors.get(Direction.RIGHT));
            case RIGHT -> neighbor == null || connectors.get(Direction.RIGHT).matches(neighbor.connectors.get(Direction.LEFT));
        };
    }

    public Component getNeighborComponent(Tile[][] tiles, Direction direction) {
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

    public boolean isConnectedTo(Component other) {
        if (other == null) return false;
        return (row == other.getRow() - 1 && column.equals(other.getColumn()) && connectors.get(Direction.DOWN).isConnected(other.getConnectors().get(Direction.UP))) ||
                (row == other.getRow() + 1 && column.equals(other.getColumn()) && connectors.get(Direction.UP).isConnected(other.getConnectors().get(Direction.DOWN))) ||
                (column == other.getColumn() - 1 && row.equals(other.getRow()) && connectors.get(Direction.RIGHT).isConnected(other.getConnectors().get(Direction.LEFT))) ||
                (column == other.getColumn() + 1 && row.equals(other.getRow()) && connectors.get(Direction.LEFT).isConnected(other.getConnectors().get(Direction.RIGHT)));
    }

    public abstract boolean testType(ComponentVisitor visitor);
}
