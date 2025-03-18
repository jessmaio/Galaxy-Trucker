package it.polimi.ingsw.psp52.model;

public class FlightDay extends Resource {

    public FlightDay() {
        super("FlightDay", "");
    }

    private FlightDay(FlightDay other) {
        super(other.type, other.icon);
    }

    @Override
    public FlightDay clone() {
        return new FlightDay(this);
    }

    @Override
    public float count(Player player) {
        // Implementazione specifica per FlightDay
        return 0; // da correggere
    }

    @Override
    public void grant(Player player, int quantity) {
        // Implementazione specifica per FlightDay
    }

    @Override
    public Resource revoke(Player player) {
        // Implementazione specifica per FlightDay
        return this; //TODO
    }
}
