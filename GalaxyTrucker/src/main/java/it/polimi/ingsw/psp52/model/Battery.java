package it.polimi.ingsw.psp52.model;

public class Battery extends Resource {

    public Battery() {
        super("Battery", ""); // Chiama il costruttore della classe padre
    }

    private Battery(Battery other) {
        super(other.type, other.icon);
    }

    @Override
    public Battery clone()  {
        return new Battery(this);
    }

    @Override
    public float count(Player player) {
        // Implementazione specifica per Battery
        return 0; //TODO
    }

    @Override
    public void grant(Player player, int quantity) {
        // Implementazione specifica per Battery
    }

    @Override
    public Resource revoke(Player player) {
        // Implementazione specifica per Battery
        return null; // TODO
    }
}

