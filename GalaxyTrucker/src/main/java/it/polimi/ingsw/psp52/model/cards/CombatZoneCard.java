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
    public synchronized void discover(Game game) {
        super.discover(game);
        if (game.getActivePlayers().size() == 1) {
            game.getController().nextGamePhase();
            return;
        }
        cardLine = 0;
        newTurnStart();
    }

    /**
     * Starts a new turn for the current player registering the appropriate handler based on the combat zone's current {@code line}.
     * If there are no more players or lines, goes to the next game phase.
     */
    private synchronized void newTurnStart() {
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
            getGame().getController().sortPlayersByPosition(getGame().getActivePlayers());
            getGame().resetTurn();
        }

        if (getGame().getTurn().isEmpty()) {
            // Non ci sono giocatori attivi -> termino la carta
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
        getGame().updateSerial();
    }

    /**
     * Evaluates which player has the least crew members and applies the corresponding penalty.
     */
    private synchronized void crewCriterion() {
        Player target = null;
        int min = Integer.MAX_VALUE;
        for (Player p : getGame().getActivePlayers()) {
            int crewMembers = p.getSpaceship().getCabins().stream()
                    .mapToInt(c -> c.getCrew().size()).sum();
            if (crewMembers < min) {
                target = p;
                min = crewMembers;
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

    /**
     * Evaluates which player has the least engine power and applies the corresponding penalty.
     */
    private synchronized void enginePowerCriterion() {
        int min = Integer.MAX_VALUE;
        Player target = null;
        for (Player p : getGame().getActivePlayers()) {
            int enginePower = p.getSpaceship().getEngines().stream().mapToInt(Engine::getEnginePower).sum();
            if (enginePower > 0) {
                Crew brownAlien = new Crew(CrewType.BROWN_ALIEN);
                enginePower += brownAlien.count(p) * 2;
            }
            if (enginePower < min) {
                target = p;
                min = enginePower;
            }
            p.getSpaceship().getEngines().forEach((e) -> e.setActive(false));
        }
        if (target != null) {
            getGame().getTurn().add(target);
            removeResource(target);
        }
    }

    /**
     * Evaluates which player has the least firepower and applies the corresponding penalty.
     */
    private synchronized void firepowerCriterion() {
        double min = Float.MAX_VALUE;
        Player target = null;
        for (Player p : getGame().getActivePlayers()) {
            double firepower = p.getSpaceship().getCannons().stream().mapToDouble(Cannon::getFirepower).sum();
            if (firepower > 0) {
                Crew purpleAlien = new Crew(CrewType.PURPLE_ALIEN);
                firepower += purpleAlien.count(p) * 2;
            }
            if (firepower < min) {
                target = p;
                min = firepower;
            }
            p.getSpaceship().getCannons().forEach((c) -> c.setActive(false));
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

    /**
     * Registers the engines' activation handler for the current player.
     * If the turn is empty, calls {@link CombatZoneCard#enginePowerCriterion()} to compare the engine power.
     */
    private synchronized void startEngineActivation() {
        for (Player p : getGame().getPlayers()) {
            p.setPlayerPhase(PlayerPhase.WAITING);
        }
        if (getGame().getTurn().isEmpty()){
            enginePowerCriterion();
            return;
        }
        Player current = getGame().getTurn().getFirst();
        current.setPlayerPhase(PlayerPhase.ACTIVATING);
        registerAction(current, "activate-components", this::activateEngines, ComponentChoice[].class, Void.class);
        if (current.getUser().getVirtualView().isInactive()) {
            actionAutoplay(current);
        }
        getGame().updateSerial();
    }

    /**
     * Registers the cannons' activation handler for the current player.
     * If the turn is empty, calls {@link CombatZoneCard#firepowerCriterion()} to compare the firepower.
     */
    private synchronized void startCannonActivation() {
        for (Player p : getGame().getPlayers()) {
            p.setPlayerPhase(PlayerPhase.WAITING);
        }
        if (getGame().getTurn().isEmpty()){
            firepowerCriterion();
            return;
        }
        Player current = getGame().getTurn().getFirst();
        current.setPlayerPhase(PlayerPhase.ACTIVATING);
        registerAction(current, "activate-components", this::activateCannons, ComponentChoice[].class, Void.class);
        if (current.getUser().getVirtualView().isInactive()) {
            actionAutoplay(current);
        }
        getGame().updateSerial();
    }

    /**
     * Removes the flight days from the given player
     * @param game              current game where this card is played
     * @param p                 player to remove flight days from
     */
    private synchronized void removeFlightDays(Game game, Player p) {
        game.changePosition(p, -flightDays);
    }

    /**
     * Computes which resources to remove, revokes them from the player and registers the transactions handler.
     * @param p                 player to remove resources from
     */
    private synchronized void removeResource(Player p) {
        p.getUser().getVirtualView().getDispatcher().clear(getCardActionBaseName());
        Resource removedResource = null;
        switch (getLevel()) {
            case FIRST_FLIGHT, ONE -> removedResource = new Crew(CrewType.ANY);
            case TWO -> removedResource = new Good(GoodType.RED);
        }
        if (removedResource != null) {
            removedResource.revoke(p, resourceLost);
            p.setPlayerPhase(PlayerPhase.LOADING);
            registerAction(p,
                    "resources-transaction",
                    this::resourcesTransactionRevoked,
                    ResourceTransaction[].class,
                    Void.class);
            if (!p.isConnected()) {
                actionAutoplay(p);
            }
            getGame().updateSerial();
        }
    }

    /**
     * Handles the client's resources transactions if the player came last for the corresponding criterion. Then passes on to the next turn.
     * @param virtualView               virtual view of the caller
     * @param resourceTransactions      the client's transactions
     * @return                          a message with type {@link ServerMessageType#ACK} if the transactions have been validated,
     *                                  otherwise a message with type {@link ServerMessageType#ERROR} and description of the issue
     */
    private synchronized Message<Void> resourcesTransactionRevoked(VirtualView virtualView, ResourceTransaction[] resourceTransactions) {
        Player p = virtualView.getUser().getPlayer();
        if (resourceTransactions == null) {
            resourceTransactions = new ResourceTransaction[0];
        }
        if (!p.getController().storeResources(Arrays.stream(resourceTransactions).toList())) {
            return new Message<>(ServerMessageType.ERROR, "Storing resources failed", null);
        }
        if (new Crew(CrewType.HUMAN).count(p) == 0) {
            p.abandonTrip();
        }
        virtualView.getDispatcher().clear(getCardActionBaseName());
        getGame().nextTurn();
        newTurnStart();
        return new Message<>(ServerMessageType.ACK, null);
    }

    /**
     * Handles the client's decision to activate cannons to increase the firepower.
     * If the activations are valid and the player has enough batteries, registers the handler for the batteries' transaction.
     * If the player doesn't need to remove batteries,
     * applies directly {@link CombatZoneCard#resourcesTransactionCannons(VirtualView, ResourceTransaction[])}.
     * @param virtualView       virtual view of the caller
     * @param cannonsChosen     the client's choices
     * @return                  a message with type {@link ServerMessageType#ACK} if the activations were successful,
     *                          otherwise a message with type {@link ServerMessageType#ERROR} and description of the issue
     */
    private synchronized Message<Void> activateCannons(VirtualView virtualView, ComponentChoice[] cannonsChosen) {
        cannonsToActivate.clear();
        Player p = virtualView.getUser().getPlayer();
        if (cannonsChosen == null) {
            cannonsChosen = new ComponentChoice[0];
        }
        int totalCharge = 0;
        for (ComponentChoice choice : cannonsChosen) {
            if (choice.row() < 0 || choice.row() >= p.getSpaceship().getTiles().length
                    || choice.col() < 0 || choice.col() >= p.getSpaceship().getTiles()[choice.row()].length) {
                return new Message<>(ServerMessageType.ERROR, "Positions out of bounds", null);
            }
            Component component = p.getSpaceship().getTiles()[choice.row()][choice.col()].getComponent();
            if (component == null) {
                return new Message<>(ServerMessageType.ERROR, "Component not found", null);
            }
            ComponentVisitor cv = new CannonVisitor();
            if (!cv.visit(component)) {
                return new Message<>(ServerMessageType.ERROR, "Component is not a cannon", null);
            }
            Cannon cannon = (Cannon) component;
            cannonsToActivate.add(cannon);
            totalCharge += cannon.getRequiredCharge();
        }
        Battery battery = new Battery();
        if (totalCharge > battery.count(p)) {
            return new Message<>(ServerMessageType.ERROR, "Not enough batteries", null);
        }
        battery.revoke(p, totalCharge);
        p.setPlayerPhase(PlayerPhase.LOADING);
        if (p.getRevokedResources().isEmpty()) {
            // Nothing to activate, proceed directly to next function
            return resourcesTransactionCannons(virtualView, null);
        }
        registerAction(p,
                "resources-transaction",
                this::resourcesTransactionCannons,
                ResourceTransaction[].class,
                Void.class);
        if (!p.isConnected()) {
            actionAutoplay(p);
        }
        getGame().updateSerial();
        return new Message<>(ServerMessageType.ACK, null);
    }

    /**
     * Handles the client's batteries transactions, then returns to the {@link CombatZoneCard#startCannonActivation()} method.
     * @param virtualView               virtual view of the caller
     * @param resourceTransactions      the client's transactions
     * @return                          a message with type {@link ServerMessageType#ACK} if the transactions have been validated,
     *                                  otherwise a message with type {@link ServerMessageType#ERROR} and description of the issue
     */
    private synchronized Message<Void> resourcesTransactionCannons(VirtualView virtualView, ResourceTransaction[] resourceTransactions) {
        Player p = virtualView.getUser().getPlayer();
        if (resourceTransactions == null) {
            resourceTransactions = new ResourceTransaction[0];
        }
        if (!p.getController().storeResources(Arrays.stream(resourceTransactions).toList())) {
            return new Message<>(ServerMessageType.ERROR, "Storing resources failed", null);
        }
        p.getSpaceship().getCannons().forEach(c -> {
            if (c.isAlwaysActive() ||
                    cannonsToActivate.stream().anyMatch((c2) -> c.getRow().equals(c2.getRow()) && c.getColumn().equals(c2.getColumn()))) {
                c.setActive(true);
            }
        });
        cannonsToActivate.clear();
        virtualView.getDispatcher().clear(getCardActionBaseName());
        getGame().nextTurn();
        startCannonActivation();
        return new Message<>(ServerMessageType.ACK, null);
    }

    /**
     * Handles the client's decision to activate engines to increase the firepower.
     * If the activations are valid and the player has enough batteries, registers the handler for the batteries' transaction.
     * If the player doesn't need to remove batteries,
     * applies directly {@link CombatZoneCard#resourcesTransactionCannons(VirtualView, ResourceTransaction[])}.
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
                return new Message<>(ServerMessageType.ERROR, "Component is not an engine", null);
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
        p.setPlayerPhase(PlayerPhase.LOADING);
        if (p.getRevokedResources().isEmpty()) {
            // Nothing to activate, proceed directly to next function
            return resourcesTransactionEngines(virtualView, null);
        }
        registerAction(p,
                "resources-transaction",
                this::resourcesTransactionEngines,
                ResourceTransaction[].class,
                Void.class);
        if (!p.isConnected()) {
            actionAutoplay(p);
        }
        getGame().updateSerial();
        return new Message<>(ServerMessageType.ACK, null);
    }

    /**
     * Handles the client's batteries transactions, then returns to the {@link CombatZoneCard#startEngineActivation()} method.
     * @param virtualView               virtual view of the caller
     * @param resourceTransactions      the client's transactions
     * @return                          a message with type {@link ServerMessageType#ACK} if the transactions have been validated,
     *                                  otherwise a message with type {@link ServerMessageType#ERROR} and description of the issue
     */
    private synchronized Message<Void> resourcesTransactionEngines(VirtualView virtualView, ResourceTransaction[] resourceTransactions) {
        Player p = virtualView.getUser().getPlayer();
        if (resourceTransactions == null) {
            resourceTransactions = new ResourceTransaction[0];
        }
        if (!p.getController().storeResources(Arrays.stream(resourceTransactions).toList())) {
            return new Message<>(ServerMessageType.ERROR, "Storing resources failed", null);
        }
        p.getSpaceship().getEngines().forEach(e -> {
            if (e.isAlwaysActive() ||
                    enginesToActivate.stream().anyMatch((e2) -> e.getRow().equals(e2.getRow()) && e.getColumn().equals(e2.getColumn()))) {
                e.setActive(true);
            }
        });
        enginesToActivate.clear();
        virtualView.getDispatcher().clear(getCardActionBaseName());
        getGame().nextTurn();
        startEngineActivation();
        return new Message<>(ServerMessageType.ACK, null);
    }

    /**
     * Initializes the procedure to fire shots to the last player's spaceship.
     */
    private synchronized void fireShots(Player p) {
        shotsFired = 0;
        p.setPlayerPhase(PlayerPhase.THROWING);
        getGame().clearDiceValues();
        registerAction(p, "throw-dice", this::throwDice, Void.class, Void.class);
        if (!p.isConnected()) {
            actionAutoplay(p);
        }
        getGame().updateSerial();
    }

    /**
     * Throws the dice to set the shot's file.
     * @param virtualView               virtual view of the caller
     * @param body                      needs to be null
     * @return                          a message with type {@link ServerMessageType#ACK}
     */
    private synchronized Message<Void> throwDice(VirtualView virtualView, Object body) {
        Player p = virtualView.getUser().getPlayer();
        p.getUser().getVirtualView().getDispatcher().clear(getCardActionBaseName());
        getGame().getController().throwDice();
        incomingFire.get(shotsFired).setFile(Arrays.stream(getGame().getDiceValues()).mapToInt((d) -> d).sum());
        p.setPlayerPhase(PlayerPhase.ACTIVATING);
        registerAction(p,
                "activate-components",
                this::activateShields,
                ComponentChoice[].class,
                Void.class);
        if (!p.isConnected()) {
            actionAutoplay(p);
        }
        getGame().updateSerial();
        return new Message<>(ServerMessageType.ACK, null);
    }

    /**
     * Handles the client's decision to activate shields.
     * If the activations are valid and the player has enough batteries, registers the handler for the batteries' transaction.
     * If the player doesn't need to remove batteries,
     * applies directly {@link CombatZoneCard#resourcesTransactionShields(VirtualView, ResourceTransaction[])}.
     * @param virtualView       virtual view of the caller
     * @param shieldsChosen     the client's choices
     * @return                  a message with type {@link ServerMessageType#ACK} if the activations were successful,
     *                          otherwise a message with type {@link ServerMessageType#ERROR} and description of the issue
     */
    private synchronized Message<Void> activateShields(VirtualView virtualView, ComponentChoice[] shieldsChosen) {
        shieldsToActivate.clear();
        Player p = virtualView.getUser().getPlayer();
        if (shieldsChosen == null) {
            shieldsChosen = new ComponentChoice[0];
        }
        int totalCharge = 0;
        for (ComponentChoice choice : shieldsChosen) {
            if (choice.row() < 0 || choice.row() >= p.getSpaceship().getTiles().length
                    || choice.col() < 0 || choice.col() >= p.getSpaceship().getTiles()[choice.row()].length) {
                return new Message<>(ServerMessageType.ERROR, "Positions out of bounds", null);
            }
            Component component = p.getSpaceship().getTiles()[choice.row()][choice.col()].getComponent();
            if (component == null) {
                return new Message<>(ServerMessageType.ERROR, "Component not found", null);
            }
            ComponentVisitor cv = new ShieldVisitor();
            if (!cv.visit(component)) {
                return new Message<>(ServerMessageType.ERROR, "Component selected is not a shield", null);
            }
            Shield shield = (Shield) component;
            shieldsToActivate.add(shield);
            totalCharge += shield.getRequiredCharge();
        }
        Battery battery = new Battery();
        if (totalCharge > battery.count(p)) {
            return new Message<>(ServerMessageType.ERROR, "Not enough batteries", null);
        }
        battery.revoke(p, totalCharge);
        p.setPlayerPhase(PlayerPhase.LOADING);
        if (p.getRevokedResources().isEmpty()) {
            // Nothing to activate, proceed directly to next function
            return resourcesTransactionShields(virtualView, null);
        }
        registerAction(p,
                "resources-transaction",
                this::resourcesTransactionShields,
                ResourceTransaction[].class,
                Void.class);
        if (!p.isConnected()) {
            actionAutoplay(p);
        }
        getGame().updateSerial();
        return new Message<>(ServerMessageType.ACK, null);
    }

    /**
     * Handles the client's batteries transactions, fires the shot and registers the proper handler.
     * @param virtualView               virtual view of the caller
     * @param resourceTransactions      the client's transactions
     * @return                          a message with type {@link ServerMessageType#ACK} if the transactions have been validated,
     *                                  otherwise a message with type {@link ServerMessageType#ERROR} and description of the issue
     */
    private synchronized Message<Void> resourcesTransactionShields(VirtualView virtualView, ResourceTransaction[] resourceTransactions) {
        Player p = virtualView.getUser().getPlayer();
        if (resourceTransactions == null) {
            resourceTransactions = new ResourceTransaction[0];
        }
        if (!p.getController().storeResources(Arrays.stream(resourceTransactions).toList())) {
            return new Message<>(ServerMessageType.ERROR, "Storing resources failed", null);
        }
        if (shotsFired < 0 || shotsFired >= incomingFire.size()) {
            return new Message<>(ServerMessageType.ERROR, "Can't perform this operation", null);
        }
        p.getSpaceship().getShields().forEach(s -> {
            if (s.isAlwaysActive() ||
                    shieldsToActivate.stream().anyMatch((c) -> s.getRow().equals(c.getRow()) && s.getColumn().equals(c.getColumn()))) {
                s.setActive(true);
            }
        });
        incomingFire.get(shotsFired).fire(p, getGame().getLevel());
        for (Shield s : p.getSpaceship().getShields()) {
            s.setActive(false);
        }
        shotsFired++;
        shieldsToActivate.clear();
        virtualView.getDispatcher().clear(getCardActionBaseName());
        List<Spaceship> spaceshipPieces = p.getSpaceship().getSpaceshipPieces(p, true);
        p.setSpaceshipPieces(spaceshipPieces);
        if (spaceshipPieces.size() > 1) {
            p.setPlayerPhase(PlayerPhase.SPACESHIP);
            registerAction(p,
                    "spaceship/choose",
                    this::chooseSpaceship,
                    Integer.class,
                    Void.class);
            if (!p.isConnected()) {
                actionAutoplay(p);
            }
        }
        else if (shotsFired < incomingFire.size()) {
            p.setPlayerPhase(PlayerPhase.THROWING);
            getGame().clearDiceValues();
            registerAction(p, "throw-dice", this::throwDice, Void.class, Void.class);
            if (!p.isConnected()) {
                actionAutoplay(p);
            }
            getGame().updateSerial();
        }
        else {
            getGame().nextTurn();
            newTurnStart();
        }
        return new Message<>(ServerMessageType.ACK, null);
    }

    /**
     * Handles the client's spaceship's piece choice, then either fires the next shot or goes to the next turn.
     * @param virtualView               virtual view of the caller
     * @param index                     the client's chosen spaceship's index
     * @return                          a message with type {@link ServerMessageType#ACK} if the choice was valid,
     *                                  otherwise a message with type {@link ServerMessageType#ERROR} and description of the issue
     */
    private synchronized Message<Void> chooseSpaceship(VirtualView virtualView, Integer index) {
        Player p = virtualView.getUser().getPlayer();
        List<Spaceship> spaceshipPieces = p.getSpaceshipPieces();
        if (index == null || index < 0 || index >= spaceshipPieces.size()) {
            return new Message<>(ServerMessageType.ERROR, "Invalid index", null);
        }
        p.setSpaceship(spaceshipPieces.get(index));
        if (shotsFired < incomingFire.size()) {
            p.setPlayerPhase(PlayerPhase.THROWING);
            getGame().clearDiceValues();
            registerAction(p, "throw-dice", this::throwDice, Void.class, Void.class);
            if (!p.isConnected()) {
                actionAutoplay(p);
            }
            getGame().updateSerial();
        }
        else {
            getGame().nextTurn();
            newTurnStart();
        }
        return new Message<>(ServerMessageType.ACK, null);
    }
}

