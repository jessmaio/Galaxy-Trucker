package it.polimi.ingsw.psp52.model;

public class Connector extends Resource {
    private ConnectorType connectorType;
    private boolean exposed;

    public Connector(ConnectorType connectortype, boolean exposed) {
        super("Connector", "");
        this.connectorType = connectortype;
        this.exposed = exposed;
    }

    private Connector(Connector other) {
        super(other.type, other.icon);
        this.connectorType = other.connectorType;
        this.exposed = other.exposed;
    }

    @Override
    public Connector clone() {
        return new Connector(this);
    }

    @Override
    public float count(Player player) {
        // Implementazione specifica per Connector
        return 0; // TODO
    }

    @Override
    public void grant(Player player, int quantity) {
        // Implementazione specifica per Connector
    }

    @Override
    public Resource revoke(Player player) {
        // Implementazione specifica per Connector
        return null; // TODO
    }

    public boolean matches(Connector connector) {
            if (connector == null) return true;

            // Either the two connectors are of equal type or one of the two is universal and the other isn't a smooth side
            return (connectorType == connector.connectorType ||
                    (connectorType == ConnectorType.UNIVERSAL && connectorType != ConnectorType.NONE) ||
                    (connector.connectorType == ConnectorType.UNIVERSAL && connectorType != ConnectorType.NONE));
    }
}
