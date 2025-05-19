package it.polimi.ingsw.psp52.model;

public enum GameLevel {
    FIRST_FLIGHT("First Flight"),
    ONE("Level 1"),
    TWO("Level 2");

    private final String label;

    GameLevel(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}