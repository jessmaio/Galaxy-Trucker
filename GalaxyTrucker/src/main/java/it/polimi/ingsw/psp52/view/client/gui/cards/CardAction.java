package it.polimi.ingsw.psp52.view.client.gui.cards;

public interface CardAction {
    void execute();
    void executeII();
    void executeIII();

    String getButtonLabel();
    String getIIButtonLabel();
    String getIIIButtonLabel();

}
