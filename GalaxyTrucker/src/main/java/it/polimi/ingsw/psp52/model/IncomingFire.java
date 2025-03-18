package it.polimi.ingsw.psp52.model;

public class IncomingFire extends Resource {
    private IncomingFireType incomingFireType;
    private Direction direction;
    private int file;

    public IncomingFire(IncomingFireType incomingFireType, Direction direction, int file) {
        super(incomingFireType.toString(), "");
        this.incomingFireType = incomingFireType;
        this.direction = direction;
        this.file = file;
    }

    private IncomingFire(IncomingFire other) {
        super(other.type, other.icon);
        this.incomingFireType = other.incomingFireType;
        this.direction = other.direction;
        this.file = other.file;
    }

    @Override
    public IncomingFire clone() {
        return new IncomingFire(this);
    }

    @Override
    public float count(Player player) {
        // Implementazione specifica per IncomingFire
        return 0; //TODO
    }

    @Override
    public void grant(Player player, int quantity) {
        // Implementazione specifica per IncomingFire
    }

    @Override
    public Resource revoke(Player player) {
        // Implementazione specifica per IncomingFire
        return null; //TODO
    }
}

