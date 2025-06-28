package it.polimi.ingsw.psp52.controller.client.pages.gui.game.shipbuild;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.controller.client.ClientPlayerController;
import it.polimi.ingsw.psp52.controller.client.pages.gui.game.GuiGamePage;
import it.polimi.ingsw.psp52.controller.strategies.ResourceTransactionsStrategy;
import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.model.GamePhase;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.dto.ResourcePlacement;
import it.polimi.ingsw.psp52.view.messages.dto.ResourceTransaction;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GuiShipLoadPage extends GuiGamePage {

    private final List<ResourceTransaction> transactions = new ArrayList<>();

    public GuiShipLoadPage() {
        gamePhase = GamePhase.SHIP_LOAD;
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
            this.player = findPlayer();
            this.currentGameSerial = game.getSerial();
            new ClientPlayerController(this.player);
            this.player.getController().storeResources(transactions);
        }
    }

    public String loadResource(int index, int row, int col, int slot){
        ResourceTransaction newTransaction = new ResourceTransaction(ResourcePlacement.GRANTED_BUFFER, ResourcePlacement.COMPONENT,
                index, row, col, slot);
        if (player.getController().storeResources(List.of(newTransaction))) {
            transactions.add(newTransaction);
            setGame(game);
            return null;
        }
        else{
            return "Transaction failed";
        }
    }

    public String unloadResourceToGranted(int row, int col, int slot){
        ResourceTransaction newTransaction = new ResourceTransaction(ResourcePlacement.COMPONENT, ResourcePlacement.GRANTED_BUFFER,
                0, row, col, slot);
        if (player.getController().storeResources(List.of(newTransaction))) {
            transactions.add(newTransaction);
            setGame(game);
            return null;
        }
        else{
            return "Transaction failed";
        }
    }

    public String revokeResource(int row, int col, int slot){
        ResourceTransaction newTransaction = new ResourceTransaction(ResourcePlacement.COMPONENT, ResourcePlacement.REVOKED_BUFFER,
                0, row, col, slot);
        if (player.getController().storeResources(List.of(newTransaction))) {
            transactions.add(newTransaction);
            setGame(game);
            return null;
        }
        else{
            return "Transaction failed";
        }
    }

    public String moveResource(int rowFrom, int colFrom, int slotFrom, int rowTo, int colTo, int slotTo){
        List<ResourceTransaction> newTransactions = new ArrayList<>();
        newTransactions.add(new ResourceTransaction(ResourcePlacement.COMPONENT, ResourcePlacement.GRANTED_BUFFER, 0, rowFrom, colFrom, slotFrom));
        newTransactions.add(new ResourceTransaction(ResourcePlacement.GRANTED_BUFFER, ResourcePlacement.COMPONENT, getPlayer().getGrantedResources().size(), rowTo, colTo, slotTo));
        if (player.getController().storeResources(newTransactions)) {
            transactions.addAll(newTransactions);
            setGame(game);
            return null;
        }
        else{
            return "Transaction failed";
        }
    }

    public String autoloadResources() {
        List<ResourceTransaction> newTransactions = Arrays.stream((new ResourceTransactionsStrategy()).getDefault(player)).toList();
        if (player.getController().storeResources(newTransactions)) {
            transactions.addAll(newTransactions);
            setGame(game);
            return null;
        }
        else {
            return "Transactions failed";
        }
    }

    public String commit(){
        ResourceTransaction[] resourceTransactions = transactions.toArray(ResourceTransaction[]::new);
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(gamePhase.name() + "/spaceship/load", resourceTransactions));
        return response.getDescription();
    }
}
