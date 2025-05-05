package it.polimi.ingsw.psp52.view.client.pages.tui.game;

import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.view.client.pages.tui.TUIPage;
import it.polimi.ingsw.psp52.view.messages.Message;

import java.util.Map;

public class AdventureIdlePage extends TUIPage {

    @Override
    public void renderSpecific(Map<String, Object> params) {
        if (params.containsKey("game")) {
            try {
                Game game = (Game) params.get("game");
                // updateGameStatus(game);
            }
            catch (ClassCastException e) {
                // Do nothing
            }
        }
    }

    @Override
    public void forwardMessage(Message<?> message) {

    }
}
