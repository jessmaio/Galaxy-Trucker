package it.polimi.ingsw.psp52.model;

import it.polimi.ingsw.psp52.model.cards.*;
import it.polimi.ingsw.psp52.model.components.*;
import it.polimi.ingsw.psp52.model.resources.Good;
import it.polimi.ingsw.psp52.model.resources.GoodType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GameTest {
    Game game;
    List<Player> players;
    List<Component> components;
    List<Good> goods;
    List<Card> cards;
    Board board;

    @BeforeEach
    void setUp() {
        players = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            players.add(new Player(new User(i, "TestUser" + i, "TestPassword" + i), PlayerColor.values()[i]));
        }
        
        BoardPosition[] path = new BoardPosition[24];
        for (int i = 0; i < path.length; i++) {
            path[i] = new BoardPosition(i, i * 2, i * 3);
        }
        BoardPosition[] hourglassSlots = new BoardPosition[3];
        for (int i = 0; i < hourglassSlots.length; i++) {
            hourglassSlots[i] = new BoardPosition(i * 2, i * 4, i * 6);
        }
        board = new Board(path, new int[]{ 4, 2, 1, 0 }, hourglassSlots, new int[]{ 8, 6, 4, 2 }, 4, 1, -1, "");
        
        components = new ArrayList<>();
        Connector noneConnector = new Connector(ConnectorType.NONE);
        Connector singleConnector = new Connector(ConnectorType.SINGLE);
        Connector doubleConnector = new Connector(ConnectorType.DOUBLE);
        Connector universalConnector = new Connector(ConnectorType.UNIVERSAL);
        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, noneConnector);
        connectors.put(Direction.DOWN, noneConnector);
        connectors.put(Direction.LEFT, singleConnector);
        connectors.put(Direction.RIGHT, doubleConnector);
        components.add(new Cannon("", Direction.UP, connectors, new EnumMap<>(Direction.class), 1));
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, singleConnector);
        connectors.put(Direction.DOWN, singleConnector);
        connectors.put(Direction.LEFT, doubleConnector);
        connectors.put(Direction.RIGHT, doubleConnector);
        components.add(new Cabin("", Direction.UP, connectors, "Standard", 2));
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, noneConnector);
        connectors.put(Direction.DOWN, singleConnector);
        connectors.put(Direction.LEFT, noneConnector);
        connectors.put(Direction.RIGHT, noneConnector);
        components.add(new Cannon("", Direction.UP, connectors, new EnumMap<>(Direction.class), 1));
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, noneConnector);
        connectors.put(Direction.DOWN, noneConnector);
        connectors.put(Direction.LEFT, noneConnector);
        connectors.put(Direction.RIGHT, doubleConnector);
        components.add(new Engine("", Direction.LEFT, connectors, 2, 1));
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, noneConnector);
        connectors.put(Direction.DOWN, noneConnector);
        connectors.put(Direction.LEFT, universalConnector);
        connectors.put(Direction.RIGHT, singleConnector);
        components.add(new Cabin("", Direction.UP, connectors, "Standard", 2));
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, universalConnector);
        connectors.put(Direction.DOWN, universalConnector);
        connectors.put(Direction.LEFT, universalConnector);
        connectors.put(Direction.RIGHT, universalConnector);
        components.add(new Cabin("", Direction.UP, connectors, "Central", 2));
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, singleConnector);
        connectors.put(Direction.DOWN, singleConnector);
        connectors.put(Direction.LEFT, doubleConnector);
        connectors.put(Direction.RIGHT, doubleConnector);
        components.add(new Shield("", Direction.UP, connectors, new EnumMap<>(Direction.class), 1));
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, noneConnector);
        connectors.put(Direction.DOWN, noneConnector);
        connectors.put(Direction.LEFT, universalConnector);
        connectors.put(Direction.RIGHT, noneConnector);
        components.add(new Engine("", Direction.DOWN, connectors, 1, 0));
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, singleConnector);
        connectors.put(Direction.DOWN, singleConnector);
        connectors.put(Direction.LEFT, noneConnector);
        connectors.put(Direction.RIGHT, noneConnector);
        components.add(new CargoHold("", Direction.UP, connectors, "Standard", 3));
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, noneConnector);
        connectors.put(Direction.DOWN, noneConnector);
        connectors.put(Direction.LEFT, noneConnector);
        connectors.put(Direction.RIGHT, singleConnector);
        components.add(new Cannon("", Direction.UP, connectors, new EnumMap<>(Direction.class), 0));
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, noneConnector);
        connectors.put(Direction.DOWN, noneConnector);
        connectors.put(Direction.LEFT, universalConnector);
        connectors.put(Direction.RIGHT, universalConnector);
        components.add(new CargoHold("", Direction.UP, connectors, "Special", 1));
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, universalConnector);
        connectors.put(Direction.DOWN, doubleConnector);
        connectors.put(Direction.LEFT, universalConnector);
        connectors.put(Direction.RIGHT, singleConnector);
        components.add(new SewerPipes("", Direction.UP, connectors));
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, noneConnector);
        connectors.put(Direction.DOWN, noneConnector);
        connectors.put(Direction.LEFT, singleConnector);
        connectors.put(Direction.RIGHT, noneConnector);
        components.add(new Cannon("", Direction.RIGHT, connectors, new EnumMap<>(Direction.class), 0));
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, singleConnector);
        connectors.put(Direction.DOWN, noneConnector);
        connectors.put(Direction.LEFT, noneConnector);
        connectors.put(Direction.RIGHT, singleConnector);
        components.add(new Engine("", Direction.DOWN, connectors, 1, 0));
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, noneConnector);
        connectors.put(Direction.DOWN, noneConnector);
        connectors.put(Direction.LEFT, universalConnector);
        connectors.put(Direction.RIGHT, noneConnector);
        components.add(new Cabin("", Direction.DOWN, connectors, "Standard", 1));
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, singleConnector);
        connectors.put(Direction.DOWN, noneConnector);
        connectors.put(Direction.LEFT, noneConnector);
        connectors.put(Direction.RIGHT, doubleConnector);
        components.add(new Engine("", Direction.DOWN, connectors, 2, 1));
        connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, noneConnector);
        connectors.put(Direction.DOWN, noneConnector);
        connectors.put(Direction.LEFT, universalConnector);
        connectors.put(Direction.RIGHT, noneConnector);
        components.add(new BatteryUnit("", Direction.UP, connectors, 2));

        goods = List.of(
                new Good(GoodType.RED),
                new Good(GoodType.RED),
                new Good(GoodType.RED),
                new Good(GoodType.RED),
                new Good(GoodType.RED),
                new Good(GoodType.RED),
                new Good(GoodType.RED),
                new Good(GoodType.RED),
                new Good(GoodType.RED),
                new Good(GoodType.RED),
                new Good(GoodType.YELLOW),
                new Good(GoodType.YELLOW),
                new Good(GoodType.YELLOW),
                new Good(GoodType.YELLOW),
                new Good(GoodType.YELLOW),
                new Good(GoodType.YELLOW),
                new Good(GoodType.YELLOW),
                new Good(GoodType.YELLOW),
                new Good(GoodType.YELLOW),
                new Good(GoodType.YELLOW),
                new Good(GoodType.GREEN),
                new Good(GoodType.GREEN),
                new Good(GoodType.GREEN),
                new Good(GoodType.GREEN),
                new Good(GoodType.GREEN),
                new Good(GoodType.GREEN),
                new Good(GoodType.GREEN),
                new Good(GoodType.GREEN),
                new Good(GoodType.GREEN),
                new Good(GoodType.GREEN),
                new Good(GoodType.BLUE),
                new Good(GoodType.BLUE),
                new Good(GoodType.BLUE),
                new Good(GoodType.BLUE),
                new Good(GoodType.BLUE),
                new Good(GoodType.BLUE),
                new Good(GoodType.BLUE),
                new Good(GoodType.BLUE),
                new Good(GoodType.BLUE),
                new Good(GoodType.BLUE)
        );

        cards = List.of(
                new SlaversCards("Slavers", "", GameLevel.ONE, 1, 6, 5, 3),
                new OpenSpaceCard("Open Space", "", GameLevel.TWO),
                new MeteorsCard("Meteors", "", GameLevel.TWO, List.of(
                        new IncomingFire(IncomingFireType.METEOR_SMALL, Direction.UP, -1),
                        new IncomingFire(IncomingFireType.METEOR_SMALL, Direction.UP, -1),
                        new IncomingFire(IncomingFireType.METEOR_SMALL, Direction.LEFT, -1),
                        new IncomingFire(IncomingFireType.METEOR_SMALL, Direction.RIGHT, -1),
                        new IncomingFire(IncomingFireType.METEOR_SMALL, Direction.DOWN, -1)
                )),
                new PlanetsCard("Planets", "", GameLevel.TWO, 3, List.of(
                        new Planet(0, "", List.of(
                                new Good(GoodType.RED),
                                new Good(GoodType.GREEN),
                                new Good(GoodType.BLUE),
                                new Good(GoodType.BLUE),
                                new Good(GoodType.BLUE)
                        )),
                        new Planet(1, "", List.of(
                                new Good(GoodType.RED),
                                new Good(GoodType.YELLOW),
                                new Good(GoodType.BLUE)
                        )),
                        new Planet(2, "", List.of(
                                new Good(GoodType.RED),
                                new Good(GoodType.BLUE),
                                new Good(GoodType.BLUE),
                                new Good(GoodType.BLUE)
                        )),
                        new Planet(3, "", List.of(
                                new Good(GoodType.RED),
                                new Good(GoodType.GREEN)
                        ))
                )),
                new AbandonedShipCard("Abandoned Ship", "", GameLevel.TWO, 1, 3, 2),
                new StardustCard("Stardust", "", GameLevel.ONE),
                new CombatZoneCard("Combat Zone", "", GameLevel.TWO, 4, 3, List.of(
                        new IncomingFire(IncomingFireType.CANNON_LIGHT, Direction.UP, -1),
                        new IncomingFire(IncomingFireType.CANNON_LIGHT, Direction.LEFT, -1),
                        new IncomingFire(IncomingFireType.CANNON_LIGHT, Direction.RIGHT, -1),
                        new IncomingFire(IncomingFireType.CANNON_HEAVY, Direction.DOWN, -1)
                )),
                new AbandonedStationCard("Abandoned Station", "", GameLevel.TWO, 1, 7, List.of(
                        new Good(GoodType.RED),
                        new Good(GoodType.YELLOW)
                )),
                new PlanetsCard("Planets", "", GameLevel.ONE, 3, List.of(
                        new Planet(0, "", List.of(
                                new Good(GoodType.RED),
                                new Good(GoodType.RED)
                        )),
                        new Planet(1, "", List.of(
                                new Good(GoodType.GREEN),
                                new Good(GoodType.GREEN),
                                new Good(GoodType.GREEN),
                                new Good(GoodType.GREEN)
                        ))
                )),
                new MeteorsCard("Meteors", "", GameLevel.TWO, List.of(
                        new IncomingFire(IncomingFireType.METEOR_SMALL, Direction.UP, -1),
                        new IncomingFire(IncomingFireType.METEOR_SMALL, Direction.UP, -1),
                        new IncomingFire(IncomingFireType.METEOR_BIG, Direction.LEFT, -1),
                        new IncomingFire(IncomingFireType.METEOR_SMALL, Direction.LEFT, -1),
                        new IncomingFire(IncomingFireType.METEOR_SMALL, Direction.LEFT, -1)
                )),
                new EpidemicCard("Epidemic", "", GameLevel.TWO),
                new PiratesCard("Pirates", "", GameLevel.ONE, 2, 6, 7, List.of(
                        new IncomingFire(IncomingFireType.CANNON_HEAVY, Direction.UP, -1),
                        new IncomingFire(IncomingFireType.CANNON_LIGHT, Direction.UP, -1),
                        new IncomingFire(IncomingFireType.CANNON_HEAVY, Direction.UP, -1)
                ))
        );

        Deck deck1 = new Deck();
        deck1.addAll(List.of(
                cards.getFirst(),
                cards.get(1),
                cards.get(2)
        ));

        Deck deck2 = new Deck();
        deck2.addAll(List.of(
                cards.get(3),
                cards.get(4),
                cards.get(5)
        ));

        Deck deck3 = new Deck();
        deck3.addAll(List.of(
                cards.get(6),
                cards.get(7),
                cards.get(8)
        ));

        Deck deck4 = new Deck();
        deck4.addAll(List.of(
                cards.get(9),
                cards.get(10),
                cards.get(11)
        ));

        List<Deck> piles = List.of(
                deck1,
                deck2,
                deck3,
                deck4
        );

        game = new Game(GameLevel.TWO, players, components.toArray(new Component[0]), goods, piles, board);
    }

    @Test
    void testCorrectInit() {
        assertAll(
                () -> assertEquals(GameLevel.TWO, game.getLevel()),
                () -> {
                    assertSame(players, game.getPlayers());
                    for (int i = 0; i < players.size(); i++) {
                        assertSame(players.get(i), game.getPlayers().get(i));
                    }
                },
                () -> {
                    assertNotSame(components.toArray(new Component[0]), game.getComponents());
                    assertEquals(components.size(), game.getComponents().length);
                    for (int i = 0; i < components.size(); i++) {
                        assertNotSame(components.get(i), game.getComponents()[i]);
                        assertEquals(components.get(i).getName(), game.getComponents()[i].getName());
                    }
                },
                () -> {
                    assertNotSame(goods, game.getGoods());
                    assertEquals(goods.size(), game.getGoods().size());
                    assertEquals(goods.stream().filter((g) -> g.getGoodType() == GoodType.RED).count(),
                            game.getGoods().stream().filter((g) -> g.getGoodType() == GoodType.RED).count());
                    assertEquals(goods.stream().filter((g) -> g.getGoodType() == GoodType.YELLOW).count(),
                            game.getGoods().stream().filter((g) -> g.getGoodType() == GoodType.YELLOW).count());
                    assertEquals(goods.stream().filter((g) -> g.getGoodType() == GoodType.GREEN).count(),
                            game.getGoods().stream().filter((g) -> g.getGoodType() == GoodType.GREEN).count());
                    assertEquals(goods.stream().filter((g) -> g.getGoodType() == GoodType.BLUE).count(),
                            game.getGoods().stream().filter((g) -> g.getGoodType() == GoodType.BLUE).count());
                },
                () -> {
                    for (int i = 0; i < cards.size(); i++) {
                        assertNotSame(cards.get(i),
                                game.getPiles().get(i / game.getPiles().getFirst().getCards().size())
                                        .getCards().get(i % game.getPiles().getFirst().getCards().size()));
                        assertEquals(cards.get(i).getName(),
                                game.getPiles().get(i / game.getPiles().getFirst().getCards().size())
                                        .getCards().get(i % game.getPiles().getFirst().getCards().size()).getName());
                    }
                },
                () -> assertAll(
                        () -> assertNotSame(board, game.getBoard()),
                        () -> {
                            assertNotSame(board.getPath(), game.getBoard().getPath());
                            for (int i = 0; i < game.getBoard().getPath().length; i++) {
                                assertEquals(i, game.getBoard().getPath()[i].getLeft());
                                assertEquals(i * 2, game.getBoard().getPath()[i].getRight());
                                assertEquals(i * 3, game.getBoard().getPath()[i].getRotation());
                                assertFalse(game.getBoard().getPath()[i].isOccupied());
                            }
                        },
                        () -> {
                            assertNotSame(board.getStartPositions(), game.getBoard().getStartPositions());
                            assertArrayEquals(new int[]{ 4, 2, 1, 0 }, game.getBoard().getStartPositions());
                        },
                        () -> {
                            assertNotSame(board.getHourglassSlots(), game.getBoard().getHourglassSlots());
                            for (int i = 0; i < game.getBoard().getHourglassSlots().length; i++) {
                                assertEquals(i * 2, game.getBoard().getHourglassSlots()[i].getLeft());
                                assertEquals(i * 4, game.getBoard().getHourglassSlots()[i].getRight());
                                assertEquals(i * 6, game.getBoard().getHourglassSlots()[i].getRotation());
                            }
                        },
                        () -> {
                            assertNotSame(board.getFinishOrderReward(), game.getBoard().getFinishOrderReward());
                            assertArrayEquals(new int[]{ 8, 6, 4, 2 }, game.getBoard().getFinishOrderReward());
                        },
                        () -> assertEquals(4, game.getBoard().getBestShipAwardPoints()),
                        () -> assertEquals(1, game.getBoard().getGoodsValueMultiplier()),
                        () -> assertEquals(-1, game.getBoard().getLostComponentPenalty()),
                        () -> assertEquals("", game.getBoard().getIcon())
                ),
                () -> assertNull(game.getDiscoveredCard())
        );
    }

    @Test
    void testSetDiscoveredCard() {
        game.setDiscoveredCard(cards.getFirst());
        assertSame(cards.getFirst(), game.getDiscoveredCard());
    }

    @Test
    void testNextTurn() {
        List<Player> players1 = List.copyOf(game.getTurn());
        game.nextTurn();
        List<Player> players2 = List.copyOf(game.getTurn());
        assertEquals(players1.size() - 1, players2.size());
        for (int i = 0; i < players2.size(); i++) {
            assertSame(players2.get(i), players1.get(i + 1));
        }
    }

    @Test
    void testTakeComponentSuccess() {
        Player player = game.getPlayers().getFirst();
        Component component = game.getComponents()[0];
        assertTrue(game.takeComponent(player, 0));
        assertAll(
                () -> assertNull(game.getComponents()[0]),
                () -> assertSame(component, player.getHand())
        );
    }

    @Test
    void testTakeComponentFailureNull() {
        Player player = game.getPlayers().getFirst();
        game.getComponents()[0] = null;
        assertFalse(game.takeComponent(player, 0));
        assertAll(
                () -> assertNull(game.getComponents()[0]),
                () -> assertNull(player.getHand())
        );
    }

    @Test
    void testTakeComponentFailureFullHand() {
        Player player = game.getPlayers().getFirst();
        game.takeComponent(player, 0);
        Component component = game.getComponents()[3];
        assertFalse(game.takeComponent(player, 3));
        assertAll(
                () -> assertSame(component, game.getComponents()[3]),
                () -> assertNotNull(player.getHand())
        );
    }

    @Test
    void testTakeComponentFailureOutOfBounds() {
        Player player = game.getPlayers().getFirst();
        assertFalse(game.takeComponent(player, -1));
        assertNull(player.getHand());
        assertFalse(game.takeComponent(player, game.getComponents().length));
        assertNull(player.getHand());
    }

    @Test
    void testReturnComponentSuccess() {
        Player player = game.getPlayers().getFirst();
        game.takeComponent(player, 0);
        Component component = player.getHand();
        assertTrue(game.returnComponent(player));
        assertAll(
                () -> assertSame(component, game.getComponents()[0]),
                () -> assertNull(player.getHand())
        );
    }

    @Test
    void testReturnComponentFailureNull() {
        Player player = game.getPlayers().getFirst();
        game.getComponents()[0] = null;
        assertFalse(game.returnComponent(player));
        assertAll(
                () -> assertNull(game.getComponents()[0]),
                () -> assertNull(player.getHand())
        );
    }

    @Test
    void testReturnComponentFailureFull() {
        Player player = game.getPlayers().getFirst();
        Component component = new SewerPipes("", Direction.UP, new EnumMap<>(Direction.class));
        player.setHand(component);
        assertFalse(game.returnComponent(player));
        assertAll(
                () -> assertSame(component, player.getHand())
        );
    }

    @Test
    void testReturnComponentMultipleSuccess() {
        Player player = game.getPlayers().getFirst();
        assertTrue(game.takeComponent(player, 0));
        player.setHand(null);
        assertTrue(game.takeComponent(player, 3));
        Component component = player.getHand();
        assertTrue(game.returnComponent(player));
        assertAll(
                () -> assertSame(component, game.getComponents()[0]),
                () -> assertNull(player.getHand())
        );
    }

    void playersBoardInit() {
        for (int i = 0; i < game.getPlayers().size(); i++) {
            int position = game.getBoard().getStartPositions()[i];
            players.get(i).setPosition(position);
            game.getBoard().getPath()[position].setOccupied(true);
        }
    }

    @Test
    void testChangePositionSuccessForward() {
        playersBoardInit();
        Player player = game.getPlayers().getLast();
        game.changePosition(player, 4);
        assertAll(
                () -> assertFalse(game.getBoard().getPath()[0].isOccupied()),
                () -> assertTrue(game.getBoard().getPath()[7].isOccupied()),
                () -> assertEquals(0, player.getLap()),
                () -> assertEquals(7, player.getPosition())
        );
    }

    @Test
    void testChangePositionSuccessBackward() {
        playersBoardInit();
        Player player = game.getPlayers().getFirst();
        game.changePosition(player, -4);
        assertAll(
                () -> assertFalse(game.getBoard().getPath()[4].isOccupied()),
                () -> assertTrue(game.getBoard().getPath()[21].isOccupied()),
                () -> assertEquals(-1, player.getLap()),
                () -> assertEquals(21, player.getPosition())
        );
    }

    @Test
    void testChangePositionFailureZero() {
        playersBoardInit();
        Player player = game.getPlayers().getLast();
        game.changePosition(player, 0);
        assertAll(
                () -> assertTrue(game.getBoard().getPath()[0].isOccupied()),
                () -> assertEquals(0, player.getLap()),
                () -> assertEquals(0, player.getPosition())
        );
    }
}