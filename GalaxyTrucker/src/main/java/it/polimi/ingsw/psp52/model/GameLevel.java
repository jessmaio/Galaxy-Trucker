package it.polimi.ingsw.psp52.model;

public enum GameLevel {
    FIRST_FLIGHT("First Flight"),
    ONE("Level I"),
    TWO("Level II");

    private final String label;

    GameLevel(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}