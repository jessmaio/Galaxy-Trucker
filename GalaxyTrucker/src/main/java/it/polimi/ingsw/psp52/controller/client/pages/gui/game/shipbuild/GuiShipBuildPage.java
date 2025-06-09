package it.polimi.ingsw.psp52.controller.client.pages.gui.game.shipbuild;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import it.polimi.ingsw.psp52.view.messages.dto.ComponentChoice;

import java.util.HashMap;
import java.util.Map;

public class GuiShipBuildPage {
    private static final GamePhase gamePhase = GamePhase.SHIP_BUILD;

    private Game game;

    private Player player;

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

    public String takeComponent(int index) {
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(gamePhase.name() + "/components/take", index));
        return response.getDescription();
    }

    public String returnComponent() {
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(gamePhase.name() + "/components/return", null));
        return response.getDescription();
    }

    public String reserveComponent() {
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(gamePhase.name() + "/components/reserve", null));
        return response.getDescription();
    }

    public String deReserveComponent(int index) {
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(gamePhase.name() + "/components/de-reserve", index));
        return response.getDescription();
    }

    public String rotateComponent(Direction direction) {
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(gamePhase.name() + "/components/rotate", direction));
        return response.getDescription();
    }

    public String placeComponent(int row, int col) {
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(gamePhase.name() + "/components/place", new ComponentChoice(row, col)));
        return response.getDescription();
    }

    public String placeRocket() {
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(gamePhase.name() + "/board/place-rocket", null));
        return response.getDescription();
    }

    public String rotateHourglass() {
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(gamePhase.name() + "/hourglass/rotate", null)
        );
        return response.getDescription();
    }
}
