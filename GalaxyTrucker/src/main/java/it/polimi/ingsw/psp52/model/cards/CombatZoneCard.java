package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.controller.spaceshipvisitors.CannonVisitor;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.ComponentVisitor;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.EngineVisitor;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.ShieldVisitor;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.components.*;
import it.polimi.ingsw.psp52.model.resources.*;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import it.polimi.ingsw.psp52.view.messages.dto.ComponentChoice;
import it.polimi.ingsw.psp52.view.messages.dto.ResourceTransaction;
import it.polimi.ingsw.psp52.view.server.VirtualView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class CombatZoneCard extends Card {
    private final int flightDays;
    private final int resourceLost;
    private final List<IncomingFire> incomingFire;

    private transient final List<Cannon> cannonsToActivate = new ArrayList<>();
    private transient final List<Engine> enginesToActivate = new ArrayList<>();
    private transient final List<Shield> shieldsToActivate = new ArrayList<>();

    private int cardLine;
    private transient int shotsFired;

    public CombatZoneCard(String icon, GameLevel level, int flightDays, int resourceLost, List<IncomingFire> incomingFires) {
        super("Combat Zone", icon, level);
        this.flightDays = flightDays;
        this.resourceLost = resourceLost;
        this.incomingFire = incomingFires;
        this.cardLine = 0;
        this.shotsFired = 0;

        this.setCardActionBaseName("card/combat-zone/");
    }

    private CombatZoneCard(CombatZoneCard card) {
        super(card);
        this.flightDays = card.getFlightDays();
        this.resourceLost = card.getResourceLost();
        this.incomingFire = new ArrayList<>();
        for (IncomingFire incomingFire : card.getIncomingFire()) {
            this.incomingFire.add(incomingFire.copy());
        }
        this.cardLine = card.cardLine;
        this.shotsFired = card.shotsFired;

        this.setCardActionBaseName("card/combat-zone/");
    }

    public int getFlightDays() {
        return flightDays;
    }

    public int getResourceLost() {
        return resourceLost;
    }

    public List<IncomingFire> getIncomingFire() {
        return incomingFire;
    }

    @Override
    public Card copy() {
        return new CombatZoneCard(this);
    }

    @Override
    public void discover(Game game) {
        super.discover(game);
        if (game.getActivePlayers().size() == 1) {
            return;
        }
        cardLine = 0;
        newTurnStart();
    }

    private void newTurnStart() {
        shotsFired = 0;
        cannonsToActivate.clear();
        enginesToActivate.clear();
        shieldsToActivate.clear();
        if (!(cardLine == 0 || getGame().getTurn().isEmpty())) {
            // Do nothing
        }
        else if (cardLine < 3) {
            cardLine++;
            getGame().resetTurn();
        }
        else {
            getGame().getController().nextGamePhase();
            return;
        }
        switch (cardLine) {
            case 1 -> {
                switch (getLevel()) {
                    case FIRST_FLIGHT, ONE -> crewCriterion();
                    case TWO -> {
                        Player p = getGame().getTurn().getFirst();
                        if (p.getController().getCannons().stream()
                                .noneMatch((c) -> c.getRequiredCharge() > 0)) {
                            // No double cannons present on the ship: no need to ask which to activate
                            resourcesTransactionCannons(p.getUser().getVirtualView(), null);
                        }
                        else {
                            registerAction(p, "activate-cannons", this::activateCannons, ComponentChoice[].class, String.class);
                        }
                    }
                }
            }
            case 2 -> {
                Player p = getGame().getTurn().getFirst();
                if (p.getController().getEngines().stream()
                        .noneMatch((e) -> e.getRequiredCharge() > 0)) {
                    // No double engines present on the ship: no need to ask which to activate
                    resourcesTransactionEngines(p.getUser().getVirtualView(), null);
                }
                else {
                    registerAction(p, "activate-engines", this::activateEngines, ComponentChoice[].class, String.class);
                }
            }
            case 3 -> {
                switch (getLevel()) {
                    case FIRST_FLIGHT, ONE -> {
                        Player p = getGame().getTurn().getFirst();
                        if (p.getController().getCannons().stream()
                                .noneMatch((c) -> c.getRequiredCharge() > 0)) {
                            // No double cannons present on the ship: no need to ask which to activate
                            resourcesTransactionCannons(p.getUser().getVirtualView(), null);
                        }
                        else {
                            registerAction(p, "activate-cannons", this::activateCannons, ComponentChoice[].class, String.class);
                        }
                    }
                    case TWO -> crewCriterion();
                }
            }
        }
    }

    private void crewCriterion() {
        Crew crew = new Crew(CrewType.ANY);
        Player target = null;
        int min = Integer.MAX_VALUE;
        while (getGame().getTurn().getFirst() != null) {
            Player p = getGame().getTurn().getFirst();
            int amount = crew.count(p);
            if (amount < min) {
                target = p;
                min = amount;
            }
            getGame().nextTurn();
        }
        if (target != null) {
            switch (getLevel()) {
                case FIRST_FLIGHT, ONE -> {
                    removeFlightDays(getGame(), target);
                    getGame().resetTurn();
                    newTurnStart();
                }
                case TWO -> fireShots(target);
            }
        }
    }

    private void enginePowerCriterion() {
        int min = Integer.MAX_VALUE;
        Player target = null;
        for (Player p : getGame().getActivePlayers()) {
            int enginePower = p.getController().getEngines().stream().mapToInt(Engine::getEnginePower).sum();
            if (enginePower > 0) {
                Crew brownAlien = new Crew(CrewType.BROWN_ALIEN);
                enginePower += brownAlien.count(p) * 2;
            }
            if (enginePower < min) {
                target = p;
                min = enginePower;
            }
            p.getController().getEngines().forEach((e) -> e.setActive(false));
        }
        if (target != null) {
            removeResource(target);
        }
    }

    private void firepowerCriterion() {
        double min = Float.MAX_VALUE;
        Player target = null;
        for (Player p : getGame().getActivePlayers()) {
            double firepower = p.getController().getCannons().stream().mapToDouble(Cannon::getFirepower).sum();
            if (firepower > 0) {
                Crew purpleAlien = new Crew(CrewType.PURPLE_ALIEN);
                firepower += purpleAlien.count(p) * 2;
            }
            if (firepower < min) {
                target = p;
                min = firepower;
            }
            p.getController().getCannons().forEach((c) -> c.setActive(false));
        }
        if (target != null) {
            switch (getLevel()) {
                case FIRST_FLIGHT, ONE -> fireShots(target);
                case TWO -> {
                    removeFlightDays(getGame(), target);
                    getGame().resetTurn();
                    newTurnStart();
                }
            }
        }
    }

    private void removeFlightDays(Game game, Player p) {
        game.changePosition(p, -flightDays);
    }

    private void removeResource(Player p) {
        p.getUser().getVirtualView().getDispatcher().clear(getCardActionBaseName());
        Resource removedResource = null;
        switch (getLevel()) {
            case FIRST_FLIGHT, ONE -> removedResource = new Crew(CrewType.ANY);
            case TWO -> removedResource = new Good(GoodType.RED);
        }
        if (removedResource != null) {
            removedResource.revoke(p, resourceLost);
            registerAction(getGame().getTurn().getFirst(),
                    "resources-transaction",
                    this::resourcesTransactionRevoked,
                    ResourceTransaction[].class,
                    String.class);
        }
    }

    private Message<String> resourcesTransactionRevoked(VirtualView virtualView, ResourceTransaction[] resourceTransactions) {
        Player p = virtualView.getUser().getPlayer();
        if (resourceTransactions == null) {
            resourceTransactions = new ResourceTransaction[0];
        }
        if (!p.getController().storeResources(Arrays.stream(resourceTransactions).toList())) {
            return new Message<>(ServerMessageType.ERROR, "Storing resources failed");
        }
        if (new Crew(CrewType.HUMAN).count(p) == 0) {
            p.abandonTrip();
        }
        virtualView.getDispatcher().clear(getCardActionBaseName());
        getGame().nextTurn();
        newTurnStart();
        return new Message<>(ServerMessageType.ACK, "");
    }

    private Message<String> activateCannons(VirtualView virtualView, ComponentChoice[] cannonsChosen) {
        Player p = virtualView.getUser().getPlayer();
        if (cannonsChosen == null) {
            cannonsChosen = new ComponentChoice[0];
        }
        int totalCharge = 0;
        for (ComponentChoice choice : cannonsChosen) {
            if (choice.row() < 0 || choice.row() >= p.getSpaceship().getTiles().length
                    || choice.col() < 0 || choice.col() >= p.getSpaceship().getTiles()[choice.row()].length) {
                return new Message<>(ServerMessageType.ERROR, "Positions out of bounds");
            }
            Component component = p.getSpaceship().getTiles()[choice.row()][choice.col()].getComponent();
            if (component == null) {
                return new Message<>(ServerMessageType.ERROR, "Component not found");
            }
            ComponentVisitor cv = new CannonVisitor();
            if (!cv.visit(component)) {
                return new Message<>(ServerMessageType.ERROR, "Component is not a cannon");
            }
            Cannon cannon = (Cannon) component;
            cannonsToActivate.add(cannon);
            totalCharge += cannon.getRequiredCharge();
        }
        Battery battery = new Battery();
        if (totalCharge > battery.count(p)) {
            return new Message<>(ServerMessageType.ERROR, "Not enough batteries");
        }
        battery.revoke(p, totalCharge);
        if (p.getRevokedResources().isEmpty()) {
            // Nothing to activate, proceed directly to next function
            return resourcesTransactionCannons(virtualView, null);
        }
        registerAction(getGame().getTurn().getFirst(),
                "resources-transaction",
                this::resourcesTransactionCannons,
                ResourceTransaction[].class,
                String.class);
        return new Message<>(ServerMessageType.ACK, "");
    }

    private Message<String> resourcesTransactionCannons(VirtualView virtualView, ResourceTransaction[] resourceTransactions) {
        Player p = virtualView.getUser().getPlayer();
        if (resourceTransactions == null) {
            resourceTransactions = new ResourceTransaction[0];
        }
        if (!p.getController().storeResources(Arrays.stream(resourceTransactions).toList())) {
            return new Message<>(ServerMessageType.ERROR, "Storing resources failed");
        }
        p.getController().getCannons().forEach(c -> {
            if (c.isAlwaysActive() ||
                    cannonsToActivate.stream().anyMatch((c2) -> c.getRow().equals(c2.getRow()) && c.getColumn().equals(c2.getColumn()))) {
                c.setActive(true);
            }
        });
        cannonsToActivate.clear();
        virtualView.getDispatcher().clear(getCardActionBaseName());
        getGame().nextTurn();
        if (getGame().getTurn().isEmpty()) {
            firepowerCriterion();
        }
        return new Message<>(ServerMessageType.ACK, "");
    }

    private Message<String> activateEngines(VirtualView virtualView, ComponentChoice[] enginesChosen) {
        enginesToActivate.clear();
        Player p = virtualView.getUser().getPlayer();
        if (enginesChosen == null) {
            enginesChosen = new ComponentChoice[0];
        }
        int totalCharge = 0;
        for (ComponentChoice choice : enginesChosen) {
            if (choice.row() < 0 || choice.row() >= p.getSpaceship().getTiles().length
                    || choice.col() < 0 || choice.col() >= p.getSpaceship().getTiles()[choice.row()].length) {
                return new Message<>(ServerMessageType.ERROR, "Positions out of bounds");
            }
            Component component = p.getSpaceship().getTiles()[choice.row()][choice.col()].getComponent();
            if (component == null) {
                return new Message<>(ServerMessageType.ERROR, "Component not found");
            }
            ComponentVisitor cv = new EngineVisitor();
            if (!cv.visit(component)) {
                return new Message<>(ServerMessageType.ERROR, "Component is not an engine");
            }
            Engine engine = (Engine) component;
            enginesToActivate.add(engine);
            totalCharge += engine.getRequiredCharge();
        }
        Battery battery = new Battery();
        if (totalCharge > battery.count(p)) {
            return new Message<>(ServerMessageType.ERROR, "Not enough batteries");
        }
        battery.revoke(p, totalCharge);
        if (p.getRevokedResources().isEmpty()) {
            // Nothing to activate, proceed directly to next function
            return resourcesTransactionEngines(virtualView, null);
        }
        registerAction(getGame().getTurn().getFirst(),
                "resources-transaction",
                this::resourcesTransactionEngines,
                ResourceTransaction[].class,
                String.class);
        return new Message<>(ServerMessageType.ACK, "");
    }

    private Message<String> resourcesTransactionEngines(VirtualView virtualView, ResourceTransaction[] resourceTransactions) {
        Player p = virtualView.getUser().getPlayer();
        if (resourceTransactions == null) {
            resourceTransactions = new ResourceTransaction[0];
        }
        if (!p.getController().storeResources(Arrays.stream(resourceTransactions).toList())) {
            return new Message<>(ServerMessageType.ERROR, "Storing resources failed");
        }
        p.getController().getEngines().forEach(e -> {
            if (e.isAlwaysActive() ||
                    enginesToActivate.stream().anyMatch((e2) -> e.getRow().equals(e2.getRow()) && e.getColumn().equals(e2.getColumn()))) {
                e.setActive(true);
            }
        });
        enginesToActivate.clear();
        virtualView.getDispatcher().clear(getCardActionBaseName());
        getGame().nextTurn();
        if (getGame().getTurn().isEmpty()) {
            enginePowerCriterion();
        }
        return new Message<>(ServerMessageType.ACK, "");
    }

    private void fireShots(Player p) {
        shotsFired = 0;
        registerAction(p, "throw-dice", this::throwDice, Void.class, Integer[].class);
    }

    private Message<Integer[]> throwDice(VirtualView virtualView, Object body) {
        Player p = virtualView.getUser().getPlayer();
        p.getUser().getVirtualView().getDispatcher().clear(getCardActionBaseName());
        Integer[] diceValues = new Integer[2];
        for (int i = 0; i < diceValues.length; i++) {
            diceValues[i] = p.getController().throwDice();
        }
        incomingFire.get(shotsFired).setFile(Arrays.stream(diceValues).mapToInt((d) -> d).sum());
        if (!getGame().getTurn().isEmpty()) {
            registerAction(getGame().getTurn().getFirst(),
                    "activate-shields",
                    this::activateShields,
                    ComponentChoice[].class,
                    String.class);
        }
        return new Message<>("dice", diceValues);
    }

    private Message<String> activateShields(VirtualView virtualView, ComponentChoice[] shieldsChosen) {
        shieldsToActivate.clear();
        Player p = virtualView.getUser().getPlayer();
        if (shieldsChosen == null) {
            shieldsChosen = new ComponentChoice[0];
        }
        int totalCharge = 0;
        for (ComponentChoice choice : shieldsChosen) {
            if (choice.row() < 0 || choice.row() >= p.getSpaceship().getTiles().length
                    || choice.col() < 0 || choice.col() >= p.getSpaceship().getTiles()[choice.row()].length) {
                return new Message<>(ServerMessageType.ERROR, "Positions out of bounds");
            }
            Component component = p.getSpaceship().getTiles()[choice.row()][choice.col()].getComponent();
            if (component == null) {
                return new Message<>(ServerMessageType.ERROR, "Component not found");
            }
            ComponentVisitor cv = new ShieldVisitor();
            if (!cv.visit(component)) {
                return new Message<>(ServerMessageType.ERROR, "Component selected is not a shield");
            }
            Shield shield = (Shield) component;
            shieldsToActivate.add(shield);
            totalCharge += shield.getRequiredCharge();
        }
        Battery battery = new Battery();
        if (totalCharge > battery.count(p)) {
            return new Message<>(ServerMessageType.ERROR, "Not enough batteries");
        }
        battery.revoke(p, totalCharge);
        if (p.getRevokedResources().isEmpty()) {
            // Nothing to activate, proceed directly to next function
            return resourcesTransactionEngines(virtualView, null);
        }
        registerAction(getGame().getTurn().getFirst(),
                "resources-transaction",
                this::resourcesTransactionShields,
                ResourceTransaction[].class,
                String.class);
        return new Message<>(ServerMessageType.ACK, "");
    }

    private Message<String> resourcesTransactionShields(VirtualView virtualView, ResourceTransaction[] resourceTransactions) {
        Player p = virtualView.getUser().getPlayer();
        if (resourceTransactions == null) {
            resourceTransactions = new ResourceTransaction[0];
        }
        if (!p.getController().storeResources(Arrays.stream(resourceTransactions).toList())) {
            return new Message<>(ServerMessageType.ERROR, "Storing resources failed");
        }
        if (shotsFired < 0 || shotsFired >= incomingFire.size()) {
            return new Message<>(ServerMessageType.ERROR, "Can't perform this operation");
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
                registerAction(getGame().getTurn().getFirst(), "throw-dice", this::throwDice, Void.class, Integer[].class);
            }
        }
        else {
            getGame().nextTurn();
            newTurnStart();
        }
        return new Message<>(ServerMessageType.ACK, "");
    }
}

