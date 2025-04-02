package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.controller.PlayerController;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.components.*;
import it.polimi.ingsw.psp52.model.resources.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StardustCardTest {
    Game game;
    StardustCard stardustCard = new StardustCard("STARDUST", "StardustIcon", GameLevel.FIRST_FLIGHT);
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

        Board board = new Board(path, startPositions, finishOrderReward, null, 2, -1, 1, "boardIcon");

        //creazione players
        List<Player> players = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            players.add(new Player(new User(i, "user", "pswUser"), PlayerColor.RED, startPositions[i], 5, 4, 5, 7, "playerIcon"));
            players.get(i).bindController(new PlayerController(players.get(i)));
        };

        //set delle caselle occupate
        for (int i = 0; i < players.size(); i++) {
            path[startPositions[i]].setOccupied(true);
        }

        //creazione game
        this.game = new Game(GameLevel.FIRST_FLIGHT, players, board, null);

        //creazioni connettori per components
        connectors = new EnumMap<>(Direction.class);
        for (Direction direction : Direction.values()) {
            connectors.put(direction, new Connector(ConnectorType.UNIVERSAL, true));
        }

        //inizzializzazione spaceship
        for (int h = 0; h < players.size(); h++) {
            for (int i = 0; i < game.getPlayers().get(h).getSpaceship().getTiles().length; i++) {
                for (int j = 0; j < game.getPlayers().get(h).getSpaceship().getTiles()[i].length; j++) {
                    if (j == 0 || j == 6 || ((j == 1 || j == 5) && (i == 0 || i == 1)) || ((j == 2 || j == 4) && i == 0) || (j == 3 && i == 4)) {
                        game.getPlayers().get(h).getSpaceship().getTiles()[i][j] = new EmptyTile(i, j);
                    } else {
                        game.getPlayers().get(h).getSpaceship().getTiles()[i][j] = new BuildingTile(i, j);
                    }
                }
            }
        }

    }

    @Test
    void testAllOk() {
        game.getPlayers().get(0).getSpaceship().getTiles()[2][3].addComponent(game.getPlayers().get(0).getSpaceship().getTiles(), new SewerPipes("iconSewerPipes", Direction.UP, connectors), true);
        game.getPlayers().get(1).getSpaceship().getTiles()[2][3].addComponent(game.getPlayers().get(1).getSpaceship().getTiles(), new SewerPipes("iconSewerPipes", Direction.UP, connectors), true);
        stardustCard.discover(game);

        assertAll(
                () -> assertEquals(0, game.getPlayers().get(0).getLap()),
                () -> assertEquals(2, game.getPlayers().get(0).getPosition()),
                () -> assertEquals(0, game.getPlayers().get(1).getLap()),
                () -> assertEquals(0, game.getPlayers().get(1).getPosition())
        );
    }

    @Test
    void testOvertake() {
        game.getPlayers().get(0).getSpaceship().getTiles()[2][3].addComponent(game.getPlayers().get(0).getSpaceship().getTiles(), new SewerPipes("iconSewerPipes", Direction.UP, connectors), true);
        game.getPlayers().get(0).getSpaceship().getTiles()[2][5].addComponent(game.getPlayers().get(0).getSpaceship().getTiles(), new SewerPipes("iconSewerPipes", Direction.UP, connectors), true);
        game.getPlayers().get(1).getSpaceship().getTiles()[2][3].addComponent(game.getPlayers().get(1).getSpaceship().getTiles(), new SewerPipes("iconSewerPipes", Direction.UP, connectors), true);
        stardustCard.discover(game);

        assertAll(
                () -> assertEquals(-1, game.getPlayers().get(0).getLap()),
                () -> assertEquals(15, game.getPlayers().get(0).getPosition()),
                () -> assertEquals(0, game.getPlayers().get(1).getLap()),
                () -> assertEquals(0, game.getPlayers().get(1).getPosition())
        );
    }

    @Test
    void testOvertakeLimit() {
        game.getPlayers().get(0).getSpaceship().getTiles()[2][3].addComponent(game.getPlayers().get(0).getSpaceship().getTiles(), new SewerPipes("iconSewerPipes", Direction.UP, connectors), true);
        game.getPlayers().get(0).getSpaceship().getTiles()[2][5].addComponent(game.getPlayers().get(0).getSpaceship().getTiles(), new SewerPipes("iconSewerPipes", Direction.UP, connectors), true);
        game.getPlayers().get(1).getSpaceship().getTiles()[2][3].addComponent(game.getPlayers().get(1).getSpaceship().getTiles(), new SewerPipes("iconSewerPipes", Direction.UP, connectors), true);
        game.changePosition(game.getPlayers().get(0), 2);
        stardustCard.discover(game);

        assertAll(
                () -> assertEquals(-1, game.getPlayers().get(0).getLap()),
                () -> assertEquals(17, game.getPlayers().get(0).getPosition()),
                () -> assertEquals(0, game.getPlayers().get(1).getLap()),
                () -> assertEquals(0, game.getPlayers().get(1).getPosition())
        );
    }
}