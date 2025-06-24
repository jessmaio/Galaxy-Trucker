package it.polimi.ingsw.psp52.controller.client.pages.gui.game;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.controller.client.ClientPlayerController;
import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.model.GamePhase;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.dto.ResourcePlacement;
import it.polimi.ingsw.psp52.view.messages.dto.ResourceTransaction;

import java.util.ArrayList;
import java.util.List;

public class GuiResourcesTransaction {
    private final List<ResourceTransaction> transactions = new ArrayList<>();
    private final ClientPlayerController playerController;
    private final GamePhase phase;
    private Game game;

    public GuiResourcesTransaction(ClientPlayerController playerController, Game game, GamePhase phase) {
        this.playerController = playerController;
        this.game = game;
        this.phase = phase;
    }

    public void setGame(Game game) {
        this.game = game;
        if (game != null) {
            playerController.storeResources(transactions);
        } else {
            transactions.clear();
        }
    }

    public void loadResource(int index, int row, int col, int slot){
        ResourceTransaction newTransaction = new ResourceTransaction(ResourcePlacement.GRANTED_BUFFER, ResourcePlacement.COMPONENT,
                index, row, col, slot);
        if (playerController.storeResources(List.of(newTransaction))) {
            transactions.add(newTransaction);
            setGame(game);
        }

    }

    public void unloadResourceToGranted(int row, int col, int slot){
        ResourceTransaction newTransaction = new ResourceTransaction(ResourcePlacement.COMPONENT, ResourcePlacement.GRANTED_BUFFER,
                0, row, col, slot);
        if (playerController.storeResources(List.of(newTransaction))) {
            transactions.add(newTransaction);
            setGame(game);
        }
    }

    public void revokeResource(int row, int col, int slot){
        ResourceTransaction newTransaction = new ResourceTransaction(ResourcePlacement.COMPONENT, ResourcePlacement.REVOKED_BUFFER,
                0, row, col, slot);
        if (playerController.storeResources(List.of(newTransaction))) {
            transactions.add(newTransaction);
            setGame(game);
        }

    }

    public void moveResource(int rowFrom, int colFrom, int slotFrom, int rowTo, int colTo, int slotTo){
        List<ResourceTransaction> newTransactions = new ArrayList<>();
        newTransactions.add(new ResourceTransaction(ResourcePlacement.COMPONENT, ResourcePlacement.GRANTED_BUFFER, 0, rowFrom, colFrom, slotFrom));
        newTransactions.add(new ResourceTransaction(ResourcePlacement.GRANTED_BUFFER, ResourcePlacement.COMPONENT, playerController.getPlayer().getGrantedResources().size(), rowTo, colTo, slotTo));
        if (playerController.storeResources(newTransactions)) {
            transactions.addAll(newTransactions);
            setGame(game);
        }
    }

    public void commit(){
        ResourceTransaction[] resourceTransactions = transactions.toArray(ResourceTransaction[]::new);
        Message<?> response;
        if (game == null) return;
        if (game.getPhase() == GamePhase.SHIP_LOAD) {
            response = ClientController.getInstance().getClientView().sendMessage(
                    new Message<>(phase.name() + "/spaceship/load", resourceTransactions));
        } else if (game.getPhase() == GamePhase.CARD_DISCOVERED) {
            response = ClientController.getInstance().getClientView().sendMessage(
                    new Message<>(phase.name() + "resources-transaction", resourceTransactions));
        } else throw new AssertionError();
        if (!response.getType().equals("ACK")) {
            throw new IllegalStateException("Error: " + response.getDescription());
        }
    }

}
