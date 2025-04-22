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

class EpidemicCardTest {
    Game game;
    EpidemicCard epidemicCard = new EpidemicCard("EpidemicIcon", GameLevel.FIRST_FLIGHT);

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
        EnumMap<Direction, Connector> connector1 = new EnumMap<>(Direction.class);
        for (Direction direction : Direction.values()) {
            connector1.put(direction, new Connector(ConnectorType.UNIVERSAL));
        }
        EnumMap<Direction, Connector> connector2 = new EnumMap<>(Direction.class);
        for (Direction direction : Direction.values()) {
            connector2.put(direction, new Connector(ConnectorType.UNIVERSAL));
        }

        EnumMap<Direction, Connector> connector3 = new EnumMap<>(Direction.class);
        for (Direction direction : Direction.values()) {
            connector3.put(direction, new Connector(ConnectorType.UNIVERSAL));
        }

        EnumMap<Direction, Connector> connector4 = new EnumMap<>(Direction.class);
        for (Direction direction : Direction.values()) {
            connector4.put(direction, new Connector(ConnectorType.UNIVERSAL));
        }

        //inizzializzazione cabine
        Cabin centralCabin1 = new Cabin("iconCentralCabin", connector1, "Central", 2);
        game.getActivePlayers().getFirst().getSpaceship().getTiles()[2][3].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), centralCabin1, true);

        Cabin cabin1 = new Cabin("iconCabin", connector2, "Standard", 2);
        game.getActivePlayers().getFirst().getSpaceship().getTiles()[2][2].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), cabin1, true);

        Cabin centralCabin2 = new Cabin("iconCentralCabin", connector3, "Central", 2);
        game.getActivePlayers().get(1).getSpaceship().getTiles()[2][3].addComponent(game.getActivePlayers().get(1).getSpaceship().getTiles(), centralCabin2, true);

        Cabin cabin2 = new Cabin("iconCabin", connector4, "Standard", 2);
        game.getActivePlayers().get(1).getSpaceship().getTiles()[2][2].addComponent(game.getActivePlayers().get(1).getSpaceship().getTiles(), cabin2, true);

        //inizzializzazione equipaggio sulla nave
        centralCabin1.addCrew(new Crew(CrewType.HUMAN, 1));
        centralCabin1.addCrew(new Crew(CrewType.HUMAN, 1));
        cabin1.addCrew(new Crew(CrewType.HUMAN, 1));
        cabin1.addCrew(new Crew(CrewType.HUMAN, 1));

        centralCabin2.addCrew(new Crew(CrewType.HUMAN, 1));
        centralCabin2.addCrew(new Crew(CrewType.HUMAN, 1));
        cabin2.addCrew(new Crew(CrewType.HUMAN, 1));
        cabin2.addCrew(new Crew(CrewType.HUMAN, 1));

    }


    @Test
    void testAllCabinFull() {
        epidemicCard.discover(game);
        Crew crew = new Crew(CrewType.HUMAN, 1);
        assertAll(
                () -> assertEquals(2, crew.count(game.getActivePlayers().getFirst())),
                () -> assertEquals(2, crew.count(game.getActivePlayers().get(1)))
        );
    }

    @Test
    void testFirstWithOneCabinEmpty() {
        EnumMap<Direction, Connector> connector = new EnumMap<>(Direction.class);
        for (Direction direction : Direction.values()) {
            connector.put(direction, new Connector(ConnectorType.UNIVERSAL));
        }

        Cabin cabin = new Cabin("iconCabin", connector, "Standard", 2);
        game.getActivePlayers().getFirst().getSpaceship().getTiles()[2][4].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), cabin, true);

        epidemicCard.discover(game);
        Crew crew = new Crew(CrewType.HUMAN, 1);
        assertAll(
                () -> assertEquals(2, crew.count(game.getActivePlayers().getFirst())),
                () -> assertEquals(2, crew.count(game.getActivePlayers().get(1)))
        );
    }

    @Test
    void testFirstWithOneCabinNotFull() {
        EnumMap<Direction, Connector> connector = new EnumMap<>(Direction.class);
        for (Direction direction : Direction.values()) {
            connector.put(direction, new Connector(ConnectorType.UNIVERSAL));
        }

        Cabin cabin = new Cabin("iconCabin", connector, "Standard", 2);
        game.getActivePlayers().getFirst().getSpaceship().getTiles()[1][3].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), cabin, true);
        cabin.addCrew(new Crew(CrewType.HUMAN, 1));

        epidemicCard.discover(game);
        Crew crew = new Crew(CrewType.HUMAN, 1);
        assertAll(
                () -> assertEquals(1, crew.count(game.getActivePlayers().getFirst())),
                () -> assertEquals(2, crew.count(game.getActivePlayers().get(1)))
        );
    }

    @Test
    void testFirstSquareOfCabins() {
        EnumMap<Direction, Connector> connector = new EnumMap<>(Direction.class);
        for (Direction direction : Direction.values()) {
            connector.put(direction, new Connector(ConnectorType.UNIVERSAL));
        }

        Cabin cabin = new Cabin("iconCabin", connector, "Standard", 2);
        game.getActivePlayers().getFirst().getSpaceship().getTiles()[1][3].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), cabin, true);
        cabin.addCrew(new Crew(CrewType.HUMAN, 1));
        cabin.addCrew(new Crew(CrewType.HUMAN, 1));
        cabin = new Cabin("iconCabin", connector, "Standard", 2);
        game.getActivePlayers().getFirst().getSpaceship().getTiles()[1][2].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), cabin, true);
        cabin.addCrew(new Crew(CrewType.HUMAN, 1));
        cabin.addCrew(new Crew(CrewType.HUMAN, 1));

        epidemicCard.discover(game);
        Crew crew = new Crew(CrewType.HUMAN, 1);
        assertAll(
                () -> assertEquals(0, crew.count(game.getActivePlayers().getFirst())),
                () -> assertEquals(2, crew.count(game.getActivePlayers().get(1)))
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
        Card copy = epidemicCard.copy();

        assertNotSame(epidemicCard, copy);
        assertEquals(epidemicCard.getName(), copy.getName());
        assertEquals(epidemicCard.getIcon(), copy.getIcon());
        assertEquals(epidemicCard.getGameLevel(), copy.getGameLevel());
    }


}