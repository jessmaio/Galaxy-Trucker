package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.controller.server.GameController;
import it.polimi.ingsw.psp52.controller.server.PlayerController;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.components.*;

import it.polimi.ingsw.psp52.view.messages.dto.UserCredentials;
import it.polimi.ingsw.psp52.view.server.VirtualView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StardustCardTest {
    Game game;
    StardustCard stardustCard = new StardustCard("StardustIcon", GameLevel.FIRST_FLIGHT);
    EnumMap<Direction, Connector> connectors;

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

        //creazioni connettori per components
        connectors = new EnumMap<>(Direction.class);
        for (Direction direction : Direction.values()) {
            connectors.put(direction, new Connector(ConnectorType.UNIVERSAL));
        }
    }

    @Test
    void testAllOk() {
        game.getActivePlayers().getFirst().getSpaceship().getTiles()[2][3].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), new SewerPipes("iconSewerPipes", connectors), true);
        game.getActivePlayers().get(1).getSpaceship().getTiles()[2][3].addComponent(game.getActivePlayers().get(1).getSpaceship().getTiles(), new SewerPipes("iconSewerPipes", connectors), true);
        stardustCard.discover(game);

        assertAll(
                () -> assertEquals(0, game.getActivePlayers().getFirst().getLap()),
                () -> assertEquals(2, game.getActivePlayers().getFirst().getPosition()),
                () -> assertEquals(0, game.getActivePlayers().get(1).getLap()),
                () -> assertEquals(0, game.getActivePlayers().get(1).getPosition())
        );
    }

    @Test
    void testOvertake() {
        game.getActivePlayers().getFirst().getSpaceship().getTiles()[2][3].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), new SewerPipes("iconSewerPipes", connectors), true);
        game.getActivePlayers().getFirst().getSpaceship().getTiles()[2][5].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), new SewerPipes("iconSewerPipes", connectors), true);
        game.getActivePlayers().get(1).getSpaceship().getTiles()[2][3].addComponent(game.getActivePlayers().get(1).getSpaceship().getTiles(), new SewerPipes("iconSewerPipes", connectors), true);
        stardustCard.discover(game);

        assertAll(
                () -> assertEquals(-1, game.getActivePlayers().getFirst().getLap()),
                () -> assertEquals(15, game.getActivePlayers().getFirst().getPosition()),
                () -> assertEquals(0, game.getActivePlayers().get(1).getLap()),
                () -> assertEquals(0, game.getActivePlayers().get(1).getPosition())
        );
    }

    @Test
    void testOvertakeLimit() {
        game.getActivePlayers().getFirst().getSpaceship().getTiles()[2][3].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), new SewerPipes("iconSewerPipes", connectors), true);
        game.getActivePlayers().getFirst().getSpaceship().getTiles()[2][5].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), new SewerPipes("iconSewerPipes", connectors), true);
        game.getActivePlayers().get(1).getSpaceship().getTiles()[2][3].addComponent(game.getActivePlayers().get(1).getSpaceship().getTiles(), new SewerPipes("iconSewerPipes", connectors), true);
        game.changePosition(game.getActivePlayers().getFirst(), 2);
        stardustCard.discover(game);

        assertAll(
                () -> assertEquals(-1, game.getActivePlayers().getFirst().getLap()),
                () -> assertEquals(17, game.getActivePlayers().getFirst().getPosition()),
                () -> assertEquals(0, game.getActivePlayers().get(1).getLap()),
                () -> assertEquals(0, game.getActivePlayers().get(1).getPosition())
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
    void testCopy() {
        StardustCard original = new StardustCard("stardustIcon", GameLevel.FIRST_FLIGHT);
        StardustCard copy = (StardustCard) original.copy();

        assertNotSame(original, copy);
        assertEquals(original.getName(), copy.getName());
        assertEquals(original.getIcon(), copy.getIcon());
        assertEquals(original.getLevel(), copy.getLevel());
    }

}