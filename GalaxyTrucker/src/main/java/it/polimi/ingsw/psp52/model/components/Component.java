package it.polimi.ingsw.psp52.model.components;

import it.polimi.ingsw.psp52.model.Direction;
import it.polimi.ingsw.psp52.model.Tile;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.ComponentVisitor;

import java.io.Serializable;
import java.util.EnumMap;

public abstract class Component implements Serializable {
    private final String name;
    private final String icon;
    private boolean discovered;
    private boolean reserved;
    private Direction orientation;
    private boolean connected;
    private Integer row;
    private Integer column;
    private final EnumMap<Direction, Connector> connectors;

    public Component(String name,
                     String icon,
                     EnumMap<Direction, Connector> connectors) {
        this.name = name;
        this.icon = icon;
        this.orientation = Direction.UP;
        this.discovered = false;
        this.reserved = false;
        this.connected = false;
        this.connectors = new EnumMap<>(Direction.class);
        for (Direction direction : Direction.values()) {
            if (connectors.containsKey(direction) && connectors.get(direction) != null) {
                this.connectors.put(direction, connectors.get(direction).copy());
            }
            else {
                this.connectors.put(direction, new Connector(ConnectorType.NONE));
            }
        }
    }

    protected Component(Component component) {
        this.name = component.getName();
        this.icon = component.getIcon();
        this.discovered = component.isDiscovered();
        this.reserved = component.isReserved();
        this.orientation = component.getOrientation();
        this.connected = component.isConnected();
        this.row = component.getRow();
        this.column = component.getColumn();
        this.connectors = new EnumMap<>(Direction.class);
        for (Direction direction : Direction.values()) {
            if (component.getConnectors().containsKey(direction) && component.getConnectors().get(direction) != null) {
                this.connectors.put(direction, component.getConnectors().get(direction).copy());
            }
            else {
                this.connectors.put(direction, new Connector(ConnectorType.NONE));
            }
        }
    }

    /**
     * Makes a copy of this component.
     * @return              the copied component
     */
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

    public boolean isReserved() {
        return reserved;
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

    public void reserve() {
        reserved = true;
    }

    /**
     * Rotates the component in the specified direction. Doesn't rotate connected components.
     * @param direction     Direction of the rotation.
     *                      Can be {@link Direction#LEFT} (counter-clockwise) or {@link Direction#RIGHT} (clockwise)
     */
    public void rotate(Direction direction) {
        if (connected) {
            return;
        }
        Connector temp = connectors.get(Direction.UP);
        switch (direction) {
            case LEFT:
                connectors.put(Direction.UP, connectors.get(Direction.RIGHT));
                connectors.put(Direction.RIGHT, connectors.get(Direction.DOWN));
                connectors.put(Direction.DOWN, connectors.get(Direction.LEFT));
                connectors.put(Direction.LEFT, temp);
                break;
            case RIGHT:
                connectors.put(Direction.UP, connectors.get(Direction.LEFT));
                connectors.put(Direction.LEFT, connectors.get(Direction.DOWN));
                connectors.put(Direction.DOWN, connectors.get(Direction.RIGHT));
                connectors.put(Direction.RIGHT, temp);
                break;
            default:
                break;
        }
        orientation = orientation.getRotated(direction);
    }

    /**
     * Sets {@code row} and {@code column} to the specified values, and sets {@code connected} to true.
     * @param row           the row index of the component
     * @param column        the column index of the component
     */
    public void connect(int row, int column) {
        this.row = row;
        this.column = column;

        connected = true;
    }

    /**
     * Checks whether the placement of this component inside the {@code tiles} matrix is valid.
     * @param tiles         the tiles matrix the component is inserted into
     */
    public void checkIntegrity(Tile[][] tiles) {
        checkGeneralConstraints(tiles);
        if (tiles[row][column].isValid()) {
            checkSpecificConstraints(tiles);
        }
    }

    /**
     * Checks the component's general constraints:
     * assures the component's connectors can connect to those of its neighboring components.
     * @param tiles         the tiles matrix the component is inserted into
     */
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

    /**
     * Checks the component's specific constraints.
     * @param tiles         the tiles matrix the component is inserted into
     */
    protected void checkSpecificConstraints(Tile[][] tiles) {
        tiles[row][column].setValid(true);
    }

    /**
     * Checks whether this component can connect to the adjacent tile along the provided {@code direction}.
     * Sets the exposed status of the connector in that direction.
     * @param tiles         the tiles matrix the component is inserted into
     * @param direction     the direction along which the check is performed
     * @return              true if the component can connect to its neighbor along the direction, false otherwise
     */
    private boolean canConnect(Tile[][] tiles, Direction direction) {
        Component neighbor = getNeighborComponent(tiles, direction);
        if (neighbor == null) {
            return true;
        }
        if (connectors.get(direction).matches(neighbor.connectors.get(direction.getOpposite()))) {
            connectors.get(direction).setExposed(false);
            return true;
        }
        connectors.get(direction).setExposed(true);
        return false;
    }

    /**
     * Gets the component in the tile adjacent to the one containing this component, along the specified {@code direction}.
     * @param tiles         the tiles matrix the component is inserted into
     * @param direction     the direction to check
     * @return              the neighboring component if present, otherwise null
     */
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

    /**
     * Checks whether this component is connected to {@code other}.
     * @param other         the other component
     * @return              true if they are neighbors and connected, false otherwise
     */
    public boolean isConnectedTo(Component other) {
        if (other == null) return false;
        return (row == other.getRow() - 1 && column.equals(other.getColumn()) && connectors.get(Direction.DOWN).isConnected(other.getConnectors().get(Direction.UP))) ||
                (row == other.getRow() + 1 && column.equals(other.getColumn()) && connectors.get(Direction.UP).isConnected(other.getConnectors().get(Direction.DOWN))) ||
                (column == other.getColumn() - 1 && row.equals(other.getRow()) && connectors.get(Direction.RIGHT).isConnected(other.getConnectors().get(Direction.LEFT))) ||
                (column == other.getColumn() + 1 && row.equals(other.getRow()) && connectors.get(Direction.LEFT).isConnected(other.getConnectors().get(Direction.RIGHT)));
    }

    /**
     * Visitor acceptance method.
     * @param visitor       the provided visitor
     * @return              true if the visitor can visit the specific component
     */
    public abstract boolean testType(ComponentVisitor visitor);
}
