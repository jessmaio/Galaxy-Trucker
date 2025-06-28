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

    /**
     * Performs actions in {@link Card#discover(Game)}.
     * Then calculates and applies the flight days penalty for each player and registers the handler to continue the game.
     * @param game              current game where this card is played
     * @see Card#discover(Game)
     */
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

    /**
     * Overrides {@link Card#playerDisconnected(Player)} by preventing the default action to be called.
     * No need to autoplay since other connected players can continue the game themselves.
     * @param player            the player that has disconnected
     * @see Card#playerDisconnected(Player)
     */
    @Override
    public void playerDisconnected(Player player) {
        // Nothing needed in this case: prevents auto skipping
    }

    /**
     * Continues the game passing to the next game phase.
     * @param virtualView   virtual view of the caller
     * @param body          needs to be null
     * @return              a message with type {@link ServerMessageType#ACK}
     */
    private synchronized Message<Void> continueGame(VirtualView virtualView, Void body) {
        getGame().getController().nextGamePhase();
        return new Message<>(ServerMessageType.ACK, null);
    }
}
