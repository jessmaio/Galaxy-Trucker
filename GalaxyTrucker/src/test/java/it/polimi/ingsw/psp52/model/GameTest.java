package it.polimi.ingsw.psp52.model;

import it.polimi.ingsw.psp52.controller.server.GameController;
import it.polimi.ingsw.psp52.controller.server.PlayerController;
import it.polimi.ingsw.psp52.model.cards.*;
import it.polimi.ingsw.psp52.model.components.*;
import it.polimi.ingsw.psp52.model.resources.Good;
import it.polimi.ingsw.psp52.util.generators.*;
import it.polimi.ingsw.psp52.view.messages.dto.UserCredentials;
import it.polimi.ingsw.psp52.view.server.MockVirtualView;
import it.polimi.ingsw.psp52.view.server.VirtualView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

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
            VirtualView view = new MockVirtualView();
            User user = new User(new UserCredentials("TestUser" + i, "TestPassword" + i));
            user.setVirtualView(view);
            players.add(new Player(user));

            new PlayerController(players.get(i));
        }

        GameLevel level = GameLevel.TWO;

        components = ComponentsGenerator.generateComponents();
        cards = CardsGenerator.generateCards(level);
        board = BoardsGenerator.generateBoard(level);

        game = new Game("TestGame", level);
        new GameController(game);
        game.getPlayers().addAll(players);
    }

    @Test
    void testCorrectInit() {
        assertAll(
                () -> assertEquals(GamePhase.BEFORE_START, game.getPhase()),
                () -> assertEquals(GameLevel.TWO, game.getLevel()),
                () -> {
                    assertEquals(players.size(), game.getPlayers().size());
                    for (int i = 0; i < players.size(); i++) {
                        assertSame(players.get(i), game.getPlayers().get(i));
                    }
                },
                () -> assertEquals(0, game.getActivePlayers().size()),
                () -> assertTrue(game.getAbandonedPlayers().isEmpty()),
                () -> assertTrue(game.getTurn().isEmpty()),
                () -> assertNull(game.getComponents()),
                () -> assertNull(game.getBoard()),
                () -> assertNull(game.getDiscoveredCard())
        );
    }


    @Test
    void testStartBuilding() {
        game.startBuilding();
        assertAll(
                () -> assertEquals(GamePhase.SHIP_BUILD, game.getPhase()),
                () -> {
                    assertEquals(game.getPlayers().size(), game.getActivePlayers().size());
                    for (int i = 0; i < game.getPlayers().size(); i++) {
                        assertSame(game.getPlayers().get(i), game.getActivePlayers().get(i));
                    }
                },
                () -> {
                    assertEquals(components.size(), game.getComponents().length);
                    for (int i = 0; i < components.size(); i++) {
                        assertNotSame(components.get(i), game.getComponents()[i]);
                    }
                },
                () -> {
                    assertEquals(4, game.getPiles().size());
                    for (int i = 0; i < game.getPiles().size(); i++) {
                        int index = i;
                        assertAll(
                                () -> assertEquals(3, game.getPiles().get(index).getCards().size()),
                                () -> assertEquals(1, game.getPiles().get(index).getCards().stream()
                                        .filter((c) -> c.getLevel() == GameLevel.FIRST_FLIGHT || c.getLevel() == GameLevel.ONE).count()),
                                () -> assertEquals(2, game.getPiles().get(index).getCards().stream()
                                        .filter((c) -> c.getLevel() == GameLevel.TWO).count())
                        );
                    }
                }
        );
    }

    @Test
    void testTakeComponentSuccess() {
        game.startBuilding();
        Player player = game.getActivePlayers().getFirst();
        Component component = game.getComponents()[0];
        assertTrue(game.takeComponent(player, 0));
        assertAll(
                () -> assertNull(game.getComponents()[0]),
                () -> assertSame(component, player.getHand())
        );
    }

    @Test
    void testTakeComponentFailureNull() {
        game.startBuilding();
        Player player = game.getActivePlayers().getFirst();
        game.getComponents()[0] = null;
        assertFalse(game.takeComponent(player, 0));
        assertAll(
                () -> assertNull(game.getComponents()[0]),
                () -> assertNull(player.getHand())
        );
    }

    @Test
    void testTakeComponentFailureFullHand() {
        game.startBuilding();
        Player player = game.getActivePlayers().getFirst();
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
        game.startBuilding();
        Player player = game.getActivePlayers().getFirst();
        assertFalse(game.takeComponent(player, -1));
        assertNull(player.getHand());
        assertFalse(game.takeComponent(player, game.getComponents().length));
        assertNull(player.getHand());
    }

    @Test
    void testReturnComponentSuccess() {
        game.startBuilding();
        Player player = game.getActivePlayers().getFirst();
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
        game.startBuilding();
        Player player = game.getActivePlayers().getFirst();
        game.getComponents()[0] = null;
        assertFalse(game.returnComponent(player));
        assertAll(
                () -> assertNull(game.getComponents()[0]),
                () -> assertNull(player.getHand())
        );
    }

    @Test
    void testReturnComponentFailureFull() {
        game.startBuilding();
        Player player = game.getActivePlayers().getFirst();
        Component component = new SewerPipes("", new EnumMap<>(Direction.class));
        player.setHand(component);
        assertFalse(game.returnComponent(player));
        assertAll(
                () -> assertSame(component, player.getHand())
        );
    }

    @Test
    void testReturnComponentMultipleSuccess() {
        game.startBuilding();
        Player player = game.getActivePlayers().getFirst();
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
        game.startBuilding();
        game.startAdventure();
        for (int i = 0; i < game.getActivePlayers().size(); i++) {
            int position = game.getBoard().getStartPositions()[i];
            players.get(i).setPosition(position);
            game.getBoard().getPath()[position].setOccupied(true);
        }
    }

    @Test
    void testStartAdventure() {
        game.startBuilding();
        game.startAdventure();

        assertAll(
                () -> assertNull(game.getComponents()),
                () -> assertEquals(3 * 4, game.getPiles().getFirst().getCards().size()),
                () -> assertAll(
                        () -> assertNotSame(board, game.getBoard()),
                        () -> {
                            assertEquals(board.getPath().length, game.getBoard().getPath().length);
                            for (int i = 0; i < game.getBoard().getPath().length; i++) {
                                assertSame(game.getBoard().getPath()[i], game.getBoard().getPath()[i]);
                                assertFalse(game.getBoard().getPath()[i].isOccupied());
                            }
                        },
                        () -> {
                            assertEquals(board.getStartPositions().length, game.getBoard().getStartPositions().length);
                            assertArrayEquals(new int[]{ 6, 3, 1, 0 }, game.getBoard().getStartPositions());
                        },
                        () -> {
                            assertEquals(board.getHourglassSlots().length, game.getBoard().getHourglassSlots().length);
                            for (int i = 0; i < game.getBoard().getHourglassSlots().length; i++) {
                                assertSame(game.getBoard().getPath()[i], game.getBoard().getPath()[i]);
                            }
                        },
                        () -> {
                            assertEquals(board.getFinishOrderReward().length, game.getBoard().getFinishOrderReward().length);
                            assertArrayEquals(new int[]{ 8, 6, 4, 2 }, game.getBoard().getFinishOrderReward());
                        },
                        () -> assertEquals(4, game.getBoard().getBestShipAwardPoints()),
                        () -> assertEquals(1, game.getBoard().getGoodsValueMultiplier()),
                        () -> assertEquals(-1, game.getBoard().getLostComponentPenalty())
                )
        );
    }

    @Test
    void testSetDiscoveredCard() {
        game.setDiscoveredCard(cards.getFirst());
        assertSame(cards.getFirst(), game.getDiscoveredCard());
    }

    @Test
    void testNextTurn() {
        game.startBuilding();
        game.startAdventure();
        List<Player> players1 = List.copyOf(game.getTurn());
        game.nextTurn();
        List<Player> players2 = List.copyOf(game.getTurn());
        assertEquals(players1.size() - 1, players2.size());
        for (int i = 0; i < players2.size(); i++) {
            assertSame(players2.get(i), players1.get(i + 1));
        }
    }

    @Test
    void testChangePositionSuccessForward() {
        playersBoardInit();
        Player player = game.getActivePlayers().getLast();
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
        Player player = game.getActivePlayers().getFirst();
        game.changePosition(player, -4);
        assertAll(
                () -> assertFalse(game.getBoard().getPath()[4].isOccupied()),
                () -> assertTrue(game.getBoard().getPath()[23].isOccupied()),
                () -> assertEquals(-1, player.getLap()),
                () -> assertEquals(23, player.getPosition())
        );
    }

    @Test
    void testChangePositionFailureZero() {
        playersBoardInit();
        Player player = game.getActivePlayers().getLast();
        game.changePosition(player, 0);
        assertAll(
                () -> assertTrue(game.getBoard().getPath()[0].isOccupied()),
                () -> assertEquals(0, player.getLap()),
                () -> assertEquals(0, player.getPosition())
        );
    }
}