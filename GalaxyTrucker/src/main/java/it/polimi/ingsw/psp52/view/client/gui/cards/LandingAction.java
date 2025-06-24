package it.polimi.ingsw.psp52.view.client.gui.cards;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.model.cards.Card;
import it.polimi.ingsw.psp52.model.cards.PlanetsCard;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;

public class LandingAction extends DefaultActionCard{
    private final int planetCount;
    private int selectedPlanet = 0;

    public LandingAction(Card card){
        super(card);
        this.planetCount = ((PlanetsCard) card).getPlanets().size();
    }

    @Override
    public void execute(){
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(card.getCardActionBaseName() + "land", selectedPlanet)
        );
        if (!response.getType().equals(ServerMessageType.ACK.name())) {
            throw new IllegalStateException("Error: " + response.getDescription());
        }
    }

    @Override
    public void executeII(){
        int skipLand = -1;
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                new Message<>(card.getCardActionBaseName() + "land", skipLand)
        );
        if (!response.getType().equals(ServerMessageType.ACK.name())) {
            throw new IllegalStateException("Error: " + response.getDescription());
        }
    }

    @Override
    public String getButtonLabel() {
        return "LAND";
    }

    @Override
    public String getIIButtonLabel() {
        return "PASS";
    }

}
