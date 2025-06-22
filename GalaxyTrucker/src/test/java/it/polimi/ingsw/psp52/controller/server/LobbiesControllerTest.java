package it.polimi.ingsw.psp52.controller.server;

import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.model.GameLevel;
import it.polimi.ingsw.psp52.model.GamePhase;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import it.polimi.ingsw.psp52.view.messages.dto.GameInfo;
import it.polimi.ingsw.psp52.view.messages.dto.UserCredentials;
import it.polimi.ingsw.psp52.view.server.MockVirtualView;
import it.polimi.ingsw.psp52.view.server.VirtualView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LobbiesControllerTest {

    private LobbiesController controller;

    @BeforeEach
    void setup() {
        controller = LobbiesController.getInstance();
    }

    @Test
    void testCreateAndJoinGameFlow() {
        // Signup
        VirtualView view1 = new MockVirtualView();
        UserCredentials creds1 = new UserCredentials("user_" + System.nanoTime(), "pwd");
        AccessController.getInstance().signup(view1, creds1);

        // Crea nuova partita
        GameInfo gameInfo = new GameInfo(1, "TestGame", GameLevel.FIRST_FLIGHT, 0);
        Message<Game> creation = controller.newGame(view1, gameInfo);

        assertEquals(ServerMessageType.GAME_MODEL.name(), creation.getType());
        Game createdGame = creation.getBody();
        assertNotNull(createdGame);
        assertEquals("TestGame", createdGame.getGameName());

        long gameId = createdGame.getGameId();

        // Altro utente si iscrive
        VirtualView view2 = new MockVirtualView();
        UserCredentials creds2 = new UserCredentials("user_" + System.nanoTime(), "pwd");
        AccessController.getInstance().signup(view2, creds2);

        Message<Game> join = controller.joinGame(view2, gameId);
        assertEquals(ServerMessageType.GAME_MODEL.name(), join.getType());
        assertEquals(gameId, join.getBody().getGameId());
        assertEquals(2, join.getBody().getPlayers().size());
    }

    @Test
    void testJoinFailsIfAlreadyInGame() {
        VirtualView view = new MockVirtualView();
        UserCredentials creds = new UserCredentials("user_" + System.nanoTime(), "pwd");
        AccessController.getInstance().signup(view, creds);

        GameInfo gameInfo = new GameInfo(1, "TestGame2", GameLevel.FIRST_FLIGHT, 0);
        controller.newGame(view, gameInfo);

        Message<Game> result = controller.newGame(view, gameInfo);
        assertEquals(ServerMessageType.ERROR.name(), result.getType());
        assertEquals("User already in game", result.getDescription());
    }

    @Test
    void testJoinNonExistentGameFails() {
        VirtualView view = new MockVirtualView();
        UserCredentials creds = new UserCredentials("user_" + System.nanoTime(), "pwd");
        AccessController.getInstance().signup(view, creds);

        Message<Game> join = controller.joinGame(view, 999999L); // ID inesistente
        assertEquals(ServerMessageType.ERROR.name(), join.getType());
        assertEquals("No game found", join.getDescription());
    }

    @Test
    void testGameStartAndJoinAfterStartFails() {
        // Giocatore 1 si registra e crea una nuova partita
        VirtualView view1 = new MockVirtualView();
        UserCredentials creds1 = new UserCredentials("user1_" + System.nanoTime(), "pwd");
        AccessController.getInstance().signup(view1, creds1);

        GameInfo gameInfo = new GameInfo(1, "TestGame3", GameLevel.FIRST_FLIGHT, 0);
        Message<Game> creationMessage = LobbiesController.getInstance().newGame(view1, gameInfo);

        assertEquals(ServerMessageType.GAME_MODEL.name(), creationMessage.getType());
        Game createdGame = creationMessage.getBody();
        assertNotNull(createdGame);
        assertEquals("TestGame3", createdGame.getGameName());

        long gameId = createdGame.getGameId();

        // Giocatore 2 si registra e si unisce alla partita
        VirtualView view2 = new MockVirtualView();
        UserCredentials creds2 = new UserCredentials("user2_" + System.nanoTime(), "pwd");
        AccessController.getInstance().signup(view2, creds2);

        Message<Game> joinMessage = LobbiesController.getInstance().joinGame(view2, gameId);
        assertEquals(ServerMessageType.GAME_MODEL.name(), joinMessage.getType());
        assertEquals(gameId, joinMessage.getBody().getGameId());
        assertEquals(2, joinMessage.getBody().getPlayers().size());

        // Il leader (view1) avvia la partita
        Message<?> startMessage = view1.handleMessage(new Message<>("BEFORE_START/start", null));
        assertEquals(ServerMessageType.GAME_MODEL.name(), startMessage.getType());
        assertEquals(GamePhase.SHIP_BUILD, createdGame.getPhase());

        // Giocatore 3 si registra e tenta di unirsi alla partita già avviata
        VirtualView view3 = new MockVirtualView();
        UserCredentials creds3 = new UserCredentials("user3_" + System.nanoTime(), "pwd");
        AccessController.getInstance().signup(view3, creds3);

        Message<Game> lateJoinMessage = LobbiesController.getInstance().joinGame(view3, gameId);
        assertEquals(ServerMessageType.ERROR.name(), lateJoinMessage.getType());
        assertEquals("Game started or full", lateJoinMessage.getDescription());
    }





}
