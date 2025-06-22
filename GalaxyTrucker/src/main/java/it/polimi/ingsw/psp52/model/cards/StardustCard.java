package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import it.polimi.ingsw.psp52.view.server.VirtualView;

public class StardustCard extends Card {
    public StardustCard(String icon, GameLevel level) {
        super("Stardust", icon, level);

        this.setCardActionBaseName("card/stardust/");
    }

    private StardustCard(StardustCard card) {
        super(card);

        this.setCardActionBaseName("card/stardust/");
    }

    @Override
    public Card copy() {
        return new StardustCard(this);
    }

    @Override
    public synchronized void discover(Game game) {
        super.discover(game);
        for (Player p : game.getActivePlayers()) {
            int flightDays = p.getSpaceship().countExposedConnectors();
            game.changePosition(p, -flightDays);
            p.setPlayerPhase(PlayerPhase.IDLE);
            registerAction(p, "continue", this::continueGame, Void.class, Void.class);
        }
        getGame().updateSerial();
    }

    @Override
    public void playerDisconnected(Player player) {
        // Nothing needed in this case: prevents auto skipping
    }

    private synchronized Message<Void> continueGame(VirtualView virtualView, Void body) {
        getGame().getController().nextGamePhase();
        return new Message<>(ServerMessageType.ACK, null);
    }
}
