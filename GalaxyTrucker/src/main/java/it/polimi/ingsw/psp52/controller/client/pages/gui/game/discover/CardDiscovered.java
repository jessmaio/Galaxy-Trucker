package it.polimi.ingsw.psp52.controller.client.pages.gui.game.discover;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.controller.client.pages.gui.game.GuiGamePage;
import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.model.GamePhase;


import java.util.HashMap;
import java.util.Map;

public class CardDiscovered extends GuiGamePage {

    public CardDiscovered() {
        gamePhase = GamePhase.CARD_DISCOVERED;
    }

    @Override
    public void setGame(Game game) {
        if (game == null) return;
        if (game.getPhase() != gamePhase) {
            Map<String, Object> params = new HashMap<>();
            params.put("game", game);
            ClientController.getInstance().getPagesManager().loadPage("game/" + game.getPhase().name().toLowerCase(), params);
        }
        else if (currentGameSerial < game.getSerial()) {
            this.game = game;
            this.player = findPlayer();
            this.currentGameSerial = game.getSerial();
        }
    }

}
