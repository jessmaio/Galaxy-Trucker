package controller.client.pages.gui.game.discover;

import controller.client.ClientController;
import controller.client.pages.gui.GuiAccessPage;
import controller.client.pages.gui.game.GuiGamePage;
import model.GamePhase;
import view.messages.Message;
import view.messages.ServerMessageType;

public class AdventureIdle extends GuiGamePage {
    public AdventureIdle() {
        gamePhase = GamePhase.ADVENTURE_IDLE;
    }

    public void abandon(){
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(gamePhase.name() + "/abandon", null)
        );
        if (!response.getType().equals(ServerMessageType.ACK.name())){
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

}
