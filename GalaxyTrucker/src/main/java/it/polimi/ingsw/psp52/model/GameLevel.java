package it.polimi.ingsw.psp52.model;

public enum GameLevel {
    FIRST_FLIGHT("FIRST FLIGHT"),
    ONE("LEVEL 1"),
    TWO("LEVEL 2");

    private final String label;

    GameLevel(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}