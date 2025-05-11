package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.controller.spaceshipvisitors.CannonVisitor;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.ComponentVisitor;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.ShieldVisitor;
import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.model.GameLevel;
import it.polimi.ingsw.psp52.model.Player;
import it.polimi.ingsw.psp52.model.PlayerPhase;
import it.polimi.ingsw.psp52.model.components.*;
import it.polimi.ingsw.psp52.model.resources.Battery;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import it.polimi.ingsw.psp52.view.messages.dto.ComponentChoice;
import it.polimi.ingsw.psp52.view.messages.dto.ResourceTransaction;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.server.VirtualView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MeteorsCard extends Card {
    private final List<IncomingFire> meteors;
    private int meteorsThrown;
    private transient final List<Component> componentsToActivate = new ArrayList<>();

    public MeteorsCard(String icon, GameLevel level, List<IncomingFire> meteors) {
        super("Meteors", icon, level);
        this.meteors = meteors;
        this.meteorsThrown = 0;

        this.setCardActionBaseName("card/meteors/");
    }

    private MeteorsCard(MeteorsCard card) {
        super(card);
        this.meteors = new ArrayList<>();
        for (IncomingFire incomingFire : card.meteors) {
            this.meteors.add(incomingFire.copy());
        }
        this.meteorsThrown = card.meteorsThrown;
        this.componentsToActivate.addAll(card.componentsToActivate);

        this.setCardActionBaseName("card/meteors/");
    }

    @Override
    public Card copy() {
        return new MeteorsCard(this);
    }

    public List<IncomingFire> getMeteors() {
        return meteors;
    }

    @Override
    public void discover(Game game) {
        super.discover(game);
        newTurnStart();
    }

    private void newTurnStart() {
        componentsToActivate.clear();
        if (getGame().getTurn().isEmpty() || meteorsThrown == meteors.size()) {
            getGame().getController().nextGamePhase();
            return;
        }
        getGame().getTurn().getFirst().setPlayerPhase(PlayerPhase.THROWING);
        registerAction(getGame().getTurn().getFirst(), "throw-dice", this::throwDice, Void.class, Integer[].class);
    }

    private Message<Integer[]> throwDice(VirtualView virtualView, Object body) {
        Player p = virtualView.getUser().getPlayer();
        Integer[] diceValues = new Integer[2];
        for (int i = 0; i < diceValues.length; i++) {
            diceValues[i] = p.getController().throwDice();
        }
        meteors.get(meteorsThrown).setFile(Arrays.stream(diceValues).mapToInt((d) -> d).sum());
        if (!getGame().getTurn().isEmpty()) {
            getGame().getTurn().getFirst().setPlayerPhase(PlayerPhase.ACTIVATING);
            registerAction(getGame().getTurn().getFirst(),
                    "activate-components",
                    this::activateComponents,
                    ComponentChoice[].class,
                    Void.class);
        }
        return new Message<>(ServerMessageType.DICE, diceValues);
    }

    private Message<Void> activateComponents(VirtualView virtualView, ComponentChoice[] componentsChosen) {
        if (meteorsThrown >= meteors.size()) {
            // No more meteors to throw Exception
            getGame().getController().nextGamePhase();
            return new Message<>(ServerMessageType.ERROR, "No more meteors!", null);
        }
        meteors.get(meteorsThrown).setFile(Arrays.stream(diceValues).mapToInt((d) -> d).sum());

        getGame().resetTurn();
        startActivation();
        return new Message<>(ServerMessageType.ACK, null);
    }

    private void startActivation() {
        if (getGame().getTurn().isEmpty()) {
            fireMeteor();
            return;
        }
        Player current = getGame().getTurn().getFirst();
        current.getUser().getVirtualView().getDispatcher().clear(getCardActionBaseName());
        registerAction(current,
                "activate-components",
                this::activateComponents,
                ComponentChoice[].class,
                String.class);

    }

    private Message<String> activateComponents(VirtualView virtualView, ComponentChoice[] componentsChosen) {
        componentsToActivate.clear();
        Player p = virtualView.getUser().getPlayer();
        if (componentsChosen == null) {
            componentsChosen = new ComponentChoice[0];
        }
        int totalCharge = 0;
        for (ComponentChoice choice : componentsChosen) {
            if (choice.row() < 0 || choice.row() >= p.getSpaceship().getTiles().length
                    || choice.col() < 0 || choice.col() >= p.getSpaceship().getTiles()[choice.row()].length) {
                return new Message<>(ServerMessageType.ERROR, "Positions out of bounds", null);
            }
            Component component = p.getSpaceship().getTiles()[choice.row()][choice.col()].getComponent();
            if (component == null) {
                return new Message<>(ServerMessageType.ERROR, "Component not found", null);
            }
            ComponentVisitor cv = new CannonVisitor();
            ComponentVisitor sv = new ShieldVisitor();
            componentsToActivate.add(component);
            if (cv.visit(component)) {
                totalCharge += ((Cannon) component).getRequiredCharge();
            }
            else if (sv.visit(component)) {
                totalCharge += ((Shield) component).getRequiredCharge();
            }
            else{
                return new Message<>(ServerMessageType.ERROR, "Component selected is not a cannon or a shield");
            }
        }
        if (totalCharge == 0) {
            // Nothing to activate -> proceed
            getGame().nextTurn();
            startActivation();
            return new Message<>(ServerMessageType.ACK, null);
        }
        Battery battery = new Battery();
        if (totalCharge > battery.count(p)) {
            return new Message<>(ServerMessageType.ERROR, "Not enough batteries", null);
        }
        battery.revoke(p, totalCharge);
        p.setPlayerPhase(PlayerPhase.LOADING);
        if (p.getRevokedResources().isEmpty()) {
            // Nothing to activate, proceed directly to next function
            return resourcesTransaction(virtualView, null);
        }
        registerAction(p,
                "resources-transaction",
                this::resourcesTransaction,
                ResourceTransaction[].class,
                Void.class);
        return new Message<>(ServerMessageType.ACK, null);
    }

    private Message<Void> resourcesTransaction(VirtualView virtualView, ResourceTransaction[] resourceTransactions) {
        Player p = virtualView.getUser().getPlayer();
        if (resourceTransactions == null) {
            resourceTransactions = new ResourceTransaction[0];
        }
        if (!p.getController().storeResources(Arrays.stream(resourceTransactions).toList())) {
            return new Message<>(ServerMessageType.ERROR, "Storing resources failed", null);
        }
        if (meteorsThrown < 0 || meteorsThrown >= meteors.size()) {
            return new Message<>(ServerMessageType.ERROR, "Can't perform this operation", null);
        }
        p.getController().getCannons().forEach(c -> {
            if (c.isAlwaysActive() ||
                    componentsToActivate.stream().anyMatch((x) -> c.getRow().equals(x.getRow()) && c.getColumn().equals(x.getColumn()))) {
                c.setActive(true);
            }
        });
        p.getController().getShields().forEach(s -> {
            if (s.isAlwaysActive() ||
                    componentsToActivate.stream().anyMatch((c) -> s.getRow().equals(c.getRow()) && s.getColumn().equals(c.getColumn()))) {
                s.setActive(true);
            }
        });

        getGame().nextTurn();
        startActivation();

        return new Message<>(ServerMessageType.ACK, null);
    }

    private void fireMeteor() {
        if (meteorsThrown >= meteors.size()) {
            getGame().getController().nextGamePhase();
            return;
        }
        for (Player p : getGame().getActivePlayers()) {
            meteors.get(meteorsThrown).fire(p, getGame().getLevel());
            for (Cannon c : p.getController().getCannons()) {
                c.setActive(false);
            }
            for (Shield s : p.getController().getShields()) {
                s.setActive(false);
            }
        }
        meteorsThrown++;
        getGame().resetTurn();
        newTurnStart();
    }
}
