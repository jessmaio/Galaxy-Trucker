package it.polimi.ingsw.psp52.model;

public class EnginePower extends Resource {

    public EnginePower() {
        super("EnginePower", "");
    }

    private EnginePower(EnginePower other) {
        super(other.type, other.icon);
    }

    @Override
    public EnginePower clone() {
        return new EnginePower(this);
    }

    @Override
    public float count(Player player) {
        // Implementazione specifica per EnginePower
        return 0; //TODO
    }

    @Override
    public void grant(Player player, int quantity) {
        // Implementazione specifica per EnginePower
    }

    @Override
    public Resource revoke(Player player) {
        // Implementazione specifica per EnginePower
        return this; //TODO
    }
}
