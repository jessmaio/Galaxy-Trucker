package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.controller.spaceshipvisitors.CannonVisitor;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.ComponentVisitor;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.EngineVisitor;
import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.model.GameLevel;
import it.polimi.ingsw.psp52.model.Player;
import it.polimi.ingsw.psp52.model.components.Cannon;
import it.polimi.ingsw.psp52.model.components.Component;
import it.polimi.ingsw.psp52.model.components.Engine;
import it.polimi.ingsw.psp52.model.components.Shield;
import it.polimi.ingsw.psp52.model.resources.Battery;
import it.polimi.ingsw.psp52.model.resources.Crew;
import it.polimi.ingsw.psp52.model.resources.CrewType;
import it.polimi.ingsw.psp52.model.resources.transactions.ResourceTransaction;
import it.polimi.ingsw.psp52.view.server.VirtualView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class PiratesCard extends Card {
    private final int flightDays;
    private final int requiredFirepower;
    private final int credits;
    private final List<IncomingFire> incomingFire;
    private int shotsFired;

    private final List<Cannon> cannonsToActivate = new ArrayList<>();
    private final List<Shield> shieldsToActivate = new ArrayList<>();

    public PiratesCard(String icon, GameLevel level, int flightDays, int requiredFirepower, int credits, List<IncomingFire> incomingFire) {
        super("Pirates", icon, level);
        this.flightDays = flightDays;
        this.requiredFirepower = requiredFirepower;
        this.credits = credits;
        this.incomingFire = incomingFire;
        this.shotsFired = 0;

        this.setCardActionBaseName("card/pirates/");
    }

    private PiratesCard(PiratesCard card) {
        super(card);
        this.flightDays = card.getFlightDays();
        this.requiredFirepower = card.getRequiredFirepower();
        this.credits = card.getCredits();
        this.incomingFire = new ArrayList<>();
        for (IncomingFire fire : card.getIncomingFire()) {
            this.incomingFire.add(fire.copy());
        }
        this.shotsFired = 0;

        this.setCardActionBaseName("card/pirates/");
    }

    @Override
    public Card copy() {
        return new PiratesCard(this);
    }

    public int getFlightDays() {
        return flightDays;
    }

    public int getRequiredFirepower() {
        return requiredFirepower;
    }

    public int getCredits() {
        return credits;
    }

    public List<IncomingFire> getIncomingFire() {
        return incomingFire;
    }

    @Override
    public void discover(Game game) {
        super.discover(game);
        newTurnStart();
    }

    private void newTurnStart() {
        shotsFired = 0;
        cannonsToActivate.clear();
        shieldsToActivate.clear();
        if (getGame().getTurn().isEmpty()) {
            getGame().getController().nextGamePhase();
            return;
        }
        Player p = getGame().getTurn().getFirst();
        if (p.getController().getCannons().stream()
                .noneMatch((c) -> c.getRequiredCharge() > 0)) {
            // No double cannons present on the ship: no need to ask which to activate
            resourcesTransactionCannons(p.getUser().getVirtualView(), null);
        }
        else {
            registerAction(p, "activate-cannons", this::activateCannons);
        }
    }

    private boolean activateCannons(VirtualView virtualView, Object body) {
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
            return resourcesTransactionCannons(virtualView, null);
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
            if (!cv.visit(component)) {
                return false;
            }
            Cannon cannon = (Cannon) component;
            cannonsToActivate.add(cannon);
            Battery battery = new Battery();
            battery.revoke(p, cannon.getRequiredCharge());
            registerAction(getGame().getTurn().getFirst(), "resources-transaction", this::resourcesTransactionCannons);
        }
        return true;
    }

    private boolean resourcesTransactionCannons(VirtualView virtualView, Object body) {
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
        double totalFirepower = p.getController().getCannons().stream().mapToDouble(c -> {
            if (c.isAlwaysActive() ||
                    cannonsToActivate.stream().anyMatch((c2) -> c.getRow().equals(c2.getRow()) && c.getColumn().equals(c2.getColumn()))) {
                c.setActive(true);
                float firepower = c.getFirepower();
                c.setActive(false);
                return firepower;
            }
            return 0;
        }).sum();
        cannonsToActivate.clear();
        if (totalFirepower > 0) {
            Crew purpleAlien = new Crew(CrewType.PURPLE_ALIEN);
            totalFirepower += purpleAlien.count(p) * 2;
        }
        virtualView.getDispatcher().clear(getCardActionBaseName());
        if (totalFirepower > requiredFirepower) {
            getGame().changePosition(p, -flightDays);
            p.creditsTransaction(credits);
            getGame().getController().nextGamePhase();
            return true;
        }
        else {
            if (totalFirepower < requiredFirepower) {
                shotsFired = 0;
                if (!getGame().getTurn().isEmpty()) {
                    registerAction(getGame().getTurn().getFirst(), "throw-dice", this::throwDice);
                }
                return false;
            }
            getGame().nextTurn();
            newTurnStart();
            return false;
        }
    }

    private Integer[] throwDice(VirtualView virtualView, Object body) {
        Player p = virtualView.getUser().getPlayer();
        p.getUser().getVirtualView().getDispatcher().clear(getCardActionBaseName());
        Integer[] diceValues = new Integer[2];
        for (int i = 0; i < diceValues.length; i++) {
            diceValues[i] = p.getController().throwDice();
        }
        incomingFire.get(shotsFired).setFile(Arrays.stream(diceValues).mapToInt((d) -> d).sum());
        if (!getGame().getTurn().isEmpty()) {
            registerAction(getGame().getTurn().getFirst(), "activate-shields", this::activateShields);
        }
        return diceValues;
    }

    private boolean activateShields(VirtualView virtualView, Object body) {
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
            return resourcesTransactionShields(virtualView, null);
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
            Shield shield = (Shield) component;
            shieldsToActivate.add(shield);
            Battery battery = new Battery();
            battery.revoke(p, shield.getRequiredCharge());
            registerAction(getGame().getTurn().getFirst(), "resources-transaction", this::resourcesTransactionShields);
        }
        return true;
    }

    private boolean resourcesTransactionShields(VirtualView virtualView, Object body) {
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
        if (shotsFired < 0 || shotsFired >= incomingFire.size()) {
            return false;
        }
        p.getController().getEngines().forEach(e -> {
            if (e.isAlwaysActive() ||
                    shieldsToActivate.stream().anyMatch((c) -> e.getRow().equals(c.getRow()) && e.getColumn().equals(c.getColumn()))) {
                e.setActive(true);
            }
        });
        p.getController().getShields().forEach(s -> {
            if (s.isAlwaysActive() ||
                    shieldsToActivate.stream().anyMatch((c) -> s.getRow().equals(c.getRow()) && s.getColumn().equals(c.getColumn()))) {
                s.setActive(true);
            }
        });
        incomingFire.get(shotsFired).fire(p, getGame().getLevel());
        for (Engine e : p.getController().getEngines()) {
            e.setActive(false);
        }
        for (Shield s : p.getController().getShields()) {
            s.setActive(false);
        }
        shotsFired++;
        shieldsToActivate.clear();
        virtualView.getDispatcher().clear(getCardActionBaseName());
        if (shotsFired < incomingFire.size()) {
            if (!getGame().getTurn().isEmpty()) {
                registerAction(getGame().getTurn().getFirst(), "throw-dice", this::throwDice);
            }
        }
        else {
            getGame().nextTurn();
            newTurnStart();
        }
        return true;
    }
}
