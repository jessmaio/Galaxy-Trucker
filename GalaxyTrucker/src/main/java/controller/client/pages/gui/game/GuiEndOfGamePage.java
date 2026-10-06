package controller.client.pages.gui.game;

import controller.client.pages.gui.GuiAccessPage;
import model.GamePhase;

public class GuiEndOfGamePage extends GuiGamePage {

    public GuiEndOfGamePage() {
        gamePhase = GamePhase.END_OF_GAME;
    }

    public void exit() {
        new GuiAccessPage().play();
    }

}
