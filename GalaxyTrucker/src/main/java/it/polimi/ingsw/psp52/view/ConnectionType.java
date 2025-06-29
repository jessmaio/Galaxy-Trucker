package it.polimi.ingsw.psp52.view;

public enum ConnectionType {
    RMI,
    TCP;

    public static ConnectionType fromString(String type) {
        return switch (type) {
            case "rmi", "RMI" -> RMI;
            case "tcp", "TCP", "socket", "Socket" -> TCP;
            default -> null;
        };
    }
}
