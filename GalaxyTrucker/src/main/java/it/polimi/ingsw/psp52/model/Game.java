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

    public void addPlayer(Player player) {
        if (players.size() < 4) {
            players.add(player);
            activePlayers.add(player);
            updateSerial();
        }
    }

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

    public void nextTurn() {
        if (!turn.isEmpty()) {
            turn.removeFirst();
        }
    }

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

    public void clearDiceValues() {
        diceValues = new Integer[2];
    }

    public GameController getController() {
        return controller;
    }

    public void bindController(GameController controller) {
        if (this.controller == null) {
            this.controller = controller;
        }
    }

    public long getSerial() {
        return serial;
    }

    public void updateSerial() {
        serial++;
        controller.notifyUpdate();
    }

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

    public boolean autoLoad() {
        boolean noPlayerIntervention = true;
        for (Player player : activePlayers) {
            // Places batteries automatically: no choice involved
            List<BatteryUnit> batteryUnits = player.getController().getBatteryUnits();
            for (BatteryUnit batteryUnit : batteryUnits) {
                for (int i = 0; i < batteryUnit.getMaxCapacity(); i++) {
                    batteryUnit.addBattery(new Battery(), i);
                }
            }

            // For crew, the cabins that can hold more than one crew type are filled manually
            List<Cabin> cabins = player.getController().getCabins();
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

    public GameResults[] endOfGame() {
        List<GameResults> results = new ArrayList<>();

        // Computes min exposed connectors
        int minExposedConnectors = Integer.MAX_VALUE;
        for (Player activePlayer : activePlayers) {
            int playerExposedConnectors = activePlayer.getController().countExposedConnectors();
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
            List<Good> spaceshipGoods = player.getController().getCargoHolds().stream()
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
            if (!player.hasAbandoned() && player.getController().countExposedConnectors() == minExposedConnectors) {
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
