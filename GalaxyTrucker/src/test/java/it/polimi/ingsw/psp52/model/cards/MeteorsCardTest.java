package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.controller.PlayerController;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.components.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MeteorsCardTest {
    Game game;
    List<IncomingFire> meteors = new ArrayList<>();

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
        for (int i = 0; i < 1; i++) {
            players.add(new Player(new User(i, "user", "pswUser"), PlayerColor.RED, startPositions[i], 5, 4, 5, 7, "playerIcon"));
            players.get(i).bindController(new PlayerController(players.get(i)));
        };

        //set delle caselle occupate
        for (int i = 0; i < players.size(); i++) {
            path[startPositions[i]].setOccupied(true);
        }

        //creazione game
        this.game = new Game(GameLevel.FIRST_FLIGHT, players, board, null);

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
    void testAllExposedConnectors() {
        meteors.add(new IncomingFire(IncomingFireType.METEOR_BIG, Direction.UP));
        meteors.add(new IncomingFire(IncomingFireType.METEOR_SMALL, Direction.UP));
        meteors.get(0).setFile(3);
        meteors.get(1).setFile(3);

        MeteorsCard meteorsCardTestOverride = new MeteorsCard("meteorsCardIcon", GameLevel.FIRST_FLIGHT, meteors){
            @Override
            public void discover(Game game){
                for (IncomingFire meteor : meteors) {
                    for (Player p : game.getPlayers()){
                        meteor.fire(p);
                    }
                }
            }
        };

        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        for (Direction direction : Direction.values()) {
            connectors.put(direction, new Connector(ConnectorType.UNIVERSAL, true));
        }

        SewerPipes sewerPipes1 = new SewerPipes("iconSewerPipes", Direction.UP, connectors);
        game.getPlayers().get(0).getSpaceship().getTiles()[2][3].addComponent(game.getPlayers().get(0).getSpaceship().getTiles(), sewerPipes1, true);

        SewerPipes sewerPipes2 = new SewerPipes("iconSewerPipes", Direction.UP, connectors);
        game.getPlayers().get(0).getSpaceship().getTiles()[3][3].addComponent(game.getPlayers().get(0).getSpaceship().getTiles(), sewerPipes2, true);

        meteorsCardTestOverride.discover(game);
        assertAll(
                () -> assertTrue(game.getPlayers().get(0).getDiscardPile().contains(sewerPipes1)),
                () -> assertTrue(game.getPlayers().get(0).getDiscardPile().contains(sewerPipes2)),
                () -> assertNull(game.getPlayers().get(0).getSpaceship().getTiles()[2][3].getComponent()),
                () -> assertNull(game.getPlayers().get(0).getSpaceship().getTiles()[3][3].getComponent())

        );
    }

    @Test
    void testShieldPositive() {
        meteors.add(new IncomingFire(IncomingFireType.METEOR_SMALL, Direction.UP));
        meteors.get(0).setFile(3);
        MeteorsCard meteorsCardTestOverride = new MeteorsCard("meteorsCardIcon", GameLevel.FIRST_FLIGHT, meteors){
            @Override
            public void discover(Game game){
                for (IncomingFire meteor : meteors) {
                    for (Player p : game.getPlayers()){
                        meteor.fire(p);
                    }
                }
            }
        };

        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        for (Direction direction : Direction.values()) {
            connectors.put(direction, new Connector(ConnectorType.UNIVERSAL, true));
        }

        SewerPipes sewerPipes = new SewerPipes("iconSewerPipes", Direction.UP, connectors);
        game.getPlayers().get(0).getSpaceship().getTiles()[2][3].addComponent(game.getPlayers().get(0).getSpaceship().getTiles(), sewerPipes, true);

        EnumMap<Direction, Boolean> shieldedDirections = new EnumMap<>(Direction.class);

        shieldedDirections.put(Direction.UP, true);
        shieldedDirections.put(Direction.DOWN, false);
        shieldedDirections.put(Direction.RIGHT, true);
        shieldedDirections.put(Direction.LEFT, false);

        Shield shield = new Shield("iconShield", Direction.UP, connectors, shieldedDirections, 0);
        game.getPlayers().get(0).getSpaceship().getTiles()[2][2].addComponent(game.getPlayers().get(0).getSpaceship().getTiles(), shield, true);
        meteorsCardTestOverride.discover(game);
        assertAll(
                () -> assertFalse(game.getPlayers().get(0).getDiscardPile().contains(sewerPipes)),
                () -> assertNotNull(game.getPlayers().get(0).getSpaceship().getTiles()[2][3].getComponent())
        );
    }

    @Test
    void testShieldNegative() {
        meteors.add(new IncomingFire(IncomingFireType.METEOR_BIG, Direction.UP));
        meteors.get(0).setFile(3);
        MeteorsCard meteorsCardTestOverride = new MeteorsCard("meteorsCardIcon", GameLevel.FIRST_FLIGHT, meteors){
            @Override
            public void discover(Game game){
                for (IncomingFire meteor : meteors) {
                    for (Player p : game.getPlayers()){
                        meteor.fire(p);
                    }
                }
            }
        };

        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        for (Direction direction : Direction.values()) {
            connectors.put(direction, new Connector(ConnectorType.UNIVERSAL, true));
        }

        SewerPipes sewerPipes = new SewerPipes("iconSewerPipes", Direction.UP, connectors);
        game.getPlayers().get(0).getSpaceship().getTiles()[2][3].addComponent(game.getPlayers().get(0).getSpaceship().getTiles(), sewerPipes, true);

        EnumMap<Direction, Boolean> shieldedDirections = new EnumMap<>(Direction.class);

        shieldedDirections.put(Direction.UP, true);
        shieldedDirections.put(Direction.DOWN, false);
        shieldedDirections.put(Direction.RIGHT, true);
        shieldedDirections.put(Direction.LEFT, false);

        Shield shield = new Shield("iconShield", Direction.UP, connectors, shieldedDirections, 0);
        game.getPlayers().get(0).getSpaceship().getTiles()[2][2].addComponent(game.getPlayers().get(0).getSpaceship().getTiles(), shield, true);
        meteorsCardTestOverride.discover(game);
        assertAll(
                () -> assertTrue(game.getPlayers().get(0).getDiscardPile().contains(sewerPipes)),
                () -> assertNull(game.getPlayers().get(0).getSpaceship().getTiles()[2][3].getComponent())
        );
    }

    @Test
    void testNotExposedConnectorsPositive() {
        meteors.add(new IncomingFire(IncomingFireType.METEOR_SMALL, Direction.UP));
        meteors.add(new IncomingFire(IncomingFireType.METEOR_SMALL, Direction.UP));
        meteors.get(0).setFile(3);
        meteors.get(1).setFile(3);
        MeteorsCard meteorsCardTestOverride = new MeteorsCard("meteorsCardIcon", GameLevel.FIRST_FLIGHT, meteors){
            @Override
            public void discover(Game game){
                for (IncomingFire meteor : meteors) {
                    for (Player p : game.getPlayers()){
                        meteor.fire(p);
                    }
                }
            }
        };

        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, new Connector(ConnectorType.NONE, true));
        connectors.put(Direction.DOWN, new Connector(ConnectorType.UNIVERSAL, true));
        connectors.put(Direction.LEFT, new Connector(ConnectorType.UNIVERSAL, true));
        connectors.put(Direction.RIGHT, new Connector(ConnectorType.UNIVERSAL, true));

        SewerPipes sewerPipes1 = new SewerPipes("iconSewerPipes", Direction.UP, connectors);
        game.getPlayers().get(0).getSpaceship().getTiles()[2][3].addComponent(game.getPlayers().get(0).getSpaceship().getTiles(), sewerPipes1, true);

        meteorsCardTestOverride.discover(game);
        assertAll(
                () -> assertFalse(game.getPlayers().get(0).getDiscardPile().contains(sewerPipes1)),
                () -> assertNotNull(game.getPlayers().get(0).getSpaceship().getTiles()[2][3].getComponent())
        );
    }

    @Test
    void testNotExposedConnectorsNegative() {
        meteors.add(new IncomingFire(IncomingFireType.METEOR_SMALL, Direction.UP));
        meteors.add(new IncomingFire(IncomingFireType.METEOR_BIG, Direction.UP));
        meteors.get(0).setFile(3);
        meteors.get(1).setFile(3);
        MeteorsCard meteorsCardTestOverride = new MeteorsCard("meteorsCardIcon", GameLevel.FIRST_FLIGHT, meteors){
            @Override
            public void discover(Game game){
                for (IncomingFire meteor : meteors) {
                    for (Player p : game.getPlayers()){
                        meteor.fire(p);
                    }
                }
            }
        };

        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        connectors.put(Direction.UP, new Connector(ConnectorType.NONE, true));
        connectors.put(Direction.DOWN, new Connector(ConnectorType.UNIVERSAL, true));
        connectors.put(Direction.LEFT, new Connector(ConnectorType.UNIVERSAL, true));
        connectors.put(Direction.RIGHT, new Connector(ConnectorType.UNIVERSAL, true));

        SewerPipes sewerPipes1 = new SewerPipes("iconSewerPipes", Direction.UP, connectors);
        game.getPlayers().get(0).getSpaceship().getTiles()[2][3].addComponent(game.getPlayers().get(0).getSpaceship().getTiles(), sewerPipes1, true);

        meteorsCardTestOverride.discover(game);
        assertAll(
                () -> assertTrue(game.getPlayers().get(0).getDiscardPile().contains(sewerPipes1)),
                () -> assertNull(game.getPlayers().get(0).getSpaceship().getTiles()[2][3].getComponent())
        );
    }
}