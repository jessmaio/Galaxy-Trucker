package it.polimi.ingsw.psp52.view.client.gui.cards;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.model.cards.Card;
import it.polimi.ingsw.psp52.model.cards.PlanetsCard;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;

public class LandingAction extends DefaultAction{
    private final int planetCount;
    private int selectedPlanet;

    public LandingAction(Card card){
        super(card);
        this.planetCount = ((PlanetsCard) card).getPlanets().size();
    }

    public void setSelectedPlanet(int selectedPlanet) {
        this.selectedPlanet = selectedPlanet;
    }

    public int getPlanetCount() {
        return planetCount;
    }

    @Override
    public void execute(){
        if (selectedPlanet > -1 && selectedPlanet < planetCount) {
            Message<?> response = ClientController.getInstance().getClientView().sendMessage(
                    new Message<>(card.getCardActionBaseName() + "land", selectedPlanet)
            );
            if (!response.getType().equals(ServerMessageType.ACK.name())) {
                throw new IllegalStateException("Error: " + response.getDescription());
            }
        } else {
            throw new IllegalStateException("Invalid planet selection: " + selectedPlanet);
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
