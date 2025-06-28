package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.model.GameLevel;
import it.polimi.ingsw.psp52.model.Player;
import it.polimi.ingsw.psp52.model.PlayerPhase;
import it.polimi.ingsw.psp52.model.components.Cabin;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import it.polimi.ingsw.psp52.view.server.VirtualView;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class EpidemicCard extends Card {
    public EpidemicCard(String icon, GameLevel level) {
        super("Epidemic", icon, level);

        this.setCardActionBaseName("card/epidemic/");
    }

    private EpidemicCard(EpidemicCard card) {
        super(card);

        this.setCardActionBaseName("card/epidemic/");
    }

    @Override
    public Card copy() {
        return new EpidemicCard(this);
    }

    /**
     * Performs actions in {@link Card#discover(Game)}.
     * Then calculates and applies the crew penalty for each player and registers the handler to continue the game.
     * Using a resource transaction handler is not needed since there's no choice in what crew is removed.
     * @param game              current game where this card is played
     * @see Card#discover(Game)
     */
    @Override
    public synchronized void discover(Game game) {
        super.discover(game);
        for (Player p : getGame().getActivePlayers()) {
            List<Cabin> cabins = p.getSpaceship().getCabins();
            Set<Cabin> toRemove = new HashSet<>(); // cabin che devono perdere crew

            while (!cabins.isEmpty()) {
                Cabin c1 = cabins.getFirst();
                if (!c1.getCrew().isEmpty()) {
                    for (Cabin c2 : cabins) {
                        if (!c2.getCrew().isEmpty() && c1.isConnectedTo(c2)) {
                            // NON rimuovere subito
                            // Segna che entrambi devono perdere un crew
                            toRemove.add(c1);
                            toRemove.add(c2);
                        }
                    }
                }
                cabins.remove(c1);
            }

            // Ora, dopo aver deciso chi deve perdere crew, rimuovi
            for (Cabin cabin : toRemove) {
                if (!cabin.getCrew().isEmpty()) {
                    cabin.removeCrew(cabin.getCrew().size() - 1);
                }
            }
        }

        for (Player p : getGame().getActivePlayers()) {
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
