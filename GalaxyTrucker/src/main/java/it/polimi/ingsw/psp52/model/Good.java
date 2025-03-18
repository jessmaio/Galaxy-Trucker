package it.polimi.ingsw.psp52.model;

public class Good extends Resource {
    private GoodType goodType;

    public Good(GoodType goodType) {
        super(goodType.toString(), "");
        this.goodType = goodType;
    }

    private Good(Good other) {
        super(other.type, other.icon);
        this.goodType = other.goodType;
    }

    @Override
    public Good clone() {
        return new Good(this);
    }

    @Override
    public float count(Player player) {
        // Implementazione specifica per Good
        return 0; // da correggere
    }

    @Override
    public void grant(Player player, int quantity) {
        // Implementazione specifica per Good
    }

    @Override
    public Resource revoke(Player player) {
        // Implementazione specifica per Good
        return this; //TODO
    }
}
