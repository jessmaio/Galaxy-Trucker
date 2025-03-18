package it.polimi.ingsw.psp52.model;

public class Firepower extends Resource {

    public Firepower() {
        super("FirePower", "");
    }

    private Firepower(Firepower other) {
        super(other.type, other.icon);
    }
    @Override
    public Firepower clone() {
        return new Firepower(this);
    }

    @Override
    public float count(Player player) {
        // Implementazione specifica per Firepower
        return 0; // TODO
    }

    @Override
    public void grant(Player player, int quantity) {
        // Implementazione specifica per Firepower
    }

    @Override
    public Resource revoke(Player player) {
        // Implementazione specifica per Firepower
        return null; //TODO
    }
}
