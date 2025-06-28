package it.polimi.ingsw.psp52.model;

import it.polimi.ingsw.psp52.controller.server.GameController;
import it.polimi.ingsw.psp52.model.cards.Card;
import it.polimi.ingsw.psp52.model.components.*;
import it.polimi.ingsw.psp52.model.resources.*;
import it.polimi.ingsw.psp52.util.generators.*;
import it.polimi.ingsw.psp52.view.messages.dto.GameResults;

import java.io.Serializable;
import java.util.*;

public class Game implements Serializable {
    private static long gamesCreated = 0;

    private final long gameId;
    private final String gameName;
    private GamePhase phase;
    private final GameLevel level;
    private final List<Player> players;
    private List<Player> activePlayers;
    private List<Player> abandonedPlayers;
    private Component[] components;
    private List<Good> goods;
    private List<Deck> piles;
    private Board board;
    private List<Player> turn;
    private Card discoveredCard;
    private Integer[] diceValues;

    private long serial;

    private transient GameController controller;

    public Game(String gameName, GameLevel level) {
        this.gameId = gamesCreated++;
        this.gameName = gameName;
        this.phase = GamePhase.BEFORE_START;
        this.level = level;
        this.players = new ArrayList<>();
        this.activePlayers = new ArrayList<>();
        this.abandonedPlayers = new ArrayList<>();
        this.turn = new ArrayList<>();
        this.diceValues = new Integer[0];

        this.serial = 0;
    }

    public long getGameId() {
        return gameId;
    }

    public String getGameName() {
        return gameName;
    }

    public GamePhase getPhase() {
        return phase;
    }

    public void setPhase(GamePhase phase) {
        this.phase = phase;
    }

    public GameLevel getLevel() {
        return level;
    }

    public List<Player> getPlayers() {
        return players;
    }

    /**
     * If the game isn't full (4 players) adds the {@code player} to the game's {@code players} and {@code activePlayers}.
     * If the operation has been successful, calls {@link Game#updateSerial()}.
     * @param player                the player to add
     */
    public void addPlayer(Player player) {
        if (players.size() < 4) {
            players.add(player);
            activePlayers.add(player);
            updateSerial();
        }
    }

    /**
     * Removes the {@code player} to the game's {@code players}, {@code activePlayers}, {@code abandonedPlayers} and {@code turn},
     * then calls {@link Game#updateSerial()}.
     * @param player                the player to add
     */
    public void removePlayer(Player player) {
        players.remove(player);
        activePlayers.remove(player);
        abandonedPlayers.remove(player);
        turn.remove(player);
        updateSerial();
    }

    public List<Player> getActivePlayers() {
        return activePlayers;
    }

    public List<Player> getAbandonedPlayers() {
        return abandonedPlayers;
    }

    public Component[] getComponents() {
        return components;
    }

    public List<Good> getGoods() {
        return goods;
    }

    public List<Deck> getPiles() {
        return piles;
    }

    public Board getBoard() {
        return board;
    }

    public List<Player> getTurn() {
        return turn;
    }

    /**
     * If the {@code turn} isn't empty, removes the first player, effectively moving the turn to the next.
     */
    public void nextTurn() {
        if (!turn.isEmpty()) {
            turn.removeFirst();
        }
    }

    /**
     * Clears the {@code turn} and then adds all {@code activePlayers}.
     */
    public void resetTurn() {
        turn.clear();
        turn.addAll(activePlayers);
    }

    public Card getDiscoveredCard() {
        return discoveredCard;
    }

    public void setDiscoveredCard(Card discoveredCard) {
        this.discoveredCard = discoveredCard;
    }

    public Integer[] getDiceValues() {
        return diceValues;
    }

    /**
     * Clears {@code diceValues} to a default array.
     */
    public void clearDiceValues() {
        diceValues = new Integer[2];
    }

    public GameController getController() {
        return controller;
    }

    /**
     * If the game's {@code controller} is null, binds the parameter's {@code controller} to this game.
     * @param controller        the controller to bind
     */
    public void bindController(GameController controller) {
        if (this.controller == null) {
            this.controller = controller;
        }
    }

    public long getSerial() {
        return serial;
    }

    /**
     * Increments {@code serial} and calls {@link GameController#notifyUpdate()}
     */
    public void updateSerial() {
        serial++;
        controller.notifyUpdate();
    }

    /**
     * Prepares the game to the building phase: sets players' color, spaceships, piles, components and board.
     */
    public void startBuilding() {
        phase = GamePhase.SHIP_BUILD;

        activePlayers = new ArrayList<>();
        activePlayers.addAll(players);

        for (int i = 0; i < players.size(); i++) {
            players.get(i).setColor(PlayerColor.values()[i]);
        }

        Random random = new Random();

        for (Player player : activePlayers) {
            player.setSpaceship(SpaceshipsGenerator.generateSpaceship(level, player));
        }

        List<Component> components = new ArrayList<>(ComponentsGenerator.generateComponents());
        Collections.shuffle(components);
        // Randomly rotates components
        for (Component component : components) {
            //TODO:
            component.discover();
            for (int i = 0; i < random.nextInt(4); i++) {
                component.rotate(Direction.LEFT);
            }
        }
        this.components = components.toArray(new Component[0]);

        EnumMap<GameLevel, List<Card>> cardsByLevel = new EnumMap<>(GameLevel.class);
        for (GameLevel gameLevel : GameLevel.values()) {
            cardsByLevel.put(gameLevel, CardsGenerator.generateCards(gameLevel));
            Collections.shuffle(cardsByLevel.get(gameLevel));
        }

        piles = new ArrayList<>(4);
        switch (level) {
            case FIRST_FLIGHT -> {
                // One deck with just the cards given back by the generator
                Deck deck = new Deck();
                deck.addAll(cardsByLevel.get(GameLevel.FIRST_FLIGHT));
                piles.add(deck);
            }
            case ONE -> {
                // Four decks with two level 1 cards each
                EnumMap<GameLevel, Integer> sizeByLevel = new EnumMap<>(GameLevel.class);
                sizeByLevel.put(GameLevel.ONE, 2);
                for (int i = 0; i < 4; i++) {
                    Deck deck = new Deck();
                    for (GameLevel gameLevel : sizeByLevel.keySet()) {
                        if (sizeByLevel.get(gameLevel) != null) {
                            deck.addAll(cardsByLevel.get(gameLevel)
                                    .subList(i * sizeByLevel.get(gameLevel), (i + 1) * sizeByLevel.get(gameLevel)));
                        }
                    }
                    piles.add(deck);
                }
            }
            case TWO -> {
                EnumMap<GameLevel, Integer> sizeByLevel = new EnumMap<>(GameLevel.class);
                sizeByLevel.put(GameLevel.ONE, 1);
                sizeByLevel.put(GameLevel.TWO, 2);
                for (int i = 0; i < 4; i++) {
                    Deck deck = new Deck();
                    for (GameLevel gameLevel : sizeByLevel.keySet()) {
                        if (sizeByLevel.get(gameLevel) != null) {
                            deck.addAll(cardsByLevel.get(gameLevel)
                                    .subList(i * sizeByLevel.get(gameLevel), (i + 1) * sizeByLevel.get(gameLevel)));
                        }
                    }
                    piles.add(deck);
                }
            }
        }

        board = BoardsGenerator.generateBoard(level);
    }

    /**
     * If the {@code player}'s hand is empty and the index is of a valid component,
     * takes the corresponding component from {@code components} and places it in the player's hand.
     * @param player            the player taking the component
     * @param index             the index of the component to take
     * @return                  true if all operations were successful, false otherwise
     */
    public boolean takeComponent(Player player, int index) {
        if (player.getHand() == null && index >= 0 && index < components.length && components[index] != null) {
            Component component = components[index];
            component.discover();
            player.setHand(component);
            components[index] = null;
            return true;
        }
        return false;
    }

    /**
     * If the {@code player}'s hand isn't empty and the component in hand hasn't been reserved before,
     * takes the corresponding component from the hand and places it in the {@code components}.
     * @param player            the player returning the component
     * @return                  true if all operations were successful, false otherwise
     */
    public boolean returnComponent(Player player) {
        if (!(player.getHand() == null || player.getHand().isReserved())) {
            int firstFreeIndex = 0;
            while (firstFreeIndex < components.length && components[firstFreeIndex] != null) {
                firstFreeIndex++;
            }
            if (firstFreeIndex < components.length) {
                components[firstFreeIndex] = player.getHand();
                player.setHand(null);
                return true;
            }
        }
        return false;
    }

    /**
     * Places rocket for the {@code player} in the first free starting position on the {@code board}.
     * Also sets the player's position on the board.
     * @param player            the player to place
     * @return                  true if all operations were successful, false otherwise
     */
    public boolean placeRocket(Player player) {
        for (int i = 0; i < board.getStartPositions().length; i++) {
            int position = board.getStartPositions()[i];
            if (!board.getPath()[position].isOccupied()) {
                player.setPosition(position);
                board.getPath()[position].setOccupied(true);
                return true;
            }
        }
        return false;
    }

    /**
     * Tries to load the resources automatically onto the players' spaceships.
     * If it fails because there is a choice to make, fills the player's {@code granted resources}.
     */
    public boolean autoLoad() {
        boolean noPlayerIntervention = true;
        for (Player player : players) {
            // Places batteries automatically: no choice involved
            List<BatteryUnit> batteryUnits = player.getSpaceship().getBatteryUnits();
            for (BatteryUnit batteryUnit : batteryUnits) {
                for (int i = 0; i < batteryUnit.getMaxCapacity(); i++) {
                    batteryUnit.addBattery(new Battery(), i);
                }
            }

            // For crew, the cabins that can hold more than one crew type are filled manually
            List<Cabin> cabins = player.getSpaceship().getCabins();
            EnumMap<CrewType, Integer> crewToPlace = new EnumMap<>(CrewType.class);
            for (CrewType crewType : CrewType.values()) {
                crewToPlace.put(crewType, 0);
            }
            for (Cabin cabin : cabins) {
                if (cabin.canHouse().size() == 1) {
                    Crew crew = new Crew(cabin.canHouse().iterator().next());
                    for (int i = 0; i < cabin.getHousingSpace() / crew.getHousingSpace(); i++) {
                        cabin.addCrew(crew.copy(), i);
                    }
                }
                else {
                    player.setPlayerPhase(PlayerPhase.LOADING);
                    noPlayerIntervention = false;
                    for (CrewType crewType : cabin.canHouse()) {
                        Crew crew = new Crew(crewType);
                        for (int i = 0; i < cabin.getHousingSpace() / crew.getHousingSpace(); i++) {
                            crewToPlace.compute(
                                    crewType,
                                    (ct, quantity) -> ct == CrewType.HUMAN && quantity != null ? quantity + 1 : 1
                            );
                        }
                    }
                }
            }
            for (CrewType crewType : crewToPlace.keySet()) {
                Crew crew = new Crew(crewType);
                crew.grant(player, crewToPlace.get(crewType));
            }
        }
        return noPlayerIntervention;
    }

    /**
     * Prepares the game to the adventure phase: sorts players by position, sets {@code abandonedPlayers} and creates the deck.
     */
    public void startAdventure() {
        controller.sortPlayersByPosition(players);

        components = null;

        abandonedPlayers = new ArrayList<>();

        // Adds all cards to first pile
        for (int i = 1; i < piles.size(); i++) {
            piles.getFirst().addAll(piles.get(i).getCards());
        }
        piles.getFirst().shuffle(level);

        for (Player p : players) {
            p.getSpaceship().linkConnectors();
        }

        // TODO: check how many goods there are
        goods = new ArrayList<>(100);
        for (GoodType type : GoodType.values()) {
            for (int i = 0; i < 10; i++) {
                goods.add(new Good(type));
            }
        }

        turn = new ArrayList<>();
        turn.addAll(activePlayers);

        turn.getFirst().setPlayerPhase(PlayerPhase.IDLE);

        discoveredCard = null;

        diceValues = new Integer[2];
    }

    /**
     * Changes the position of the {@code player} according to the game rules.
     * @param player                the player to move
     * @param flightDays            the amount of flight days to move
     */
    public void changePosition(Player player, int flightDays) {
        if (flightDays != 0) {
            if (flightDays > 0) {
                increasePosition(player, flightDays);
            }
            else {
                decreasePosition(player, -flightDays);
            }
        }
    }

    /**
     * Changes the position of the {@code player} according to the game rules.
     * @param player                the player to move
     * @param flightDays            the amount of flight days to move forward
     */
    private void increasePosition(Player player, int flightDays) {
        int newPosition = player.getPosition();
        board.getPath()[player.getPosition()].setOccupied(false);
        int pathLength = board.getPath().length;
        for (int i = 0; i < flightDays; i++) {
            do {
                newPosition++;
                if (newPosition >= pathLength) {
                    newPosition -= pathLength;
                    player.setLap(player.getLap() + 1);
                }
            } while (board.getPath()[newPosition].isOccupied());
        }
        player.setPosition(newPosition);
        board.getPath()[player.getPosition()].setOccupied(true);
    }

    /**
     * Changes the position of the {@code player} according to the game rules.
     * @param player                the player to move
     * @param flightDays            the amount of flight days to move backwards
     */
    private void decreasePosition(Player player, int flightDays) {
        int newPosition = player.getPosition();
        board.getPath()[player.getPosition()].setOccupied(false);
        int pathLength = board.getPath().length;
        for (int i = 0; i < flightDays; i++) {
            do {
                newPosition--;
                if (newPosition < 0) {
                    newPosition += pathLength;
                    player.setLap(player.getLap() - 1);
                }
            } while (board.getPath()[newPosition].isOccupied());
        }
        player.setPosition(newPosition);
        board.getPath()[player.getPosition()].setOccupied(true);
    }

    /**
     * Generates the end of game statistics.
     */
    public GameResults[] endOfGame() {
        List<GameResults> results = new ArrayList<>();

        // Computes min exposed connectors
        int minExposedConnectors = Integer.MAX_VALUE;
        for (Player activePlayer : activePlayers) {
            int playerExposedConnectors = activePlayer.getSpaceship().countExposedConnectors();
            if (playerExposedConnectors < minExposedConnectors) {
                minExposedConnectors = playerExposedConnectors;
            }
        }
        controller.sortPlayersByPosition(players);
        for (int i = 0; i < players.size(); i++) {
            Player player = players.get(i);

            // Finish order
            int finishReward = 0;
            if (!player.hasAbandoned()) {
                finishReward = board.getFinishOrderReward()[i];
            }
            player.creditsTransaction(finishReward);

            // Sell goods
            int creditsForGoods = 0;
            List<Good> spaceshipGoods = player.getSpaceship().getCargoHolds().stream()
                    .flatMap(ch -> ch.getGoods().stream()).toList();
            for (Good good : spaceshipGoods) {
                creditsForGoods += good.getGoodType().getValue() * board.getGoodsValueMultiplier();
            }
            if (player.hasAbandoned()) {
                // If player has abandoned cut the goods' price in half
                creditsForGoods = Math.round(creditsForGoods * 1.0f / 2);
            }
            player.creditsTransaction(creditsForGoods);

            // Pay discarded components
            int discardedComponentsPenalty = player.getDiscardPile().size() * board.getLostComponentPenalty();
            player.creditsTransaction(discardedComponentsPenalty);

            int bestShipAward = 0;
            if (!player.hasAbandoned() && player.getSpaceship().countExposedConnectors() == minExposedConnectors) {
                bestShipAward = board.getBestShipAwardPoints();
            }
            player.creditsTransaction(bestShipAward);

            results.add(new GameResults(player, finishReward, creditsForGoods, bestShipAward, discardedComponentsPenalty, player.getCredits()));
        }
        results.sort((result1, result2) -> {
            int compareResult = Integer.compare(result2.totalCredits(), result1.totalCredits());
            if (compareResult == 0) {
                compareResult = Integer.compare(result2.player().getLap(), result1.player().getLap());
                if (compareResult == 0) {
                    compareResult = Integer.compare(result2.player().getPosition(), result1.player().getPosition());
                }
            }
            return compareResult;
        });

        activePlayers.clear();
        abandonedPlayers.clear();

        return results.toArray(GameResults[]::new);
    }
}
