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

import java.util.*;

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

        if (cardLine >= 3 && getGame().getTurn().isEmpty()) {
            // Se ho finito le linee o non ho più giocatori, avanza la fase
            getGame().getController().nextGamePhase();
            return;
        }

        if (cardLine < 3) {
            cardLine++;
            getGame().resetTurn();
        }

        if (getGame().getTurn().isEmpty()) {
            // Non ci sono giocatori attivi → termino la carta
            getGame().getController().nextGamePhase();
            return;
        }

        switch (cardLine) {
            case 1 -> {
                switch (getLevel()) {
                    case FIRST_FLIGHT, ONE -> crewCriterion();
                    case TWO -> startCannonActivation();
                }
            }
            case 2 -> startEngineActivation();

            case 3 -> {
                switch (getLevel()) {
                    case FIRST_FLIGHT, ONE -> startCannonActivation();
                    case TWO -> crewCriterion();
                }
            }
        }
    }

    private void crewCriterion() {
        Player target = null;
        int min = Integer.MAX_VALUE;
        for (Player p : getGame().getActivePlayers()) {
            int crewMembers = p.getController().getCabins().stream()
                    .mapToInt(c -> c.getCrew().size()).sum();
            if (crewMembers < min) {
                target = p;
                min = crewMembers;
            }
            getGame().nextTurn();
        }
        if (target != null) {
            getGame().getTurn().add(target);
            switch (getLevel()) {
                case FIRST_FLIGHT, ONE -> {
                    removeFlightDays(getGame(), target);
                    getGame().resetTurn();
                    newTurnStart();
                }
                case TWO -> {
                    fireShots(target);
                }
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
            getGame().getTurn().add(target);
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
            getGame().getTurn().add(target);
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

    private void startEngineActivation(){
        // Check if all Players have been checked
        if (getGame().getTurn().isEmpty()){
            enginePowerCriterion();
            return;
        }
        Player current = getGame().getTurn().getFirst();
        // If current-player hasn't batteries/engines to activate -> skip activation
        if (!current.getController().getBatteryUnits().isEmpty() && current.getController().getEngines().stream()
                .anyMatch(e -> e.getRequiredCharge() > 0)) {
            registerAction(current, "activate-engines", this::activateEngines, ComponentChoice[].class, String.class);
        }
        else {
            //Salta l'attivazione cannoni doppi se non ho motori doppi o batterie per attivarli
            getGame().nextTurn();
            if (getGame().getTurn().isEmpty()) {
                enginePowerCriterion();
            } else {
                startEngineActivation();
            }
        }
    }

    private void startCannonActivation(){
        if (getGame().getTurn().isEmpty()){
            firepowerCriterion();
            return;
        }
        Player current = getGame().getTurn().getFirst();
        if (!current.getController().getBatteryUnits().isEmpty() && current.getController().getCannons().stream()
                .anyMatch(e -> e.getRequiredCharge() > 0)) {
            registerAction(current, "activate-cannons", this::activateCannons, ComponentChoice[].class, String.class);
        }
        else {
            //Salta l'attivazione cannoni doppi se non cannoni doppi o batterie per attivarli
            getGame().nextTurn();
            if (getGame().getTurn().isEmpty()) {
                enginePowerCriterion();
            } else {
                startEngineActivation();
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
            registerAction(p,
                    "resources-transaction",
                    this::resourcesTransactionRevoked,
                    ResourceTransaction[].class,
                    String.class);
        }
    }

    private Message<String> resourcesTransactionRevoked(VirtualView virtualView, ResourceTransaction[] resourceTransactions) {
        Player p = getGame().getTurn().getFirst();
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
        cannonsToActivate.clear();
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
        registerAction(p,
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
        startCannonActivation();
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
        registerAction(p,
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
        startEngineActivation();
        return new Message<>(ServerMessageType.ACK, "");
    }

    private void fireShots(Player p) {
        shotsFired = 0;
        registerAction(p, "throw-dice", this::throwDice, Object.class, Integer[].class);
    }

    private Message<Integer[]> throwDice(VirtualView virtualView, Object body) {
        Player p = getGame().getTurn().getFirst();
        p.getUser().getVirtualView().getDispatcher().clear(getCardActionBaseName());
        Integer[] diceValues = new Integer[2];
        for (int i = 0; i < diceValues.length; i++) {
            diceValues[i] = p.getController().throwDice();
        }
        incomingFire.get(shotsFired).setFile(Arrays.stream(diceValues).mapToInt((d) -> d).sum());
        if (!getGame().getTurn().isEmpty()) {
            Player current = getGame().getTurn().getFirst();
            if (!current.getController().getBatteryUnits().isEmpty() &&
                    !current.getController().getShields().isEmpty()) {
                registerAction(current, "activate-shields", this::activateShields, ComponentChoice[].class, String.class);
            } else {
                //Salta l'attivazione scudi se non ho scudi o batterie per attivarli
                resourcesTransactionShields(virtualView, null);
            }
        }
        return new Message<>("dice", diceValues);
    }

    private Message<String> activateShields(VirtualView virtualView, ComponentChoice[] shieldsChosen) {
        shieldsToActivate.clear();
        Player p = getGame().getTurn().getFirst();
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
            return resourcesTransactionShields(virtualView, null);
        }
        registerAction(p,
                "resources-transaction",
                this::resourcesTransactionShields,
                ResourceTransaction[].class,
                String.class);
        return new Message<>(ServerMessageType.ACK, "");
    }

    private Message<String> resourcesTransactionShields(VirtualView virtualView, ResourceTransaction[] resourceTransactions) {
        Player p = getGame().getTurn().getFirst();
        if (resourceTransactions == null) {
            resourceTransactions = new ResourceTransaction[0];
        }
        if (!p.getController().storeResources(Arrays.stream(resourceTransactions).toList())) {
            return new Message<>(ServerMessageType.ERROR, "Storing resources failed");
        }
        if (shotsFired < 0 || shotsFired >= incomingFire.size()) {
            return new Message<>(ServerMessageType.ERROR, "Can't perform this operation");
        }
        p.getController().getShields().forEach(s -> {
            if (s.isAlwaysActive() ||
                    shieldsToActivate.stream().anyMatch((c) -> s.getRow().equals(c.getRow()) && s.getColumn().equals(c.getColumn()))) {
                s.setActive(true);
            }
        });
        incomingFire.get(shotsFired).fire(p, getGame().getLevel());
        for (Shield s : p.getController().getShields()) {
            s.setActive(false);
        }
        shotsFired++;
        shieldsToActivate.clear();
        virtualView.getDispatcher().clear(getCardActionBaseName());
        if (shotsFired < incomingFire.size()) {
            if (!getGame().getTurn().isEmpty()) {
                registerAction(p, "throw-dice", this::throwDice, Object.class, Integer[].class);
            }
        }
        else {
            getGame().nextTurn();
            newTurnStart();
        }
        return new Message<>(ServerMessageType.ACK, "");
    }
}

