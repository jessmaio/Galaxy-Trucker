package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.controller.spaceshipvisitors.ComponentVisitor;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.EngineVisitor;
import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.model.GameLevel;
import it.polimi.ingsw.psp52.model.Player;
import it.polimi.ingsw.psp52.model.PlayerPhase;
import it.polimi.ingsw.psp52.model.components.*;
import it.polimi.ingsw.psp52.model.resources.*;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import it.polimi.ingsw.psp52.view.messages.dto.ComponentChoice;
import it.polimi.ingsw.psp52.view.messages.dto.ResourceTransaction;
import it.polimi.ingsw.psp52.view.server.VirtualView;
import it.polimi.ingsw.psp52.view.messages.Message;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class OpenSpaceCard extends Card {
    private transient final List<Engine> enginesToActivate = new ArrayList<>();

    public OpenSpaceCard(String icon, GameLevel level) {
        super("Open Space", icon, level);
        this.setCardActionBaseName("card/open-space/");
    }

    private OpenSpaceCard(OpenSpaceCard card) {
        super(card);
        this.enginesToActivate.addAll(card.enginesToActivate);
        this.setCardActionBaseName("card/open-space/");
    }

    @Override
    public Card copy() {
        return new OpenSpaceCard(this);
    }

    @Override
    public synchronized void discover(Game game) {
        super.discover(game);
        newTurnStart();
    }

    /**
     * Starts a new turn for the current player registering the handler for the engines' activation.
     * If there are no more players, goes to the next game phase.
     */
    private synchronized void newTurnStart() {
        enginesToActivate.clear();
        for (Player p : getGame().getActivePlayers()) {
            p.setPlayerPhase(PlayerPhase.WAITING);
        }
        if (getGame().getTurn().isEmpty()) {
            getGame().getController().nextGamePhase();
            return;
        }
        Player p = getGame().getTurn().getFirst();
        p.setPlayerPhase(PlayerPhase.ACTIVATING);
        registerAction(p, "activate-components", this::activateEngines, ComponentChoice[].class, Void.class);
        if (!p.isConnected()) {
            actionAutoplay(p);
        }
        getGame().updateSerial();
    }

    /**
     * Handles the client's decision to activate engines.
     * If the activations are valid and the player has enough batteries, registers the handler for the batteries' transaction.
     * If the player doesn't need to remove batteries,
     * applies directly {@link OpenSpaceCard#resourcesTransaction(VirtualView, ResourceTransaction[])}.
     * @param virtualView       virtual view of the caller
     * @param enginesChosen     the client's choices
     * @return                  a message with type {@link ServerMessageType#ACK} if the activations were successful,
     *                          otherwise a message with type {@link ServerMessageType#ERROR} and description of the issue
     */
    private synchronized Message<Void> activateEngines(VirtualView virtualView, ComponentChoice[] enginesChosen) {
        enginesToActivate.clear();
        Player p = virtualView.getUser().getPlayer();
        if (enginesChosen == null) {
            enginesChosen = new ComponentChoice[0];
        }
        int totalCharge = 0;
        for (ComponentChoice choice : enginesChosen) {
            if (choice.row() < 0 || choice.row() >= p.getSpaceship().getTiles().length
                    || choice.col() < 0 || choice.col() >= p.getSpaceship().getTiles()[choice.row()].length) {
                return new Message<>(ServerMessageType.ERROR, "Positions out of bounds", null);
            }
            Component component = p.getSpaceship().getTiles()[choice.row()][choice.col()].getComponent();
            if (component == null) {
                return new Message<>(ServerMessageType.ERROR, "Component not found", null);
            }
            ComponentVisitor cv = new EngineVisitor();
            if (!cv.visit(component)) {
                return new Message<>(ServerMessageType.ERROR, "Component selected is not an engine", null);
            }
            Engine engine = (Engine) component;
            enginesToActivate.add(engine);
            totalCharge += engine.getRequiredCharge();
        }
        Battery battery = new Battery();
        if (totalCharge > battery.count(p)) {
            return new Message<>(ServerMessageType.ERROR, "Not enough batteries", null);
        }
        battery.revoke(p, totalCharge);
        if (p.getRevokedResources().isEmpty()) {
            // Nothing to activate, proceed directly to next function
            return resourcesTransaction(virtualView, null);
        }
        p.setPlayerPhase(PlayerPhase.LOADING);
        registerAction(p,
                "resources-transaction",
                this::resourcesTransaction,
                ResourceTransaction[].class,
                Void.class);
        if (!p.isConnected()) {
            actionAutoplay(p);
        }
        getGame().updateSerial();
        return new Message<>(ServerMessageType.ACK, null);
    }

    /**
     * Handles the client's batteries transactions.
     * @param virtualView               virtual view of the caller
     * @param resourceTransactions      the client's transactions
     * @return                          a message with type {@link ServerMessageType#ACK} if the transactions have been validated,
     *                                  otherwise a message with type {@link ServerMessageType#ERROR} and description of the issue
     */
    private synchronized Message<Void> resourcesTransaction(VirtualView virtualView, ResourceTransaction[] resourceTransactions) {
        Player p = virtualView.getUser().getPlayer();
        if (resourceTransactions == null) {
            resourceTransactions = new ResourceTransaction[0];
        }
        if (!p.getController().storeResources(Arrays.stream(resourceTransactions).toList())) {
            return new Message<>(ServerMessageType.ERROR, "Storing resources failed", null);
        }
        int totalEnginePower = p.getSpaceship().getEngines().stream().mapToInt(e -> {
            if (e.isAlwaysActive() ||
                    enginesToActivate.stream().anyMatch((e2) -> e.getRow().equals(e2.getRow()) && e.getColumn().equals(e2.getColumn()))) {
                e.setActive(true);
                int enginePower = e.getEnginePower();
                e.setActive(false);
                return enginePower;
            }
            return 0;
        }).sum();
        enginesToActivate.clear();
        if (totalEnginePower > 0) {
            Crew brownAlien = new Crew(CrewType.BROWN_ALIEN);
            totalEnginePower += brownAlien.count(p) * 2;
        }
        if (totalEnginePower == 0) {
            getGame().getActivePlayers().remove(p);
            p.abandonTrip();
            getGame().getAbandonedPlayers().add(p);
        }
        else {
            getGame().changePosition(p, totalEnginePower);
        }
        virtualView.getDispatcher().clear(getCardActionBaseName());
        getGame().nextTurn();
        newTurnStart();
        return new Message<>(ServerMessageType.ACK, null);
    }
}
