package it.polimi.ingsw.psp52.controller.client.pages.gui.game;

import it.polimi.ingsw.psp52.controller.client.pages.gui.GuiAccessPage;
import it.polimi.ingsw.psp52.model.GamePhase;

public class GuiEndOfGamePage extends GuiGamePage {

    public GuiEndOfGamePage() {
        gamePhase = GamePhase.END_OF_GAME;
    }

    public void exit() {
        new GuiAccessPage().play();
    }

}
