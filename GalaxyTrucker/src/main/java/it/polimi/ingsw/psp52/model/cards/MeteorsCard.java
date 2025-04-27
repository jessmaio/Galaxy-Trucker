package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.controller.spaceshipvisitors.CannonVisitor;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.ComponentVisitor;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.ShieldVisitor;
import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.model.GameLevel;
import it.polimi.ingsw.psp52.model.Player;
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
        registerAction(getGame().getTurn().getFirst(), "throw-dice", this::throwDice, Void.class, Integer[].class);
    }

    private Message<Integer[]> throwDice(VirtualView virtualView, Void body) {
        Player p = virtualView.getUser().getPlayer();
        p.getUser().getVirtualView().getDispatcher().clear(getCardActionBaseName());
        Integer[] diceValues = new Integer[2];
        for (int i = 0; i < diceValues.length; i++) {
            diceValues[i] = p.getController().throwDice();
        }
        meteors.get(meteorsThrown).setFile(Arrays.stream(diceValues).mapToInt((d) -> d).sum());
        if (!getGame().getTurn().isEmpty()) {
            if (p.getController().getCannons().stream()
                    .noneMatch((c) -> c.getRequiredCharge() > 0) &&
                    p.getController().getShields().stream()
                    .noneMatch((s) -> s.getRequiredCharge() > 0)) {
                // No double cannons nor shields present on the ship: no need to ask which to activate
                resourcesTransaction(p.getUser().getVirtualView(), null);
            }
            registerAction(getGame().getTurn().getFirst(),
                    "activate-components",
                    this::activateComponents,
                    ComponentChoice[].class,
                    Void.class);
        }
        return new Message<>("dice", diceValues);
    }

    private Message<Void> activateComponents(VirtualView virtualView, ComponentChoice[] componentsChosen) {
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
            if (!(cv.visit(component) || sv.visit(component))) {
                return new Message<>(ServerMessageType.ERROR, "Component selected is not a cannon or a shield", null);
            }
            componentsToActivate.add(component);
            if (cv.visit(component)) {
                totalCharge += ((Cannon) component).getRequiredCharge();
            }
            else if (sv.visit(component)) {
                totalCharge += ((Shield) component).getRequiredCharge();
            }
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
        registerAction(getGame().getTurn().getFirst(),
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
        p.getController().getEngines().forEach(e -> {
            if (e.isAlwaysActive() ||
                    componentsToActivate.stream().anyMatch((c) -> e.getRow().equals(c.getRow()) && e.getColumn().equals(c.getColumn()))) {
                e.setActive(true);
            }
        });
        p.getController().getShields().forEach(s -> {
            if (s.isAlwaysActive() ||
                    componentsToActivate.stream().anyMatch((c) -> s.getRow().equals(c.getRow()) && s.getColumn().equals(c.getColumn()))) {
                s.setActive(true);
            }
        });
        meteors.get(meteorsThrown).fire(p, getGame().getLevel());
        for (Engine e : p.getController().getEngines()) {
            e.setActive(false);
        }
        for (Shield s : p.getController().getShields()) {
            s.setActive(false);
        }
        meteorsThrown++;
        virtualView.getDispatcher().clear(getCardActionBaseName());
        getGame().nextTurn();
        if (!getGame().getTurn().isEmpty()) {
            componentsToActivate.clear();
            registerAction(getGame().getTurn().getFirst(),
                    "activate-components",
                    this::activateComponents,
                    ComponentChoice[].class,
                    Void.class);
        }
        else {
            getGame().resetTurn();
            newTurnStart();
        }
        return new Message<>(ServerMessageType.ACK, null);
    }
}
