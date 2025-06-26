package it.polimi.ingsw.psp52.controller.client.pages.gui.game.shipbuild;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.controller.client.pages.gui.game.GuiGamePage;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.dto.ComponentChoice;

public class GuiShipBuildPage extends GuiGamePage {

    public GuiShipBuildPage() {
        gamePhase = GamePhase.SHIP_BUILD;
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
                new Message<>(gamePhase.name() + "/hourglass/rotate", null));
        return response.getDescription();
    }

    public String fastship(){
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(gamePhase.name() + "/board/fastship", null));
        return response.getDescription();
    }
}
