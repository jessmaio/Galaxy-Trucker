package it.polimi.ingsw.psp52.model;

public class Crew extends Resource {
    private String crewType;
    private int housingSpace;

    public Crew(String crewType, int housingSpace) {
        super("crew", "");
        this.crewType = crewType;
        this.housingSpace = housingSpace;
    }

    private Crew(Crew other) {
        super(other.type, other.icon);
        this.crewType = other.crewType;
        this.housingSpace = other.housingSpace;
    }

    @Override
    public Crew clone() {
        return new Crew(this);
    }

    @Override
    public float count(Player player) {
        // Implementazione specifica per Crew
        return 0; // TODO
    }

    @Override
    public void grant(Player player, int quantity) {
        // Implementazione specifica per Crew
    }

    @Override
    public Resource revoke(Player player) {
        // Implementazione specifica per Crew
        return this;//TODO
    }
}

