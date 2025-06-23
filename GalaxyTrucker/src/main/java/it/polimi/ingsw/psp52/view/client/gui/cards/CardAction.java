package it.polimi.ingsw.psp52.view.client.gui.cards;

import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.model.Player;

public interface CardAction {
    void execute(Game game, Player player);
    String getButtonLabel();
    String getIIButtonLabel();
}
