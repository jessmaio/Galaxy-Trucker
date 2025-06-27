package it.polimi.ingsw.psp52.controller.client.pages.gui.game.discover;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.controller.client.ClientPlayerController;
import it.polimi.ingsw.psp52.controller.client.pages.gui.game.GuiGamePage;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.CannonVisitor;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.EngineVisitor;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.ShieldVisitor;
import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.model.GamePhase;
import it.polimi.ingsw.psp52.model.components.Cannon;
import it.polimi.ingsw.psp52.model.components.Component;
import it.polimi.ingsw.psp52.model.components.Engine;
import it.polimi.ingsw.psp52.model.components.Shield;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.dto.ComponentChoice;
import it.polimi.ingsw.psp52.view.messages.dto.ResourcePlacement;
import it.polimi.ingsw.psp52.view.messages.dto.ResourceTransaction;

import java.util.*;

public class CardDiscovered extends GuiGamePage {

    private final List<ResourceTransaction> transactions = new ArrayList<>();

    private final Set<ComponentChoice> componentChoices = new HashSet<>();

    public CardDiscovered() {
        gamePhase = GamePhase.CARD_DISCOVERED;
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
/*
    public String commit(){
        ResourceTransaction[] resourceTransactions = transactions.toArray(ResourceTransaction[]::new);
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(gamePhase.name() + "/spaceship/load", resourceTransactions));
        return response.getDescription();
    }
*/
    public List<ResourceTransaction> getTransactions() {
        return transactions;
    }

    private boolean validateChoice(ComponentChoice choice, boolean activate) {
        Component component;
        component = player.getSpaceship()
                .getTiles()[choice.row()][choice.col()].getComponent();
        if (component == null) {
            return false;
        }
        if (new CannonVisitor().visit(component)) {
            ((Cannon) component).setActive(activate);
        }
        else if (new EngineVisitor().visit(component)) {
            ((Engine) component).setActive(activate);
        }
        else if (new ShieldVisitor().visit(component)) {
            ((Shield) component).setActive(activate);
        }
        else {
            return false;
        }
        return true;
    }

    public void activateComponent(int row, int col) {
        ComponentChoice choice = new ComponentChoice(row, col);
        if (validateChoice(choice, true)) {
            componentChoices.add(choice);
            setGame(game);
        }
    }

    public void deactivateComponent(int row, int col) {
        ComponentChoice choice = new ComponentChoice(row, col);
        if (validateChoice(choice, false)) {
            componentChoices.remove(choice);
            setGame(game);
        }
    }

    public Set<ComponentChoice> getComponentChoices() {
        return componentChoices;
    }

    private void confirmActivation() {
        ComponentChoice[] componentChoices;
        componentChoices = this.componentChoices.toArray(ComponentChoice[]::new);
        this.componentChoices.clear();
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(getGame().getDiscoveredCard().getCardActionBaseName() + "activate-components", componentChoices));
    }
}
