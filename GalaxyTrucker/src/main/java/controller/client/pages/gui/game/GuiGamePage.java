package controller.client.pages.gui.game;

import controller.client.ClientController;
import model.Game;
import model.GamePhase;
import model.Player;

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
        if (game == null) return;
        if (game.getPhase() != gamePhase) {
            Map<String, Object> params = new HashMap<>();
            params.put("game", game);
            ClientController.getInstance().getPagesManager().loadPage( game.getPhase().name().toLowerCase(), params);
        }
        else if (currentGameSerial < game.getSerial()) {
            this.game = game;
            this.player = findPlayer();
            this.currentGameSerial = game.getSerial();
        }
    }

    protected Player findPlayer() {
        return getGame().getPlayers()
                .stream()
                .filter(p -> p.getUser().equals(ClientController.getInstance().getUser()))
                .findFirst()
                .orElse(null);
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
