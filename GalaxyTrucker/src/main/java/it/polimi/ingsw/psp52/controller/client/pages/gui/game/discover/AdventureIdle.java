package it.polimi.ingsw.psp52.controller.client.pages.gui.game.discover;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.controller.client.ClientPlayerController;
import it.polimi.ingsw.psp52.controller.client.pages.gui.GuiAccessPage;
import it.polimi.ingsw.psp52.controller.client.pages.gui.game.GuiGamePage;
import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.model.GamePhase;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;

import java.util.HashMap;
import java.util.Map;

public class AdventureIdle extends GuiGamePage {

    public AdventureIdle() {
        gamePhase = GamePhase.ADVENTURE_IDLE;
    }

    public void abandon(){
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(gamePhase.name() + "/abandon", null)
        );
        if (response.getType().equals(ServerMessageType.ACK.name())){
            new GuiAccessPage().play();
        } else {
            throw new IllegalStateException("Failed to abandon the trip: " + response.getDescription());
        }
    }

    public void draw() {
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(gamePhase.name() + "/draw-card", null)
        );
        if (!response.getType().equals(ServerMessageType.ACK.name())) {
            throw new IllegalStateException("Failed to draw a card: " + response.getDescription());
        }
    }

    @Override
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
            new ClientPlayerController(this.player);
        }
    }
}
