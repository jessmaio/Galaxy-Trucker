package it.polimi.ingsw.psp52.model.components;

import java.io.Serializable;

public class Connector implements Serializable {
    private final ConnectorType type;
    private boolean exposed;

    public Connector(ConnectorType connectortype) {
        this.type = connectortype;
        this.exposed = true;
    }

    private Connector(Connector connector) {
        this.type = connector.type;
        this.exposed = true;
    }

    public Connector copy() {
        return new Connector(this);
    }

    public ConnectorType getType() {
        return type;
    }

    /**
     * Gets the exposed status of the connector.
     * @return              true if the connector is exposed and isn't of type {@link ConnectorType#NONE}
     */
    public boolean isExposed() {
        return exposed && type != ConnectorType.NONE;
    }

    public void setExposed(boolean exposed) {
        this.exposed = exposed && type != ConnectorType.NONE;
    }

    /**
     * Checks if this connector matches {@code other}.
     * @param other         the other connector that will be matched with the current one
     * @return              true if {@code other} is null or if the connectors match based on this formula: {@code type == other.getType() ||
     *                      (type == ConnectorType.UNIVERSAL && other.getType() != ConnectorType.NONE) ||
     *                      (other.getType() == ConnectorType.UNIVERSAL && type != ConnectorType.NONE)}
     */
    public boolean matches(Connector other) {
            if (other == null) return true;

            // Either the two connectors are of equal type or one of the two is universal and the other isn't a smooth side
            return type == other.getType() ||
                    (type == ConnectorType.UNIVERSAL && other.getType() != ConnectorType.NONE) ||
                    (other.getType() == ConnectorType.UNIVERSAL && type != ConnectorType.NONE);
    }

    /**
     * Checks if this connector is connected to {@code other}.
     * This method is different from {@link Connector#matches(Connector)}
     * because this method returns false if one of the connector is of type {@link ConnectorType#NONE}.
     * @param other         the other connector
     * @return              true if {@code other} is null or if both aren't of type {@link ConnectorType#NONE}
     *                      and {@link Connector#matches(Connector)} is true for these connectors
     */
    public boolean isConnected(Connector other) {
        if (other == null) return false;

        // Either the two connectors are of equal type or one of the two is universal and the other isn't a smooth side
        return type != ConnectorType.NONE && other.getType() != ConnectorType.NONE && matches(other);
    }
}
