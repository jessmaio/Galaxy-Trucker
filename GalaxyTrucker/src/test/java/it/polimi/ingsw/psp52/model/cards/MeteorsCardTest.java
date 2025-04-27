package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.controller.server.GameController;
import it.polimi.ingsw.psp52.controller.server.PlayerController;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.components.*;
import it.polimi.ingsw.psp52.view.messages.dto.UserCredentials;
import it.polimi.ingsw.psp52.view.server.VirtualView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class MeteorsCardTest {
    Game game;
    List<IncomingFire> meteors = new ArrayList<>();

    @BeforeEach
    void setUp() {
        //creazione players
        List<Player> players = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            players.add(new Player(new User(new UserCredentials("user", "pswUser"))));
            players.get(i).getUser().setVirtualView(new VirtualView());
            players.get(i).getUser().getVirtualView().setUser(players.get(i).getUser());
            players.get(i).bindController(new PlayerController(players.get(i)));
            Tile[][] tiles = createSpaceshipTiles();
            players.get(i).setSpaceship(new Spaceship(4, 5, tiles, "icon"));
        }

        //creazione game
        this.game = new Game(GameLevel.FIRST_FLIGHT);
        game.getPlayers().addAll(players);
        GameController gameController = new GameController(game);
        game.bindController(gameController);

        game.startBuilding();
        game.startAdventure();

        //set delle caselle occupate
        for (int i = 0; i < players.size(); i++) {
            players.get(i).setPosition(game.getBoard().getStartPositions()[i]);
            game.getBoard().getPath()[game.getBoard().getStartPositions()[i]].setOccupied(true);
        }
    }

    @Test
    void testAllExposedConnectors() {
        meteors.add(new IncomingFire(IncomingFireType.METEOR_BIG, Direction.UP));
        meteors.add(new IncomingFire(IncomingFireType.METEOR_SMALL, Direction.UP));
        meteors.getFirst().setFile(3);
        meteors.get(1).setFile(3);

        MeteorsCard meteorsCardTestOverride = new MeteorsCard("meteorsCardIcon", GameLevel.FIRST_FLIGHT, meteors){
            @Override
            public void discover(Game game){
                for (IncomingFire meteor : meteors) {
                    for (Player p : game.getActivePlayers()){
                        meteor.fire(p, game.getLevel());
                    }
                }
            }
        };

        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        for (Direction direction : Direction.values()) {
            connectors.put(direction, new Connector(ConnectorType.UNIVERSAL));
        }

        SewerPipes sewerPipes1 = new SewerPipes("iconSewerPipes", connectors);
        game.getActivePlayers().getFirst().getSpaceship().getTiles()[2][3].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), sewerPipes1, true);

        SewerPipes sewerPipes2 = new SewerPipes("iconSewerPipes", connectors);
        game.getActivePlayers().getFirst().getSpaceship().getTiles()[3][3].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), sewerPipes2, true);

        meteorsCardTestOverride.discover(game);
        assertAll(
                () -> assertTrue(game.getActivePlayers().getFirst().getDiscardPile().contains(sewerPipes1)),
                () -> assertTrue(game.getActivePlayers().getFirst().getDiscardPile().contains(sewerPipes2)),
                () -> assertNull(game.getActivePlayers().getFirst().getSpaceship().getTiles()[2][3].getComponent()),
                () -> assertNull(game.getActivePlayers().getFirst().getSpaceship().getTiles()[3][3].getComponent())

        );
    }

    @Test
    void testShieldPositive() {
        meteors.add(new IncomingFire(IncomingFireType.METEOR_SMALL, Direction.UP));
        meteors.getFirst().setFile(3);
        MeteorsCard meteorsCardTestOverride = new MeteorsCard("meteorsCardIcon", GameLevel.FIRST_FLIGHT, meteors){
            @Override
            public void discover(Game game){
                for (IncomingFire meteor : meteors) {
                    for (Player p : game.getActivePlayers()){
                        meteor.fire(p, game.getLevel());
                    }
                }
            }
        };

        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        for (Direction direction : Direction.values()) {
            connectors.put(direction, new Connector(ConnectorType.UNIVERSAL));
        }

        SewerPipes sewerPipes = new SewerPipes("iconSewerPipes", connectors);
        game.getActivePlayers().getFirst().getSpaceship().getTiles()[2][3].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), sewerPipes, true);

        Set<Direction> shieldedDirections = new HashSet<>();

        shieldedDirections.add(Direction.UP);
        shieldedDirections.add(Direction.RIGHT);

        Shield shield = new Shield("iconShield", connectors, shieldedDirections, 0);
        game.getActivePlayers().getFirst().getSpaceship().getTiles()[2][2].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), shield, true);
        meteorsCardTestOverride.discover(game);
        assertAll(
                () -> assertFalse(game.getActivePlayers().getFirst().getDiscardPile().contains(sewerPipes)),
                () -> assertNotNull(game.getActivePlayers().getFirst().getSpaceship().getTiles()[2][3].getComponent())
        );
    }

    @Test
    void testShieldNegative() {
        meteors.add(new IncomingFire(IncomingFireType.METEOR_BIG, Direction.UP));
        meteors.getFirst().setFile(3);
        MeteorsCard meteorsCardTestOverride = new MeteorsCard("meteorsCardIcon", GameLevel.FIRST_FLIGHT, meteors){
            @Override
            public void discover(Game game){
                for (IncomingFire meteor : meteors) {
                    for (Player p : game.getActivePlayers()){
                        meteor.fire(p, game.getLevel());
                    }
                }
            }
        };

        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        for (Direction direction : Direction.values()) {
            connectors.put(direction, new Connector(ConnectorType.UNIVERSAL));
        }

        SewerPipes sewerPipes = new SewerPipes("iconSewerPipes", connectors);
        game.getActivePlayers().getFirst().getSpaceship().getTiles()[2][3].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), sewerPipes, true);

        Set<Direction> shieldedDirections = new HashSet<>();

        shieldedDirections.add(Direction.UP);
        shieldedDirections.add(Direction.RIGHT);

        Shield shield = new Shield("iconShield", connectors, shieldedDirections, 0);
        game.getActivePlayers().getFirst().getSpaceship().getTiles()[2][2].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), shield, true);
        meteorsCardTestOverride.discover(game);
        assertAll(
                () -> assertTrue(game.getActivePlayers().getFirst().getDiscardPile().contains(sewerPipes)),
                () -> assertNull(game.getActivePlayers().getFirst().getSpaceship().getTiles()[2][3].getComponent())
        );
    }

    @Test
    void testNotExposedConnectorsPositive() {
        meteors.add(new IncomingFire(IncomingFireType.METEOR_SMALL, Direction.UP));
        meteors.add(new IncomingFire(IncomingFireType.METEOR_SMALL, Direction.UP));
        meteors.getFirst().setFile(3);
        meteors.get(1).setFile(3);
        MeteorsCard meteorsCardTestOverride = new MeteorsCard("meteorsCardIcon", GameLevel.FIRST_FLIGHT, meteors){
            @Override
            public void discover(Game game){
                for (IncomingFire meteor : meteors) {
                    for (Player p : game.getActivePlayers()){
                        meteor.fire(p, game.getLevel());
                    }
                }
            }
        };

        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, new Connector(ConnectorType.NONE));
        connectors.put(Direction.DOWN, new Connector(ConnectorType.UNIVERSAL));
        connectors.put(Direction.LEFT, new Connector(ConnectorType.UNIVERSAL));
        connectors.put(Direction.RIGHT, new Connector(ConnectorType.UNIVERSAL));

        SewerPipes sewerPipes1 = new SewerPipes("iconSewerPipes", connectors);
        game.getActivePlayers().getFirst().getSpaceship().getTiles()[2][3].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), sewerPipes1, true);

        meteorsCardTestOverride.discover(game);
        assertAll(
                () -> assertFalse(game.getActivePlayers().getFirst().getDiscardPile().contains(sewerPipes1)),
                () -> assertNotNull(game.getActivePlayers().getFirst().getSpaceship().getTiles()[2][3].getComponent())
        );
    }

    @Test
    void testNotExposedConnectorsNegative() {
        meteors.add(new IncomingFire(IncomingFireType.METEOR_SMALL, Direction.UP));
        meteors.add(new IncomingFire(IncomingFireType.METEOR_BIG, Direction.UP));
        meteors.getFirst().setFile(3);
        meteors.get(1).setFile(3);
        MeteorsCard meteorsCardTestOverride = new MeteorsCard("meteorsCardIcon", GameLevel.FIRST_FLIGHT, meteors){
            @Override
            public void discover(Game game){
                for (IncomingFire meteor : meteors) {
                    for (Player p : game.getActivePlayers()){
                        meteor.fire(p, game.getLevel());
                    }
                }
            }
        };

        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, new Connector(ConnectorType.NONE));
        connectors.put(Direction.DOWN, new Connector(ConnectorType.UNIVERSAL));
        connectors.put(Direction.LEFT, new Connector(ConnectorType.UNIVERSAL));
        connectors.put(Direction.RIGHT, new Connector(ConnectorType.UNIVERSAL));

        SewerPipes sewerPipes1 = new SewerPipes("iconSewerPipes", connectors);
        game.getActivePlayers().getFirst().getSpaceship().getTiles()[2][3].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), sewerPipes1, true);

        meteorsCardTestOverride.discover(game);
        assertAll(
                () -> assertTrue(game.getActivePlayers().getFirst().getDiscardPile().contains(sewerPipes1)),
                () -> assertNull(game.getActivePlayers().getFirst().getSpaceship().getTiles()[2][3].getComponent())
        );
    }

    private Tile[][] createSpaceshipTiles() {
        Tile[][] tiles = new Tile[5][7];
        for (int i = 0; i < tiles.length; i++) {
            for (int j = 0; j < tiles[i].length; j++) {
                if (j==0 || j==6 || ((j==1 || j==5) && (i==0 || i==1)) || ((j==2 || j==4) && i==0) || (j==3 && i==4)) {
                    tiles[i][j] = new EmptyTile(i, j);
                }
                else{
                    tiles[i][j] = new BuildingTile(i, j);
                }
            }
        }
        return tiles;
    }

    @Test
    void copy() {
        List<IncomingFire> originalMeteors = new ArrayList<>();
        IncomingFire meteor1 = new IncomingFire(IncomingFireType.METEOR_BIG, Direction.UP);
        meteor1.setFile(3);
        IncomingFire meteor2 = new IncomingFire(IncomingFireType.CANNON_LIGHT, Direction.LEFT);
        meteor2.setFile(1);
        originalMeteors.add(meteor1);
        originalMeteors.add(meteor2);

        MeteorsCard original = new MeteorsCard("meteorsIcon", GameLevel.FIRST_FLIGHT, originalMeteors);
        MeteorsCard copy = (MeteorsCard) original.copy();

        assertNotSame(original, copy);
        assertEquals(original.getName(), copy.getName());
        assertEquals(original.getIcon(), copy.getIcon());
        assertEquals(original.getLevel(), copy.getLevel());

        List<IncomingFire> copiedMeteors = copy.getMeteors();
        assertEquals(originalMeteors.size(), copiedMeteors.size());

        for (int i = 0; i < originalMeteors.size(); i++) {
            IncomingFire originalFire = originalMeteors.get(i);
            IncomingFire copiedFire = copiedMeteors.get(i);

            assertNotSame(originalFire, copiedFire);
            assertEquals(originalFire.getIncomingFireType(), copiedFire.getIncomingFireType());
            assertEquals(originalFire.getDirection(), copiedFire.getDirection());
            assertEquals(originalFire.getFile(), copiedFire.getFile());
        }
    }

    @Test
    void testDiscover(){

        //occhio
        class SafeDicePlayerController extends PlayerController {
            private final Random rand = new Random();

            public SafeDicePlayerController(Player player) {
                super(player);
            }

            @Override
            public int throwDice() {
                return 3;
            }

        }
        //occhio

        // 1. Creo spaceship vuota 5x7
        Tile[][] tiles = new Tile[5][7];
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 7; j++) {
                tiles[i][j] = new BuildingTile(i, j);
            }
        }
        Spaceship spaceship = new Spaceship(5, 7, tiles, "icon");

        // 2. Aggiungo componenti (tutte cabine)
        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        for (Direction d : Direction.values()) {
            connectors.put(d, new Connector(ConnectorType.UNIVERSAL));
        }
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 7; j++) {
                Cabin cabin = new Cabin("cabinIcon", connectors, "Normal", 2);
                spaceship.getTiles()[i][j].addComponent(spaceship.getTiles(), cabin, true);
            }
        }

        // 3. Creo player e game
        Player player = new Player(new User(new UserCredentials("testUser", "psw")));
        player.getUser().setVirtualView(new VirtualView());
        player.getUser().getVirtualView().setUser(player.getUser());
        player.bindController(new SafeDicePlayerController(player));
        player.setSpaceship(spaceship);
        player.setPosition(5);

        List<Player> players = List.of(player);
        BoardPosition[] path = new BoardPosition[18];
        for (int i = 0; i < 18; i++) path[i] = new BoardPosition(i, 0, 0);
        Board board = new Board(path, new int[]{5}, new BoardPosition[0], new int[]{4}, 2, 1, -1, "boardIcon");
        board.getPath()[5].setOccupied(true);

        Game game = new Game(GameLevel.FIRST_FLIGHT);
        game.getPlayers().addAll(players);
        GameController gameController = new GameController(game);
        game.bindController(gameController);
        game.startBuilding();
        game.startAdventure();

        List<IncomingFire> meteors = new ArrayList<>();
        IncomingFireType type =  IncomingFireType.METEOR_BIG;
        IncomingFire meteor = new IncomingFire(type, Direction.LEFT);
        meteors.add(meteor);
        IncomingFireType type1 =  IncomingFireType.METEOR_BIG;
        IncomingFire meteor1 = new IncomingFire(type1, Direction.RIGHT);
        meteors.add(meteor1);
        MeteorsCard card = new MeteorsCard("icon", GameLevel.TWO, meteors);
        card.discover(game);

        long destroyed = player.getDiscardPile().size();
        assertTrue(destroyed > 0 );
    }
}