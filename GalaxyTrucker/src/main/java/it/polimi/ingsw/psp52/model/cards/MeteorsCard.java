package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.controller.spaceshipvisitors.CannonVisitor;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.ComponentVisitor;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.ShieldVisitor;
import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.model.GameLevel;
import it.polimi.ingsw.psp52.model.Player;
import it.polimi.ingsw.psp52.model.components.*;
import it.polimi.ingsw.psp52.model.resources.Battery;
import it.polimi.ingsw.psp52.model.resources.transactions.ResourceTransaction;
import it.polimi.ingsw.psp52.view.server.VirtualView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MeteorsCard extends Card {
    private final List<IncomingFire> meteors;
    private int meteorsThrown;
    private final List<Component> componentsToActivate = new ArrayList<>();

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

    private List<IncomingFire> getMeteors() {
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
        registerAction(getGame().getTurn().getFirst(), "throw-dice", this::throwDice);
    }

    private Integer[] throwDice(VirtualView virtualView, Object body) {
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
            registerAction(getGame().getTurn().getFirst(), "activate-components", this::activateComponents);
        }
        return diceValues;
    }

    private boolean activateComponents(VirtualView virtualView, Object body) {
        componentsToActivate.clear();
        Player p = virtualView.getUser().getPlayer();
        Integer[][] response;
        try {
            response = (Integer[][]) body;
        }
        catch (ClassCastException e) {
            response = new Integer[0][2];
        }
        if (response.length == 0) {
            return resourcesTransaction(virtualView, null);
        }
        for (Integer[] componentCoords : response) {
            if (componentCoords.length != 2) {
                return false;
            }
            if (componentCoords[0] < 0 || componentCoords[0] >= p.getSpaceship().getTiles().length
                    || componentCoords[1] < 0 || componentCoords[1] >= p.getSpaceship().getTiles()[componentCoords[0]].length) {
                return false;
            }
            Component component = p.getSpaceship().getTiles()[componentCoords[0]][componentCoords[1]].getComponent();
            if (component == null) {
                return false;
            }
            ComponentVisitor cv = new CannonVisitor();
            ComponentVisitor sv = new ShieldVisitor();
            if (!(cv.visit(component) || sv.visit(component))) {
                return false;
            }
            componentsToActivate.add(component);
            Battery battery = new Battery();
            if (cv.visit(component)) {
                battery.revoke(p, ((Cannon) component).getRequiredCharge());
            }
            else if (sv.visit(component)) {
                battery.revoke(p, ((Shield) component).getRequiredCharge());
            }
            registerAction(getGame().getTurn().getFirst(), "resources-transaction", this::resourcesTransaction);
        }
        return true;
    }

    private boolean resourcesTransaction(VirtualView virtualView, Object body) {
        Player p = virtualView.getUser().getPlayer();
        if (p == null) {
            return false;
        }
        List<ResourceTransaction> resourceTransaction;
        if (body == null) {
            resourceTransaction = new ArrayList<>();
        }
        else {
            try {
                resourceTransaction = Arrays.stream((ResourceTransaction[]) body).toList();
            }
            catch (ClassCastException e) {
                return false;
            }
        }
        if (!p.getController().storeResources(resourceTransaction)) {
            return false;
        }
        if (meteorsThrown < 0 || meteorsThrown >= meteors.size()) {
            return false;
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
            registerAction(getGame().getTurn().getFirst(), "activate-components", this::activateComponents);
        }
        else {
            getGame().resetTurn();
            newTurnStart();
        }
        return true;
    }
}
