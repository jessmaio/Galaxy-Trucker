package it.polimi.ingsw.psp52.model;

public class Credit extends Resource {

    public Credit(){
        super("Credit", "");
    }

    private Credit(Credit other) {
        super(other.type, other.icon);
    }

    @Override
    public Credit clone() {
        return new Credit(this);
    }

    @Override
    public float count(Player player) {
        // Implementazione specifica per Credit
        return 0; // TODO
    }

    @Override
    public void grant(Player playe, int quantity) {
        // Implementazione specifica per Credit
    }

    @Override
    public Resource revoke(Player player) {
        // Implementazione specifica per Credit
        return this; // TODO
    }
}

