package it.polimi.ingsw.psp52.gui.game.ShipBuild;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.cards.Card;
import it.polimi.ingsw.psp52.util.console.ConsoleUtils;
import it.polimi.ingsw.psp52.view.client.pages.tui.game.ShipBuildPage;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import it.polimi.ingsw.psp52.view.messages.dto.ComponentChoice;

import java.util.EnumMap;
import java.util.Timer;
import java.util.function.Consumer;

public class GuiShipBuildPage {

    public GuiShipBuildPage() {

    }

    public boolean takeComponent(int index) {
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(GamePhase.SHIP_BUILD.name() + "/components/take", index));
        return response.getType().equals(ServerMessageType.ACK.name());
    }

    public boolean returnComponent() {
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(GamePhase.SHIP_BUILD.name() + "/components/return", null));
        return response.getType().equals(ServerMessageType.ACK.name());
    }

    public boolean reserveComponent() {
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(GamePhase.SHIP_BUILD.name() + "/components/reserve", null));
        return response.getType().equals(ServerMessageType.ACK.name());
    }

    public boolean deReserveComponent(int index) {
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(GamePhase.SHIP_BUILD.name() + "/components/de-reserve", index));
        return response.getType().equals(ServerMessageType.ACK.name());
    }

    public boolean rotateComponent(Direction direction) {
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(GamePhase.SHIP_BUILD.name() + "/components/rotate", direction));
        return response.getType().equals(ServerMessageType.ACK.name());
    }

    public boolean placeComponent(int row, int col) {
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(GamePhase.SHIP_BUILD.name() + "/components/place", new ComponentChoice(row, col)));
        System.out.println(response.getType());
        System.out.println(response.getDescription());
        return response.getType().equals(ServerMessageType.ACK.name());
    }

    public boolean placeRocket() {
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(GamePhase.SHIP_BUILD.name() + "/board/place-rocket", null));
        return response.getType().equals(ServerMessageType.ACK.name());
    }

}
