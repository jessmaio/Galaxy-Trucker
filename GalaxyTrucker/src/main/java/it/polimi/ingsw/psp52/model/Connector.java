package it.polimi.ingsw.psp52.model;

public class Connector {
    private ConnectorType connectorType;
    private boolean exposed;

    public Connector(ConnectorType connectortype, boolean exposed) {
        this.connectorType = connectortype;
        this.exposed = exposed;
    }

    public ConnectorType getType() {
        return connectorType;
    }

    public boolean matches(Connector connector) {
            if (connector == null) return true;

            // Either the two connectors are of equal type or one of the two is universal and the other isn't a smooth side
            return (connectorType == connector.connectorType ||
                    (connectorType == ConnectorType.UNIVERSAL && connectorType != ConnectorType.NONE) ||
                    (connector.connectorType == ConnectorType.UNIVERSAL && connectorType != ConnectorType.NONE));
    }
}
