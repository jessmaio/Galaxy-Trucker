package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.controller.spaceshipvisitors.ComponentVisitor;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.EngineVisitor;
import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.model.GameLevel;
import it.polimi.ingsw.psp52.model.Player;
import it.polimi.ingsw.psp52.model.components.*;
import it.polimi.ingsw.psp52.model.resources.*;
import it.polimi.ingsw.psp52.model.resources.transactions.ResourceTransaction;
import it.polimi.ingsw.psp52.view.server.VirtualView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class OpenSpaceCard extends Card {
    private final List<Engine> enginesToActivate = new ArrayList<>();

    public OpenSpaceCard(String icon, GameLevel level) {
        super("Open Space", icon, level);
    }

    private OpenSpaceCard(OpenSpaceCard card) {
        super(card);
        this.enginesToActivate.addAll(card.enginesToActivate);
    }

    @Override
    public Card copy() {
        return new OpenSpaceCard(this);
    }

    @Override
    public void discover(Game game) {
        super.discover(game);
        newTurnStart();
    }

    private void newTurnStart() {
        enginesToActivate.clear();
        if (getGame().getTurn().isEmpty()) {
            getGame().getController().nextGamePhase();
            return;
        }
        Player p = getGame().getTurn().getFirst();
        if (p.getController().getEngines().stream()
                .noneMatch((e) -> e.getRequiredCharge() > 0)) {
            // No double engines present on the ship: no need to ask which to activate
            resourcesTransaction(p.getUser().getVirtualView(), null);
        }
        else {
            registerAction(p, "activate-engines", this::activateEngines);
        }
    }

    private boolean activateEngines(VirtualView virtualView, Object body) {
        enginesToActivate.clear();
        Player p = virtualView.getUser().getPlayer();
        Integer[][] response;
        try {
            response = (Integer[][]) body;
        }
        catch (ClassCastException e) {
            response = new Integer[0][2];
        }
        if (response.length == 0) {
            // Player chose to activate nothing, don't ask for resources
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
            ComponentVisitor cv = new EngineVisitor();
            if (!cv.visit(component)) {
                return false;
            }
            Engine engine = (Engine) component;
            enginesToActivate.add(engine);
            Battery battery = new Battery();
            battery.revoke(p, engine.getRequiredCharge());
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
        int totalEnginePower = p.getController().getEngines().stream().mapToInt(e -> {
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
        return true;
    }
}
