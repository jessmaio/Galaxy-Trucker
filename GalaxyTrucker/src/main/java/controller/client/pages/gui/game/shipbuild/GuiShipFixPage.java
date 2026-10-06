package controller.client.pages.gui.game.shipbuild;

import controller.client.ClientController;
import controller.client.pages.gui.game.GuiGamePage;
import model.Game;
import model.GamePhase;
import view.messages.Message;
import view.messages.dto.ComponentChoice;

import java.util.HashMap;
import java.util.Map;

public class GuiShipFixPage extends GuiGamePage {

    public GuiShipFixPage() {
        gamePhase = GamePhase.SHIP_FIX;
    }

    public void setForcedGame(Game game) {
        Map<String, Object> params = new HashMap<>();
        params.put("game", game);
        ClientController.getInstance().getPagesManager().loadPage( game.getPhase().name().toLowerCase(), params);
    }

    public String chooseSpaceship(int spaceshipPieceIndex) {
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(gamePhase.name() + "/spaceship/choose", spaceshipPieceIndex));
        return response.getDescription();
    }

    public String placeRocket() {
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(gamePhase.name() + "/board/place-rocket", null));
        return response.getDescription();
    }

    public String discardComponent(int row, int col) {
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(gamePhase.name() + "/components/discard", new ComponentChoice(row, col)));
        return response.getDescription();
    }
}
