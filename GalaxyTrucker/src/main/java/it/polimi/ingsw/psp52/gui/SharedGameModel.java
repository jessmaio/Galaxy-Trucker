package it.polimi.ingsw.psp52.gui;

public class SharedGameModel {
    private static final GameModel instance = new GameModel();
    public static GameModel getInstance() {
        return instance;
    }
}
