package it.polimi.ingsw.psp52.controller.server;

import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.cards.Card;
import it.polimi.ingsw.psp52.model.components.*;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import it.polimi.ingsw.psp52.view.messages.dto.ComponentChoice;
import it.polimi.ingsw.psp52.view.messages.dto.ResourcePlacement;
import it.polimi.ingsw.psp52.view.messages.dto.ResourceTransaction;
import it.polimi.ingsw.psp52.view.messages.dto.UserCredentials;
import it.polimi.ingsw.psp52.view.server.MockVirtualView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import it.polimi.ingsw.psp52.util.generators.SpaceshipsGenerator;
import it.polimi.ingsw.psp52.model.resources.CrewType;

class GameControllerTest{

    Game game;
    GameController controller;
    List<Player> players;
    MockVirtualView view1, view2;

    @BeforeEach
    void setUp() {
        players = new ArrayList<>();
        PlayerColor[] colors = PlayerColor.values();

        for (int i = 0; i < 2; i++) {
            User user = new User(new UserCredentials("user" + i, "password"));
            MockVirtualView view = new MockVirtualView();
            user.setVirtualView(view);

            Player player = new Player(user);
            player.setColor(colors[i]); // Imposta un colore valido

            player.bindController(new PlayerController(player));
            player.setSpaceship(SpaceshipsGenerator.generateSpaceship(GameLevel.TWO, player));

            players.add(player);
            if (i == 0) view1 = view;
            else view2 = view;
        }

        game = new Game("testGame", GameLevel.TWO);
        game.getPlayers().addAll(players);

        controller = new GameController(game);
        game.bindController(controller);


        game.setPhase(GamePhase.BEFORE_START);
        game.getActivePlayers().addAll(players);

        view1.getDispatcher().registerAllHandlers(controller.getDispatcher());
        view2.getDispatcher().registerAllHandlers(controller.getDispatcher());
    }

    @Test
    void testExit() {
        Player player2 = players.get(1);
        player2.getUser().getVirtualView().setUser(player2.getUser());

        // Simula comando exit
        view2.getDispatcher().registerAllHandlers(controller.getDispatcher());
        Message<?> message = view2.handleMessage(new Message<>("BEFORE_START/exit", null));

        // Verifiche
        assertEquals("EXIT_GAME", message.getType());

        // Il giocatore è stato rimosso dal gioco
        assertFalse(game.getPlayers().contains(player2));


        // Il giocatore non ha più un riferimento al suo User
        assertNull(player2.getUser().getPlayer());
        assertNull(view2.getDispatcher().getExpectedRequestType("BEFORE_START/exit"));
    }

    @Test
    void testPlaceRocket() {
        controller.nextGamePhase();

        assertTrue(players.get(0).getSpaceship().checkIntegrity());
        assertTrue(players.get(1).getSpaceship().checkIntegrity());

        // Entrambi i giocatori piazzano il razzo
        Message<?> message1 = view1.handleMessage(new Message<>("SHIP_BUILD/board/place-rocket", null));
        Message<?> message2 = view2.handleMessage(new Message<>("SHIP_BUILD/board/place-rocket", null));

        // Entrambi devono ricevere ACK
        assertEquals(ServerMessageType.ACK.name(), message1.getType());
        assertEquals(ServerMessageType.ACK.name(), message2.getType());

        // La fase deve essere ADVENTURE_IDLE dopo il piazzamento
        assertEquals(GamePhase.ADVENTURE_IDLE, game.getPhase());
    }

    @Test
    void testStart() {

        // Il giocatore che non ha creato il gico prova ad avviare il gioco
        Message<?> nonLeaderMessage = view2.handleMessage(new Message<>("BEFORE_START/start", null));
        assertEquals(ServerMessageType.ERROR.name(), nonLeaderMessage.getType());
        assertEquals(GamePhase.BEFORE_START, game.getPhase());

        // Il giocatore che ha creato il gioco avvia il gioco
        Message<?> leaderMessage = view1.handleMessage(new Message<>("BEFORE_START/start", null));
        assertEquals(ServerMessageType.GAME_MODEL.name(), leaderMessage.getType());
        // La fase deve essere SHIP_BUILD dopo l'avvio
        assertEquals(GamePhase.SHIP_BUILD, game.getPhase());
    }

    @Test
    void testDiscard() {
        controller.nextGamePhase();


        Player player1 = players.get(0);
        Player player2 = players.get(1);

        Spaceship ship = player1.getSpaceship();
        Tile[][] tiles = ship.getTiles();
        int baseRow = ship.getStartingRow();
        int baseCol = ship.getStartingCol();


        // Cabina destra
        Tile right = tiles[2][4];
        EnumMap<Direction, Connector> universalConnectors = new EnumMap<>(Direction.class);
        for (Direction dir : Direction.values()) {
            universalConnectors.put(dir, new Connector(ConnectorType.UNIVERSAL));
        }
        Cabin cabinRight = new Cabin("cabin_right", new EnumMap<>(universalConnectors), 2);
        cabinRight.discover();
        right.addComponent(tiles, cabinRight, true);

        // Cabina sopra
        Tile above = tiles[1][3];
        Cabin cabinAbove = new Cabin("cabin_above", new EnumMap<>(universalConnectors), 2);
        cabinAbove.discover();
        above.addComponent(tiles, cabinAbove, true);

        // Motore sopra la cabina destra (componente invalido)
        Tile motorTile = tiles[1][4];
        Engine invalidEngine = new Engine("bad_engine", new EnumMap<>(universalConnectors), 1, 0);
        invalidEngine.discover();
        motorTile.addComponent(tiles, invalidEngine, true);


        Message<?> message1 = view1.handleMessage(new Message<>("SHIP_BUILD/board/place-rocket", null));
        Message<?> message2 = view2.handleMessage(new Message<>("SHIP_BUILD/board/place-rocket", null));

        // Messaggio di discard per il motore
        ComponentChoice choice = new ComponentChoice(1,4);
        Message<?> discardMsg = view1.handleMessage(new Message<>("SHIP_FIX/components/discard", choice));

        // Verifiche
        assertEquals(ServerMessageType.ACK.name(), discardMsg.getType());
        assertNull(motorTile.getComponent());

    }

    static class DummyCard extends Card {
        public DummyCard() {
            super("dummy", "icon", GameLevel.FIRST_FLIGHT);
        }

        @Override
        public Card copy() {
            return new DummyCard();
        }

        public void apply(Player p) {
            // Nessuna logica per il test
        }
    }

    @Test
    void testDrawCard() {

        controller.nextGamePhase();// SHIP_BUILD
        view1.handleMessage(new Message<>("SHIP_BUILD/board/place-rocket", null));
        view2.handleMessage(new Message<>("SHIP_BUILD/board/place-rocket", null));

        assertEquals(GamePhase.ADVENTURE_IDLE, game.getPhase());

        Card dummyCard = new DummyCard();


        game.getPiles().getFirst().getCards().add(dummyCard);


        Message<?> response = view1.handleMessage(new Message<>("ADVENTURE_IDLE/draw-card", null));


        assertEquals(ServerMessageType.ACK.name(), response.getType());
        assertTrue((Boolean) response.getBody());
        assertEquals(dummyCard, game.getDiscoveredCard());
        assertNotEquals(GamePhase.ADVENTURE_IDLE, game.getPhase());
    }

    @Test
    void testResourcesTransactionSuccessful() {
        controller.nextGamePhase();

        Player player1 = players.get(0);

        Spaceship ship = player1.getSpaceship();
        Tile[][] tiles = ship.getTiles();


        // Cabina destra
        Tile right = tiles[2][4];
        EnumMap<Direction, Connector> universalConnectors = new EnumMap<>(Direction.class);
        for (Direction dir : Direction.values()) {
            universalConnectors.put(dir, new Connector(ConnectorType.UNIVERSAL));
        }
        Cabin cabinRight = new Cabin("cabin_right", new EnumMap<>(universalConnectors), 2);
        cabinRight.discover();
        right.addComponent(tiles, cabinRight, true);

        Tile above = tiles[2][5];
        Cabin alien = new Cabin("alien", new EnumMap<>(universalConnectors), 2);
        alien.discover();
        above.addComponent(tiles, alien, true);

        Tile below = tiles[3][5];
        LifeSupportSystem lss = new LifeSupportSystem("lss_alien", new EnumMap<>(universalConnectors), CrewType.PURPLE_ALIEN);
        lss.discover();
        below.addComponent(tiles, lss, true);
        alien.checkIntegrity(tiles);

        view1.handleMessage(new Message<>("SHIP_BUILD/board/place-rocket", null));
        view2.handleMessage(new Message<>("SHIP_BUILD/board/place-rocket", null));

        // Crea transazione per spostare il crew da buffer a cabina aliena
        ResourceTransaction transaction = new ResourceTransaction(
                ResourcePlacement.GRANTED_BUFFER,
                ResourcePlacement.COMPONENT,
                2,
                2, 5, // riga, colonna della cabina
                0 // slot 0 nella cabina
        );

        // Simula il messaggio di transazione risorse
        Message<?> msg = view1.handleMessage(new Message<>("SHIP_LOAD/spaceship/load", new ResourceTransaction[]{ transaction }));


        // Verifiche
        assertEquals(ServerMessageType.ACK.name(), msg.getType());
        assertTrue(alien.getCrew().stream().anyMatch(c -> c.getCrewType() == CrewType.PURPLE_ALIEN));
        assertTrue(player1.getGrantedResources().isEmpty());
    }
    @Test
    void testRotateHourglass() {
        controller.nextGamePhase();
        assertEquals(GamePhase.SHIP_BUILD, game.getPhase());

        Message<?> rocket1 = view1.handleMessage(new Message<>("SHIP_BUILD/board/place-rocket", null));

        assertEquals(ServerMessageType.ACK.name(), rocket1.getType());

        int initialPos = game.getBoard().getHourglassPosition();

        // Player1 ruota la clessidra
        Message<?> response = view1.handleMessage(new Message<>("SHIP_BUILD/hourglass/rotate", null));
        assertEquals(ServerMessageType.ACK.name(), response.getType());

        // La posizione della clessidra non cambia subito ma dopo un po' di attesa
        // lo testiamo indirettamente forzando la fase:
        game.getBoard().nextHourglassPosition();

        assertEquals(initialPos + 1, game.getBoard().getHourglassPosition());
    }

    @Test
    void testGetGame() {
        assertSame(game, controller.getGame());
    }

    @Test
    void testSortPlayersByPosition() {

        Player p1 = players.stream().filter(p -> p.getColor() == PlayerColor.GREEN).findFirst().orElseThrow();
        Player p2 = players.stream().filter(p -> p.getColor() == PlayerColor.BLUE).findFirst().orElseThrow();
        p1.setLap(1);
        p1.setPosition(5);
        p2.setLap(1);
        p2.setPosition(10);
        Collections.shuffle(players);
        controller.sortPlayersByPosition(game.getPlayers());
        assertEquals(p2.getColor(), game.getPlayers().get(0).getColor());
        p1.setLap(2);
        controller.sortPlayersByPosition(game.getPlayers());
        assertEquals(p1.getColor(), game.getPlayers().get(0).getColor());
    }




    @Test
    void testConstructorWithNameAndLevel() {
        GameController controller = new GameController("testMatch", GameLevel.TWO);
        Game game = controller.getGame();

        assertNotNull(game);
        assertEquals(GameLevel.TWO, game.getLevel());
        assertEquals("testMatch", game.getGameName());
    }

    @Test
    void testHandlers_SHIP_BUILD() {
        game.setPhase(GamePhase.BEFORE_START);
        controller.nextGamePhase();

        MessageDispatcher dispatcher = view1.getDispatcher();

        // Verifiche sui comandi disponibili
        assertNotNull(dispatcher.getExpectedRequestType("SHIP_BUILD/piles/look"));
        assertNotNull(dispatcher.getExpectedRequestType("SHIP_BUILD/components/take"));
        assertNotNull(dispatcher.getExpectedRequestType("SHIP_BUILD/components/place"));
        assertNotNull(dispatcher.getExpectedRequestType("SHIP_BUILD/components/rotate"));
        assertNotNull(dispatcher.getExpectedRequestType("SHIP_BUILD/board/place-rocket"));
    }


    @Test
    void testHandlers_SHIP_FIX() {
        controller.nextGamePhase();

        EnumMap<Direction, Connector> universalConnectors = new EnumMap<>(Direction.class);
        for (Direction dir : Direction.values()) {
            universalConnectors.put(dir, new Connector(ConnectorType.UNIVERSAL));
        }

        Player player1 = players.get(0);

        Spaceship ship = player1.getSpaceship();
        Tile[][] tiles = ship.getTiles();
        int baseRow = ship.getStartingRow();
        int baseCol = ship.getStartingCol();


        // Cabina destra
        Tile right = tiles[2][4];
        Cabin cabinRight = new Cabin("cabin_right", new EnumMap<>(universalConnectors), 2);
        cabinRight.discover();
        right.addComponent(tiles, cabinRight, true);

        // Cabina sopra
        Tile above = tiles[1][3];
        Cabin cabinAbove = new Cabin("cabin_above", new EnumMap<>(universalConnectors), 2);
        cabinAbove.discover();
        above.addComponent(tiles, cabinAbove, true);

        // Motore sopra la cabina destra (componente invalido)
        Tile motorTile = tiles[1][4];
        Engine invalidEngine = new Engine("bad_engine", new EnumMap<>(universalConnectors), 1, 0);
        invalidEngine.discover();
        motorTile.addComponent(tiles, invalidEngine, true);

        Player player2 = players.get(1);

        Spaceship ship2 = player2.getSpaceship();
        Tile[][] tiles2 = ship2.getTiles();





        // Due cabine scollegate
        Cabin cabin1 = new Cabin("cab1", new EnumMap<>(universalConnectors), 2);
        Cabin cabin2 = new Cabin("cab2", new EnumMap<>(universalConnectors), 2);
        cabin1.discover();
        cabin2.discover();

        tiles2[1][1].addComponent(tiles2, cabin1, true); // pezzo 1
        tiles2[4][4].addComponent(tiles2, cabin2, true); // pezzo 2





        Message<?> msg1 = view1.handleMessage(new Message<>("SHIP_BUILD/board/place-rocket", null));
        Message<?> msg2 = view2.handleMessage(new Message<>("SHIP_BUILD/board/place-rocket", null));

        assertEquals(ServerMessageType.ACK.name(), msg1.getType());
        assertEquals(ServerMessageType.ACK.name(), msg2.getType());
        assertEquals(GamePhase.SHIP_FIX, controller.getGame().getPhase());

        MessageDispatcher dispatcher1 = view1.getDispatcher();
        MessageDispatcher dispatcher2 = view2.getDispatcher();

        assertNotNull(dispatcher1.getExpectedRequestType("SHIP_FIX/components/discard"));
        assertNull(dispatcher1.getExpectedRequestType("SHIP_FIX/spaceship/choose"));

        assertNotNull(dispatcher2.getExpectedRequestType("SHIP_FIX/spaceship/choose"));
        assertNull(dispatcher2.getExpectedRequestType("SHIP_FIX/components/discard"));

    }

    @Test
    void testHandlers_SHIP_LOAD() {
        controller.nextGamePhase(); // -> SHIP_BUILD

        Player player1 = players.get(0);
        Player player2 = players.get(1);

        Spaceship ship = player1.getSpaceship();
        Tile[][] tiles = ship.getTiles();

        // Cabina destra
        Tile right = tiles[2][4];
        EnumMap<Direction, Connector> universalConnectors = new EnumMap<>(Direction.class);
        for (Direction dir : Direction.values()) {
            universalConnectors.put(dir, new Connector(ConnectorType.UNIVERSAL));
        }
        Cabin cabinRight = new Cabin("cabin_right", new EnumMap<>(universalConnectors), 2);
        cabinRight.discover();
        right.addComponent(tiles, cabinRight, true);

        Tile above = tiles[2][5];
        Cabin alien = new Cabin("alien", new EnumMap<>(universalConnectors), 2);
        alien.discover();
        above.addComponent(tiles, alien, true);

        Tile below = tiles[3][5];
        LifeSupportSystem lss = new LifeSupportSystem("lss_alien", new EnumMap<>(universalConnectors), CrewType.PURPLE_ALIEN);
        lss.discover();
        below.addComponent(tiles, lss, true);
        alien.checkIntegrity(tiles);

        view1.handleMessage(new Message<>("SHIP_BUILD/board/place-rocket", null));
        view2.handleMessage(new Message<>("SHIP_BUILD/board/place-rocket", null));

        MessageDispatcher dispatcher1 = view1.getDispatcher();

        // Verifiche sui comandi disponibili
        assertNotNull(dispatcher1.getExpectedRequestType("SHIP_LOAD/spaceship/load"));

    }

    @Test
    void testHandlers_ADVENTURE_IDLE() {
        controller.nextGamePhase();

        view1.handleMessage(new Message<>("SHIP_BUILD/board/place-rocket", null));
        view2.handleMessage(new Message<>("SHIP_BUILD/board/place-rocket", null));


        MessageDispatcher dispatcher1 = view1.getDispatcher();
        MessageDispatcher dispatcher2 = view2.getDispatcher();

        // Entrambi devono avere abandon
        assertNotNull(dispatcher1.getExpectedRequestType("ADVENTURE_IDLE/abandon"));
        assertNotNull(dispatcher2.getExpectedRequestType("ADVENTURE_IDLE/abandon"));

        // Solo il primo attivo ha draw-card
        assertNotNull(dispatcher1.getExpectedRequestType("ADVENTURE_IDLE/draw-card"));
        assertNull(dispatcher2.getExpectedRequestType("ADVENTURE_IDLE/draw-card"));
    }

    @Test
    void testChooseSpaceship_validAndInvalidIndex() {
        controller.nextGamePhase();

        EnumMap<Direction, Connector> universalConnectors = new EnumMap<>(Direction.class);
        for (Direction dir : Direction.values()) {
            universalConnectors.put(dir, new Connector(ConnectorType.UNIVERSAL));
        }

        Player player = players.get(1);
        Spaceship ship = player.getSpaceship();
        Tile[][] tiles = ship.getTiles();

        // Due cabine scollegate
        Cabin cabin1 = new Cabin("cab1", new EnumMap<>(universalConnectors), 2);
        Cabin cabin2 = new Cabin("cab2", new EnumMap<>(universalConnectors), 2);
        cabin1.discover();
        cabin2.discover();
        tiles[1][1].addComponent(tiles, cabin1, true);
        tiles[4][4].addComponent(tiles, cabin2, true);

        view1.handleMessage(new Message<>("SHIP_BUILD/board/place-rocket", null));
        view2.handleMessage(new Message<>("SHIP_BUILD/board/place-rocket", null));
        assertEquals(GamePhase.SHIP_FIX, game.getPhase());

        assertTrue(player.getSpaceshipPieces().size() > 1);

        MockVirtualView view = (MockVirtualView) player.getUser().getVirtualView();

        // Indice valido
        Message<?> okMessage = view.handleMessage(new Message<>("SHIP_FIX/spaceship/choose", 1));
        assertEquals(ServerMessageType.ACK.name(), okMessage.getType());
        assertSame(player.getSpaceshipPieces().get(0), player.getSpaceship());

        // Indice invalido
        Message<?> errorMessage = view.handleMessage(new Message<>("SHIP_FIX/spaceship/choose", -1));
        assertEquals(ServerMessageType.ERROR.name(), errorMessage.getType());
    }


    @Test
    void testRotateComponent() {
        controller.nextGamePhase(); // -> SHIP_BUILD
        Player player = players.get(0);

        // Crea un componente in mano
        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        for (Direction d : Direction.values()) connectors.put(d, new Connector(ConnectorType.UNIVERSAL));
        Engine engine = new Engine("e1", connectors, 1, 0);
        engine.discover();

        player.setHand(engine);

        // Simula comando rotate
        Message<?> response = view1.handleMessage(new Message<>("SHIP_BUILD/components/rotate", Direction.RIGHT));

        assertEquals(ServerMessageType.ACK.name(), response.getType());
    }



    @Test
    void testReserveAndDeReserveHandlers() {
        controller.nextGamePhase(); // Vai a SHIP_BUILD
        Player player = players.get(0);

        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        for (Direction dir : Direction.values()) {
            connectors.put(dir, new Connector(ConnectorType.UNIVERSAL));
        }
        Engine engine = new Engine("reserved-engine", new EnumMap<>(connectors), 1, 0);
        engine.discover();
        player.setHand(engine);

        Message<?> reserveMessage = view1.handleMessage(new Message<>("SHIP_BUILD/components/reserve", null));

        assertEquals(ServerMessageType.ACK.name(), reserveMessage.getType());
        assertNull(player.getHand());
        assertNotNull(player.getReservedComponents()[0]);

        Message<?> deReserveMessage = view1.handleMessage(new Message<>("SHIP_BUILD/components/de-reserve", 0));

        assertEquals(ServerMessageType.ACK.name(), deReserveMessage.getType());
        assertNull(player.getReservedComponents()[0]);
        assertSame(engine, player.getHand());
    }


    @Test
    void testPlaceComponentHandler() {
        controller.nextGamePhase(); // SHIP_BUILD
        Player player = players.get(0);

        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        for (Direction dir : Direction.values()) {
            connectors.put(dir, new Connector(ConnectorType.UNIVERSAL));
        }
        Cabin cabin = new Cabin("test-cabin", new EnumMap<>(connectors), 2);
        cabin.discover();
        player.setHand(cabin);

        ComponentChoice choice = new ComponentChoice(2, 2); // Centro nave

        Message<?> response = view1.handleMessage(new Message<>("SHIP_BUILD/components/place", choice));

        assertEquals(ServerMessageType.ACK.name(), response.getType());
        assertNull(player.getHand());
        assertSame(cabin, player.getSpaceship().getTiles()[2][2].getComponent());
    }

    @Test
    void testPlaceComponent_nullPosition() {
        controller.nextGamePhase();
        Message<?> response = view1.handleMessage(new Message<>("SHIP_BUILD/components/place", null));
        assertEquals(ServerMessageType.ERROR.name(), response.getType());
    }

    @Test
    void testPlaceComponent_invalidPosition() {
        controller.nextGamePhase();
        Player player = players.get(0);

        ComponentChoice choice = new ComponentChoice(0, 0);
        Message<?> response = view1.handleMessage(new Message<>("SHIP_BUILD/components/place", choice));

        assertEquals(ServerMessageType.ERROR.name(), response.getType());
    }

    @Test
    void testAbandonHandler_firstTime() {
        controller.nextGamePhase(); // SHIP_BUILD
        view1.handleMessage(new Message<>("SHIP_BUILD/board/place-rocket", null));
        view2.handleMessage(new Message<>("SHIP_BUILD/board/place-rocket", null));
        // Ora è in ADVENTURE_IDLE

        Player player = players.get(0);
        assertFalse(player.hasAbandoned());
        assertTrue(game.getActivePlayers().contains(player));

        Message<?> response = view1.handleMessage(new Message<>("ADVENTURE_IDLE/abandon", null));

        assertEquals(ServerMessageType.ACK.name(), response.getType());
        assertTrue(player.hasAbandoned());
        assertFalse(game.getActivePlayers().contains(player));
        assertTrue(game.getAbandonedPlayers().contains(player));
    }



    @Test
    void testAbandonHandler_alreadyAbandoned() {
        controller.nextGamePhase();
        view1.handleMessage(new Message<>("SHIP_BUILD/board/place-rocket", null));
        view2.handleMessage(new Message<>("SHIP_BUILD/board/place-rocket", null));

        Player player = players.get(0);
        player.abandonTrip();

        Message<?> response = view1.handleMessage(new Message<>("ADVENTURE_IDLE/abandon", null));

        assertEquals(ServerMessageType.ERROR.name(), response.getType());
    }


    @Test
    void testRotateHourglass_failsIfOutOfBounds() {
        controller.nextGamePhase(); // SHIP_BUILD

        int max = game.getBoard().getHourglassSlots().length;
        for (int i = 0; i <= max; i++) {
            game.getBoard().nextHourglassPosition();
        }

        Message<?> message = view1.handleMessage(new Message<>("SHIP_BUILD/hourglass/rotate", null));
        assertEquals(ServerMessageType.ERROR.name(), message.getType());
    }

    @Test
    void testRotateHourglass2() {
        controller.nextGamePhase();

        int last = game.getBoard().getHourglassSlots().length - 1;
        for (int i = 0; i < last; i++) {
            game.getBoard().nextHourglassPosition();
        }

        // Assicura che almeno un player non abbia finito
        players.get(0).setFinishedBuilding(false);

        Message<?> message = view1.handleMessage(new Message<>("SHIP_BUILD/hourglass/rotate", null));
        assertEquals(ServerMessageType.ERROR.name(), message.getType());
    }


    @Test
    void testRotateHourglass3() {
        controller.nextGamePhase();

        int last = game.getBoard().getHourglassSlots().length - 1;
        for (int i = 0; i < last; i++) {
            game.getBoard().nextHourglassPosition();
        }

        for (Player p : players) {
            p.setFinishedBuilding(true);
        }

        Message<?> message = view1.handleMessage(new Message<>("SHIP_BUILD/hourglass/rotate", null));
        assertEquals(ServerMessageType.ACK.name(), message.getType());
    }












}