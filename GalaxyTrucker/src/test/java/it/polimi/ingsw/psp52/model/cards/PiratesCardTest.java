package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.controller.PlayerController;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.components.*;
import it.polimi.ingsw.psp52.model.resources.Crew;
import it.polimi.ingsw.psp52.model.resources.CrewType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PiratesCardTest {
    Game game;
    EnumMap<Direction, Connector> connectors;
    List<IncomingFire> incomingFire = new ArrayList<>();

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

        EnumMap<Direction, Float> firepower = new EnumMap<>(Direction.class);
        firepower.put(Direction.UP, 1.0f);
        firepower.put(Direction.DOWN, 0.5f);
        firepower.put(Direction.LEFT, 0.5f);
        firepower.put(Direction.RIGHT, 0.5f);

        //inizzializzazione cannoni
        Cannon cannon1 = new Cannon("iconCannon", Direction.UP, connectors, firepower, 0);
        game.getPlayers().get(0).getSpaceship().getTiles()[2][3].addComponent(game.getPlayers().get(0).getSpaceship().getTiles(), cannon1, true);
        Cannon cannon2 = new Cannon("iconCannon", Direction.UP, connectors, firepower, 0);
        game.getPlayers().get(0).getSpaceship().getTiles()[2][2].addComponent(game.getPlayers().get(0).getSpaceship().getTiles(), cannon2, true);
        Cannon cannon3 = new Cannon("iconCannon", Direction.UP, connectors, firepower, 0);
        game.getPlayers().get(0).getSpaceship().getTiles()[2][4].addComponent(game.getPlayers().get(0).getSpaceship().getTiles(), cannon3, true);

        Cannon cannon4 = new Cannon("iconCannon", Direction.UP, connectors, firepower, 0);
        game.getPlayers().get(1).getSpaceship().getTiles()[2][3].addComponent(game.getPlayers().get(1).getSpaceship().getTiles(), cannon4, true);
        Cannon cannon5 = new Cannon("iconCannon", Direction.UP, connectors, firepower, 0);
        game.getPlayers().get(1).getSpaceship().getTiles()[2][1].addComponent(game.getPlayers().get(1).getSpaceship().getTiles(), cannon5, true);
        Cannon cannon6 = new Cannon("iconCannon", Direction.UP, connectors, firepower, 0);
        game.getPlayers().get(1).getSpaceship().getTiles()[2][4].addComponent(game.getPlayers().get(1).getSpaceship().getTiles(), cannon6, true);
        Cannon cannon7 = new Cannon("iconCannon", Direction.UP, connectors, firepower, 0);
        game.getPlayers().get(1).getSpaceship().getTiles()[2][5].addComponent(game.getPlayers().get(1).getSpaceship().getTiles(), cannon7, true);
        Cannon cannon8 = new Cannon("iconCannon", Direction.UP, connectors, firepower, 0);
        game.getPlayers().get(1).getSpaceship().getTiles()[2][2].addComponent(game.getPlayers().get(1).getSpaceship().getTiles(), cannon8, true);

    }

    @Test
    void testFirstPositive() {
        incomingFire.add(new IncomingFire(IncomingFireType.CANNON_HEAVY, Direction.UP));
        incomingFire.add(new IncomingFire(IncomingFireType.CANNON_LIGHT, Direction.UP));
        incomingFire.get(0).setFile(3);
        incomingFire.get(1).setFile(2);
        PiratesCard piratesCardTestOverride = new PiratesCard("PiratesIcon", GameLevel.FIRST_FLIGHT, 2, 2, 8, incomingFire);
        piratesCardTestOverride.discover(game);
        assertAll(
                () -> assertEquals(3, game.getPlayers().get(0).getPosition()),
                () -> assertEquals(8, game.getPlayers().get(0).getCredits()),
                () -> assertEquals(4, game.getPlayers().get(1).getPosition()),
                () -> assertEquals(0, game.getPlayers().get(1).getCredits())
        );
    }

    @Test
    void testFirstNegativeAndSecondPositive() {
        incomingFire.add(new IncomingFire(IncomingFireType.CANNON_HEAVY, Direction.UP));
        incomingFire.add(new IncomingFire(IncomingFireType.CANNON_LIGHT, Direction.UP));
        incomingFire.get(0).setFile(3);
        incomingFire.get(1).setFile(2);
        int flightDays = 2;
        int requiredFirepower = 4;
        int credits = 8;
        PiratesCard piratesCardTestOverride = new PiratesCard("PiratesIcon", GameLevel.FIRST_FLIGHT, flightDays, requiredFirepower, credits, incomingFire){
            @Override
            public void discover(Game game) {
                for (Player p : game.getPlayers()) {
                    double firepower = p.getController().getCannons().stream().mapToDouble(c -> c.getFirepower(p)).sum();
                    if (firepower > 0) {
                        Crew purpleAlien = new Crew(CrewType.PURPLE_ALIEN, 2);
                        firepower += purpleAlien.count(p);
                    }
                    if (firepower > requiredFirepower) {
                        game.changePosition(p, -flightDays);
                        p.creditsTransaction(credits);
                        break;
                    }
                    else if (firepower < requiredFirepower) {
                        for (IncomingFire shot : incomingFire) {
                            shot.fire(p);
                        }
                    }
                    else {
                        // Nothing happens
                    }
                }
            }
        };
        Component component1 = game.getPlayers().get(0).getSpaceship().getTiles()[2][3].getComponent();
        Component component2 = game.getPlayers().get(0).getSpaceship().getTiles()[2][2].getComponent();
        piratesCardTestOverride.discover(game);
        assertAll(
                () -> assertEquals(6, game.getPlayers().get(0).getPosition()),
                () -> assertEquals(0, game.getPlayers().get(0).getCredits()),
                () -> assertTrue(game.getPlayers().get(0).getDiscardPile().contains(component1)),
                () -> assertNull(game.getPlayers().get(0).getSpaceship().getTiles()[2][3].getComponent()),
                () -> assertTrue(game.getPlayers().get(0).getDiscardPile().contains(component2)),
                () -> assertNull(game.getPlayers().get(0).getSpaceship().getTiles()[2][2].getComponent()),
                () -> assertEquals(2, game.getPlayers().get(1).getPosition()),
                () -> assertEquals(8, game.getPlayers().get(1).getCredits())
        );
    }

    @Test
    void testFirstNegativeAndSecondNegative() {
        incomingFire.add(new IncomingFire(IncomingFireType.CANNON_HEAVY, Direction.UP));
        incomingFire.add(new IncomingFire(IncomingFireType.CANNON_LIGHT, Direction.UP));
        incomingFire.get(0).setFile(3);
        incomingFire.get(1).setFile(2);
        int flightDays = 2;
        int requiredFirepower = 7;
        int credits = 8;
        PiratesCard piratesCardTestOverride = new PiratesCard("PiratesIcon", GameLevel.FIRST_FLIGHT, flightDays, requiredFirepower, credits, incomingFire){
            @Override
            public void discover(Game game) {
                for (Player p : game.getPlayers()) {
                    double firepower = p.getController().getCannons().stream().mapToDouble(c -> c.getFirepower(p)).sum();
                    if (firepower > 0) {
                        Crew purpleAlien = new Crew(CrewType.PURPLE_ALIEN, 2);
                        firepower += purpleAlien.count(p);
                    }
                    if (firepower > requiredFirepower) {
                        game.changePosition(p, -flightDays);
                        p.creditsTransaction(credits);
                        break;
                    }
                    else if (firepower < requiredFirepower) {
                        for (IncomingFire shot : incomingFire) {
                            shot.fire(p);
                        }
                    }
                    else {
                        // Nothing happens
                    }
                }
            }
        };
        Component component1 = game.getPlayers().get(0).getSpaceship().getTiles()[2][3].getComponent();
        Component component2 = game.getPlayers().get(0).getSpaceship().getTiles()[2][2].getComponent();
        Component component3 = game.getPlayers().get(1).getSpaceship().getTiles()[2][3].getComponent();
        Component component4 = game.getPlayers().get(1).getSpaceship().getTiles()[2][2].getComponent();
        piratesCardTestOverride.discover(game);
        assertAll(
                () -> assertEquals(6, game.getPlayers().get(0).getPosition()),
                () -> assertEquals(0, game.getPlayers().get(0).getCredits()),
                () -> assertTrue(game.getPlayers().get(0).getDiscardPile().contains(component1)),
                () -> assertNull(game.getPlayers().get(0).getSpaceship().getTiles()[2][3].getComponent()),
                () -> assertTrue(game.getPlayers().get(0).getDiscardPile().contains(component2)),
                () -> assertNull(game.getPlayers().get(0).getSpaceship().getTiles()[2][2].getComponent()),
                () -> assertEquals(4, game.getPlayers().get(1).getPosition()),
                () -> assertEquals(0, game.getPlayers().get(1).getCredits()),
                () -> assertTrue(game.getPlayers().get(1).getDiscardPile().contains(component3)),
                () -> assertNull(game.getPlayers().get(1).getSpaceship().getTiles()[2][3].getComponent()),
                () -> assertTrue(game.getPlayers().get(1).getDiscardPile().contains(component4)),
                () -> assertNull(game.getPlayers().get(1).getSpaceship().getTiles()[2][2].getComponent())
        );
    }

    @Test
    void testFirstDrawAndSecondPositive() {
        incomingFire.add(new IncomingFire(IncomingFireType.CANNON_HEAVY, Direction.UP));
        incomingFire.add(new IncomingFire(IncomingFireType.CANNON_LIGHT, Direction.UP));
        incomingFire.get(0).setFile(3);
        incomingFire.get(1).setFile(2);
        int flightDays = 2;
        int requiredFirepower = 3;
        int credits = 8;
        PiratesCard piratesCardTestOverride = new PiratesCard("PiratesIcon", GameLevel.FIRST_FLIGHT, flightDays, requiredFirepower, credits, incomingFire){
            @Override
            public void discover(Game game) {
                for (Player p : game.getPlayers()) {
                    double firepower = p.getController().getCannons().stream().mapToDouble(c -> c.getFirepower(p)).sum();
                    if (firepower > 0) {
                        Crew purpleAlien = new Crew(CrewType.PURPLE_ALIEN, 2);
                        firepower += purpleAlien.count(p);
                    }
                    if (firepower > requiredFirepower) {
                        game.changePosition(p, -flightDays);
                        p.creditsTransaction(credits);
                        break;
                    }
                    else if (firepower < requiredFirepower) {
                        for (IncomingFire shot : incomingFire) {
                            shot.fire(p);
                        }
                    }
                    else {
                        // Nothing happens
                    }
                }
            }
        };
        Component component1 = game.getPlayers().get(0).getSpaceship().getTiles()[2][3].getComponent();
        Component component2 = game.getPlayers().get(0).getSpaceship().getTiles()[2][2].getComponent();
        Component component3 = game.getPlayers().get(1).getSpaceship().getTiles()[2][3].getComponent();
        Component component4 = game.getPlayers().get(1).getSpaceship().getTiles()[2][2].getComponent();
        piratesCardTestOverride.discover(game);
        assertAll(
                () -> assertEquals(6, game.getPlayers().get(0).getPosition()),
                () -> assertEquals(0, game.getPlayers().get(0).getCredits()),
                () -> assertFalse(game.getPlayers().get(0).getDiscardPile().contains(component1)),
                () -> assertNotNull(game.getPlayers().get(0).getSpaceship().getTiles()[2][3].getComponent()),
                () -> assertFalse(game.getPlayers().get(0).getDiscardPile().contains(component2)),
                () -> assertNotNull(game.getPlayers().get(0).getSpaceship().getTiles()[2][2].getComponent()),
                () -> assertEquals(2, game.getPlayers().get(1).getPosition()),
                () -> assertEquals(8, game.getPlayers().get(1).getCredits()),
                () -> assertFalse(game.getPlayers().get(1).getDiscardPile().contains(component3)),
                () -> assertNotNull(game.getPlayers().get(1).getSpaceship().getTiles()[2][3].getComponent()),
                () -> assertFalse(game.getPlayers().get(1).getDiscardPile().contains(component4)),
                () -> assertNotNull(game.getPlayers().get(1).getSpaceship().getTiles()[2][2].getComponent())
        );
    }

    @Test
    void testFirstNegativeAndSecondDraw() {
        incomingFire.add(new IncomingFire(IncomingFireType.CANNON_HEAVY, Direction.UP));
        incomingFire.add(new IncomingFire(IncomingFireType.CANNON_LIGHT, Direction.UP));
        incomingFire.get(0).setFile(3);
        incomingFire.get(1).setFile(2);
        int flightDays = 2;
        int requiredFirepower = 5;
        int credits = 8;
        PiratesCard piratesCardTestOverride = new PiratesCard("PiratesIcon", GameLevel.FIRST_FLIGHT, flightDays, requiredFirepower, credits, incomingFire){
            @Override
            public void discover(Game game) {
                for (Player p : game.getPlayers()) {
                    double firepower = p.getController().getCannons().stream().mapToDouble(c -> c.getFirepower(p)).sum();
                    if (firepower > 0) {
                        Crew purpleAlien = new Crew(CrewType.PURPLE_ALIEN, 2);
                        firepower += purpleAlien.count(p);
                    }
                    if (firepower > requiredFirepower) {
                        game.changePosition(p, -flightDays);
                        p.creditsTransaction(credits);
                        break;
                    }
                    else if (firepower < requiredFirepower) {
                        for (IncomingFire shot : incomingFire) {
                            shot.fire(p);
                        }
                    }
                    else {
                        // Nothing happens
                    }
                }
            }
        };
        Component component1 = game.getPlayers().get(0).getSpaceship().getTiles()[2][3].getComponent();
        Component component2 = game.getPlayers().get(0).getSpaceship().getTiles()[2][2].getComponent();
        Component component3 = game.getPlayers().get(1).getSpaceship().getTiles()[2][3].getComponent();
        Component component4 = game.getPlayers().get(1).getSpaceship().getTiles()[2][2].getComponent();
        piratesCardTestOverride.discover(game);
        assertAll(
                () -> assertEquals(6, game.getPlayers().get(0).getPosition()),
                () -> assertEquals(0, game.getPlayers().get(0).getCredits()),
                () -> assertTrue(game.getPlayers().get(0).getDiscardPile().contains(component1)),
                () -> assertNull(game.getPlayers().get(0).getSpaceship().getTiles()[2][3].getComponent()),
                () -> assertTrue(game.getPlayers().get(0).getDiscardPile().contains(component2)),
                () -> assertNull(game.getPlayers().get(0).getSpaceship().getTiles()[2][2].getComponent()),
                () -> assertEquals(4, game.getPlayers().get(1).getPosition()),
                () -> assertEquals(0, game.getPlayers().get(1).getCredits()),
                () -> assertFalse(game.getPlayers().get(1).getDiscardPile().contains(component3)),
                () -> assertNotNull(game.getPlayers().get(1).getSpaceship().getTiles()[2][3].getComponent()),
                () -> assertFalse(game.getPlayers().get(1).getDiscardPile().contains(component4)),
                () -> assertNotNull(game.getPlayers().get(1).getSpaceship().getTiles()[2][2].getComponent())
        );
    }
}