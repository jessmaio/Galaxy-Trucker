package it.polimi.ingsw.psp52.controller.client.pages.gui.game.shipbuild;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.model.GamePhase;
import it.polimi.ingsw.psp52.model.Player;

import java.util.HashMap;
import java.util.Map;

public abstract class GuiGamePage {

    protected static GamePhase gamePhase;

    protected Game game;

    protected Player player;

    protected long currentGameSerial;

    public Game getGame() {
        return game;
    }

    public void setGame(Game game) {
        if (game.getPhase() != gamePhase) {
            Map<String, Object> params = new HashMap<>();
            params.put("game", game);
            ClientController.getInstance().getPagesManager().loadPage("game/" + game.getPhase().name().toLowerCase(), params);
        }
        else if (currentGameSerial < game.getSerial()) {
            this.game = game;
            this.player = game.getActivePlayers().stream().filter(p -> p.getUser()
                            .equals(ClientController.getInstance().getUser()))
                    .toList().getFirst();
            this.currentGameSerial = game.getSerial();
        }
    }

    public Player getPlayer() {
        return player;
    }

    public long getCurrentGameSerial() {
        return currentGameSerial;
    }

    public void setCurrentGameSerial(long currentGameSerial) {
        this.currentGameSerial = currentGameSerial;
    }

    public boolean needsUpdate(long currentGameSerial) {
        return this.currentGameSerial < currentGameSerial;
    }
}
