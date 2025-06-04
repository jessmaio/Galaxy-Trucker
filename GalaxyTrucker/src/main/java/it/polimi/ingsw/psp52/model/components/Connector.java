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

    public boolean isExposed() {
        return exposed && type != ConnectorType.NONE;
    }

    public void setExposed(boolean exposed) {
        this.exposed = exposed && type != ConnectorType.NONE;
    }

    public boolean matches(Connector other) {
            if (other == null) return true;

            // Either the two connectors are of equal type or one of the two is universal and the other isn't a smooth side
            return type == other.getType() ||
                    (type == ConnectorType.UNIVERSAL && other.getType() != ConnectorType.NONE) ||
                    (other.getType() == ConnectorType.UNIVERSAL && type != ConnectorType.NONE);
    }

    public boolean isConnected(Connector other) {
        if (other == null) return false;

        // Either the two connectors are of equal type or one of the two is universal and the other isn't a smooth side
        return type != ConnectorType.NONE && other.getType() != ConnectorType.NONE && matches(other);
    }
}
