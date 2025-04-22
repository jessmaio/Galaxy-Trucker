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

class SlaversCardsTest {
    Game game;
    SlaversCards slaversCards;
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

        EnumMap<Direction, Float> firepower = new EnumMap<>(Direction.class);
        firepower.put(Direction.UP, 1.0f);
        firepower.put(Direction.DOWN, 0.5f);
        firepower.put(Direction.LEFT, 0.5f);
        firepower.put(Direction.RIGHT, 0.5f);

        //inizzializzazione cannoni
        Cannon cannon1 = new Cannon("iconCannon", connectors, firepower, 0);
        game.getActivePlayers().getFirst().getSpaceship().getTiles()[2][3].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), cannon1, true);
        Cannon cannon2 = new Cannon("iconCannon", connectors, firepower, 0);
        game.getActivePlayers().getFirst().getSpaceship().getTiles()[2][2].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), cannon2, true);
        Cannon cannon3 = new Cannon("iconCannon", connectors, firepower, 0);
        game.getActivePlayers().getFirst().getSpaceship().getTiles()[2][4].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), cannon3, true);

        Cannon cannon4 = new Cannon("iconCannon", connectors, firepower, 0);
        game.getActivePlayers().get(1).getSpaceship().getTiles()[2][3].addComponent(game.getActivePlayers().get(1).getSpaceship().getTiles(), cannon4, true);
        Cannon cannon5 = new Cannon("iconCannon", connectors, firepower, 0);
        game.getActivePlayers().get(1).getSpaceship().getTiles()[2][1].addComponent(game.getActivePlayers().get(1).getSpaceship().getTiles(), cannon5, true);
        Cannon cannon6 = new Cannon("iconCannon", connectors, firepower, 0);
        game.getActivePlayers().get(1).getSpaceship().getTiles()[2][4].addComponent(game.getActivePlayers().get(1).getSpaceship().getTiles(), cannon6, true);
        Cannon cannon7 = new Cannon("iconCannon", connectors, firepower, 0);
        game.getActivePlayers().get(1).getSpaceship().getTiles()[2][5].addComponent(game.getActivePlayers().get(1).getSpaceship().getTiles(), cannon7, true);
        Cannon cannon8 = new Cannon("iconCannon", connectors, firepower, 0);
        game.getActivePlayers().get(1).getSpaceship().getTiles()[2][2].addComponent(game.getActivePlayers().get(1).getSpaceship().getTiles(), cannon8, true);

        //inizzializzazione cabine
        Cabin centralCabin1 = new Cabin("iconCentralCabin", connectors, "Central", 2);
        game.getActivePlayers().getFirst().getSpaceship().getTiles()[3][3].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), centralCabin1, true);
        Cabin cabin1 = new Cabin("iconCabin", connectors, "Normal", 2);
        game.getActivePlayers().getFirst().getSpaceship().getTiles()[3][2].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), cabin1, true);
        Cabin cabin2 = new Cabin("iconCabin", connectors, "Normal", 2);
        game.getActivePlayers().getFirst().getSpaceship().getTiles()[3][4].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), cabin2, true);

        Cabin centralCabin2 = new Cabin("iconCentralCabin", connectors, "Central", 2);
        game.getActivePlayers().get(1).getSpaceship().getTiles()[3][3].addComponent(game.getActivePlayers().get(1).getSpaceship().getTiles(), centralCabin2, true);
        Cabin cabin3 = new Cabin("iconCabin", connectors, "Normal", 2);
        game.getActivePlayers().get(1).getSpaceship().getTiles()[3][1].addComponent(game.getActivePlayers().get(1).getSpaceship().getTiles(), cabin3, true);
        Cabin cabin4 = new Cabin("iconCabin", connectors, "Normal", 2);
        game.getActivePlayers().get(1).getSpaceship().getTiles()[3][4].addComponent(game.getActivePlayers().get(1).getSpaceship().getTiles(), cabin4, true);
        Cabin cabin5 = new Cabin("iconCabin", connectors, "Normal", 2);
        game.getActivePlayers().get(1).getSpaceship().getTiles()[3][5].addComponent(game.getActivePlayers().get(1).getSpaceship().getTiles(), cabin5, true);
        Cabin cabin6 = new Cabin("iconCabin", connectors, "Normal", 2);
        game.getActivePlayers().get(1).getSpaceship().getTiles()[3][2].addComponent(game.getActivePlayers().get(1).getSpaceship().getTiles(), cabin6, true);

        //inizzializzazione equipaggio sulla nave
        centralCabin1.addCrew(new Crew(CrewType.HUMAN, 1));
        centralCabin1.addCrew(new Crew(CrewType.HUMAN, 1));
        cabin1.addCrew(new Crew(CrewType.HUMAN, 1));
        cabin1.addCrew(new Crew(CrewType.HUMAN, 1));
        cabin2.addCrew(new Crew(CrewType.HUMAN, 1));
        cabin2.addCrew(new Crew(CrewType.HUMAN, 1));

        centralCabin2.addCrew(new Crew(CrewType.HUMAN, 1));
        centralCabin2.addCrew(new Crew(CrewType.HUMAN, 1));
        cabin3.addCrew(new Crew(CrewType.HUMAN, 1));
        cabin3.addCrew(new Crew(CrewType.HUMAN, 1));
        cabin4.addCrew(new Crew(CrewType.HUMAN, 1));
        cabin4.addCrew(new Crew(CrewType.HUMAN, 1));
        cabin5.addCrew(new Crew(CrewType.HUMAN, 1));
        cabin5.addCrew(new Crew(CrewType.HUMAN, 1));
        cabin6.addCrew(new Crew(CrewType.HUMAN, 1));
        cabin6.addCrew(new Crew(CrewType.HUMAN, 1));
    }

    @Test
    void testFirstPositive() {
        slaversCards = new SlaversCards("SmugglersIcon", GameLevel.FIRST_FLIGHT, 2, 2, 8, 4);
        slaversCards.discover(game);
        assertAll(
                () -> assertEquals(3, game.getActivePlayers().getFirst().getPosition()),
                () -> assertEquals(8, game.getActivePlayers().getFirst().getCredits()),
                () -> assertEquals(0, game.getActivePlayers().getFirst().getRevokedResources().size()),
                () -> assertEquals(4, game.getActivePlayers().get(1).getPosition()),
                () -> assertEquals(0, game.getActivePlayers().get(1).getCredits()),
                () -> assertEquals(0, game.getActivePlayers().get(1).getRevokedResources().size())
        );
    }

    @Test
    void testFirstNegativeAndSecondPositive() {
        slaversCards = new SlaversCards("SmugglersIcon", GameLevel.FIRST_FLIGHT, 2, 4, 8, 4);
        slaversCards.discover(game);
        assertAll(
                () -> assertEquals(6, game.getActivePlayers().getFirst().getPosition()),
                () -> assertEquals(0, game.getActivePlayers().getFirst().getCredits()),
                () -> assertEquals(4, game.getActivePlayers().getFirst().getRevokedResources().size()),
                () -> assertEquals(2, game.getActivePlayers().get(1).getPosition()),
                () -> assertEquals(8, game.getActivePlayers().get(1).getCredits()),
                () -> assertEquals(0, game.getActivePlayers().get(1).getRevokedResources().size())
        );
    }

    @Test
    void testFirstNegativeAndSecondNegative() {
        slaversCards = new SlaversCards("SmugglersIcon", GameLevel.FIRST_FLIGHT, 2, 7, 8, 4);
        slaversCards.discover(game);
        assertAll(
                () -> assertEquals(6, game.getActivePlayers().getFirst().getPosition()),
                () -> assertEquals(0, game.getActivePlayers().getFirst().getCredits()),
                () -> assertEquals(4, game.getActivePlayers().getFirst().getRevokedResources().size()),
                () -> assertEquals(4, game.getActivePlayers().get(1).getPosition()),
                () -> assertEquals(0, game.getActivePlayers().get(1).getCredits()),
                () -> assertEquals(4, game.getActivePlayers().get(1).getRevokedResources().size())
        );
    }

    @Test
    void testFirstDrawAndSecondPositive() {
        slaversCards = new SlaversCards("SmugglersIcon", GameLevel.FIRST_FLIGHT, 2, 3, 8, 4);
        slaversCards.discover(game);
        assertAll(
                () -> assertEquals(6, game.getActivePlayers().getFirst().getPosition()),
                () -> assertEquals(0, game.getActivePlayers().getFirst().getCredits()),
                () -> assertEquals(0, game.getActivePlayers().getFirst().getRevokedResources().size()),
                () -> assertEquals(2, game.getActivePlayers().get(1).getPosition()),
                () -> assertEquals(8, game.getActivePlayers().get(1).getCredits()),
                () -> assertEquals(0, game.getActivePlayers().get(1).getRevokedResources().size())
        );
    }

    @Test
    void testFirstNegativeAndSecondDraw() {
        slaversCards = new SlaversCards("SmugglersIcon", GameLevel.FIRST_FLIGHT, 2, 5, 8, 4);
        slaversCards.discover(game);
        assertAll(
                () -> assertEquals(6, game.getActivePlayers().getFirst().getPosition()),
                () -> assertEquals(0, game.getActivePlayers().getFirst().getCredits()),
                () -> assertEquals(4, game.getActivePlayers().getFirst().getRevokedResources().size()),
                () -> assertEquals(4, game.getActivePlayers().get(1).getPosition()),
                () -> assertEquals(0, game.getActivePlayers().get(1).getCredits()),
                () -> assertEquals(0, game.getActivePlayers().get(1).getRevokedResources().size())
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
        SlaversCards original = new SlaversCards("iconSlaver", GameLevel.FIRST_FLIGHT, 2, 5, 10, 3);
        SlaversCards copy = (SlaversCards) original.copy();

        assertNotSame(original, copy);
        assertEquals(original.getName(), copy.getName());
        assertEquals(original.getIcon(), copy.getIcon());
        assertEquals(original.getGameLevel(), copy.getGameLevel());
        assertEquals(original.getFlightDays(), copy.getFlightDays());
        assertEquals(original.getRequiredFirepower(), copy.getRequiredFirepower());
        assertEquals(original.getCredits(), copy.getCredits());
        assertEquals(original.getCrewLost(), copy.getCrewLost());
    }

}