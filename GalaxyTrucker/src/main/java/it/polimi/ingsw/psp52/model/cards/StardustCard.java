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
    public void discover(Game game) {
        super.discover(game);
        for (int i = game.getActivePlayers().size() - 1; i >= 0; i--) {
            Player p = game.getActivePlayers().get(i);
            int flightDays = p.getController().countExposedConnectors();
            game.changePosition(p, -flightDays);
        }

        for (Player p : getGame().getActivePlayers()) {
            p.setPlayerPhase(PlayerPhase.IDLE);
            registerAction(p, "continue", this::continueGame, Void.class, Void.class);
        }
        getGame().updateSerial();
    }

    private Message<Void> continueGame(VirtualView virtualView, Void body) {
        getGame().getController().nextGamePhase();
        return new Message<>(ServerMessageType.ACK, null);
    }
}
