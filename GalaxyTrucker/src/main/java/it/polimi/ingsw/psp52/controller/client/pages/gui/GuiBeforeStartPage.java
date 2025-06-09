package it.polimi.ingsw.psp52.controller.client.pages.gui;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.model.GamePhase;
import it.polimi.ingsw.psp52.model.Player;
import it.polimi.ingsw.psp52.model.User;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.HashMap;
import java.util.Map;

public class GuiBeforeStartPage {
    private static final GamePhase gamePhase = GamePhase.BEFORE_START;

    private Game game;

    private Player player;

    private User host;

    private long currentGameSerial;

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
            this.host = game.getActivePlayers().getFirst().getUser();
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

    public User getHost() {
        return host;
    }

    public boolean isHost() {
        return host.equals(ClientController.getInstance().getUser());
    }

    public boolean needsUpdate(long currentGameSerial) {
        return this.currentGameSerial < currentGameSerial;
    }

    public String exit(){
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(gamePhase.name() + "/exit", null));
        if (!response.getType().equals(ServerMessageType.ACK.name())) {
            return response.getDescription();
        }
        // Now the server is in PLAY PAGE, not present in GUI, so skip it to Lobby
        ClientController.getInstance().getClientView().sendMessage(
                new Message<>("play", null));
        return null;
    }

    public String startAdventure() {
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(gamePhase.name() + "/start", null));
        return response.getDescription();
    }
}