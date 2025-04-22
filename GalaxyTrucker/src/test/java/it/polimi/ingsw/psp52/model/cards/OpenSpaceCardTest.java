package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.controller.server.PlayerController;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.components.*;
import it.polimi.ingsw.psp52.model.resources.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OpenSpaceCardTest {
    Game game;
    OpenSpaceCard openSpaceCard = new OpenSpaceCard("OpenSpaceIcon", GameLevel.FIRST_FLIGHT);
    EnumMap<Direction, Connector> connectors;

    @BeforeEach
    void setUp() {
        //creazione board
        BoardPosition[] path = new BoardPosition[18];
        for (int i = 0; i < 18; i++) {
            path[i] = new BoardPosition(i, 1, 0);
        }
        int[] startPositions = {6, 4, 3, 2};
        int[] finishOrderReward = {4, 3, 2, 1};

        Board board = new Board(path, startPositions, new BoardPosition[0], finishOrderReward, 2, 1, -1, "boardIcon");

        //creazione players
        List<Player> players = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            players.add(new Player(new User(i, "user", "pswUser"), PlayerColor.RED));
            players.get(i).bindController(new PlayerController(players.get(i)));
            Tile[][] tiles = createSpaceshipTiles();
            players.get(i).setSpaceship(new Spaceship(4, 5, tiles, "icon"));
        }

        //creazione game
        this.game = new Game(GameLevel.FIRST_FLIGHT, players, new Component[0], new ArrayList<>(), new ArrayList<>(), board);

        //set delle caselle occupate
        for (int i = 0; i < players.size(); i++) {
            players.get(i).setPosition(startPositions[i]);
            game.getBoard().getPath()[startPositions[i]].setOccupied(true);
        }

        //creazioni connettori per components
        connectors = new EnumMap<>(Direction.class);
        for (Direction direction : Direction.values()) {
            connectors.put(direction, new Connector(ConnectorType.UNIVERSAL));
        }

        Cabin cabin;

        for(Player p : game.getActivePlayers()) {
            cabin = new Cabin("iconCabin", connectors, "Normal", 2);
            p.getSpaceship().getTiles()[1][3].addComponent(p.getSpaceship().getTiles(), cabin, true);
            cabin.addCanHouse(CrewType.BROWN_ALIEN);
            cabin.addCrew(new Crew(CrewType.BROWN_ALIEN, 2));
        }

    }

    @Test
    void testAllOk() {
        for(int i = 1; i <= 5; i++){
            game.getActivePlayers().getFirst().getSpaceship().getTiles()[2][i].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), new Engine("iconEngine", connectors, 1, 0), true);
        }
        for(int i = 1; i <= 4; i++){
            game.getActivePlayers().get(1).getSpaceship().getTiles()[2][i].addComponent(game.getActivePlayers().get(1).getSpaceship().getTiles(), new Engine("iconEngine", connectors, 1, 0), true);
        }
        openSpaceCard.discover(game);
        assertAll(
                () -> assertEquals(12, game.getActivePlayers().getFirst().getPosition()),
                () -> assertEquals(9, game.getActivePlayers().get(1).getPosition())
        );
    }

    @Test
    void testSecondNegative() {
        for(int i = 1; i <= 5; i++){
            game.getActivePlayers().getFirst().getSpaceship().getTiles()[2][i].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), new Engine("iconEngine", connectors, 1, 0), true);
        }
        openSpaceCard.discover(game);
        assertAll(
                () -> assertEquals(12, game.getActivePlayers().getFirst().getPosition()),
                () -> assertTrue(game.getActivePlayers().get(1).hasAbandoned())
        );
    }

    @Test
    void testFirstNegative() {
        for(int i = 1; i <= 4; i++){
            game.getActivePlayers().get(1).getSpaceship().getTiles()[2][i].addComponent(game.getActivePlayers().get(1).getSpaceship().getTiles(), new Engine("iconEngine", connectors, 1, 0), true);
        }
        openSpaceCard.discover(game);
        assertAll(
                () -> assertEquals(10, game.getActivePlayers().get(1).getPosition()),
                () -> assertTrue(game.getActivePlayers().getFirst().hasAbandoned())
        );
    }

    @Test
    void testOvertake() {
        for(int i = 1; i <= 2; i++){
            game.getActivePlayers().getFirst().getSpaceship().getTiles()[2][i].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), new Engine("iconEngine", connectors, 1, 0), true);
        }
        for(int i = 1; i <= 5; i++){
            game.getActivePlayers().get(1).getSpaceship().getTiles()[2][i].addComponent(game.getActivePlayers().get(1).getSpaceship().getTiles(), new Engine("iconEngine", connectors, 1, 0), true);
        }
        openSpaceCard.discover(game);
        assertAll(
                () -> assertEquals(9, game.getActivePlayers().getFirst().getPosition()),
                () -> assertEquals(11, game.getActivePlayers().get(1).getPosition())
        );
    }

    @Test
    void testOvertakeLimit() {
        for(int i = 1; i <= 2; i++){
            game.getActivePlayers().getFirst().getSpaceship().getTiles()[2][i].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), new Engine("iconEngine", connectors, 1, 0), true);
        }
        for(int i = 1; i <= 4; i++){
            game.getActivePlayers().get(1).getSpaceship().getTiles()[2][i].addComponent(game.getActivePlayers().get(1).getSpaceship().getTiles(), new Engine("iconEngine", connectors, 1, 0), true);
        }
        openSpaceCard.discover(game);
        assertAll(
                () -> assertEquals(9, game.getActivePlayers().getFirst().getPosition()),
                () -> assertEquals(10, game.getActivePlayers().get(1).getPosition())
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
        OpenSpaceCard copy = (OpenSpaceCard) openSpaceCard.copy();

        assertNotSame(openSpaceCard, copy);
        assertEquals(openSpaceCard.getName(), copy.getName());
        assertEquals(openSpaceCard.getIcon(), copy.getIcon());
        assertEquals(openSpaceCard.getGameLevel(), copy.getGameLevel());
    }

}