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

class EpidemicCardTest {
    Game game;
    EpidemicCard epidemicCard = new EpidemicCard("EPIDEMIC", "EpidemicIcon", GameLevel.FIRST_FLIGHT);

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
        EnumMap<Direction, Connector> connector1 = new EnumMap<>(Direction.class);
        for (Direction direction : Direction.values()) {
            connector1.put(direction, new Connector(ConnectorType.UNIVERSAL, true));
        }
        EnumMap<Direction, Connector> connector2 = new EnumMap<>(Direction.class);
        for (Direction direction : Direction.values()) {
            connector2.put(direction, new Connector(ConnectorType.UNIVERSAL, true));
        }

        EnumMap<Direction, Connector> connector3 = new EnumMap<>(Direction.class);
        for (Direction direction : Direction.values()) {
            connector3.put(direction, new Connector(ConnectorType.UNIVERSAL, true));
        }

        EnumMap<Direction, Connector> connector4 = new EnumMap<>(Direction.class);
        for (Direction direction : Direction.values()) {
            connector4.put(direction, new Connector(ConnectorType.UNIVERSAL, true));
        }

        for(int h = 0; h < players.size(); h++){
            for (int i = 0; i < game.getPlayers().get(h).getSpaceship().getTiles().length; i++) {
                for (int j = 0; j < game.getPlayers().get(h).getSpaceship().getTiles()[i].length; j++) {
                    if(j==0 || j==6 || ((j==1 || j==5) && (i==0 || i==1)) || ((j==2 || j==4) && i==0) || (j==3 && i==4)){
                        game.getPlayers().get(h).getSpaceship().getTiles()[i][j] = new EmptyTile(i, j);
                    }else{
                        game.getPlayers().get(h).getSpaceship().getTiles()[i][j] = new BuildingTile(i, j);
                    }
                }
            }
        }

        //inizzializzazione cabine
        Cabin centralCabin1 = new Cabin("iconCentralCabin", Direction.UP, connector1, "Central", 2);
        game.getPlayers().get(0).getSpaceship().getTiles()[2][3].addComponent(game.getPlayers().get(0).getSpaceship().getTiles(), centralCabin1, true);

        Cabin cabin1 = new Cabin("iconCabin", Direction.UP, connector2, "Normal", 2);
        game.getPlayers().get(0).getSpaceship().getTiles()[2][2].addComponent(game.getPlayers().get(0).getSpaceship().getTiles(), cabin1, true);

        Cabin centralCabin2 = new Cabin("iconCentralCabin", Direction.UP, connector3, "Central", 2);
        game.getPlayers().get(1).getSpaceship().getTiles()[2][3].addComponent(game.getPlayers().get(1).getSpaceship().getTiles(), centralCabin2, true);

        Cabin cabin2 = new Cabin("iconCabin", Direction.UP, connector4, "Normal", 2);
        game.getPlayers().get(1).getSpaceship().getTiles()[2][2].addComponent(game.getPlayers().get(1).getSpaceship().getTiles(), cabin2, true);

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
                () -> assertEquals(2, crew.count(game.getPlayers().get(0))),
                () -> assertEquals(2, crew.count(game.getPlayers().get(1)))
        );
    }

    @Test
    void testFirstWithOneCabinEmpty() {
        EnumMap<Direction, Connector> connector = new EnumMap<>(Direction.class);
        for (Direction direction : Direction.values()) {
            connector.put(direction, new Connector(ConnectorType.UNIVERSAL, true));
        }

        Cabin cabin = new Cabin("iconCabin", Direction.UP, connector, "Normal", 2);
        game.getPlayers().get(0).getSpaceship().getTiles()[2][4].addComponent(game.getPlayers().get(0).getSpaceship().getTiles(), cabin, true);

        epidemicCard.discover(game);
        Crew crew = new Crew(CrewType.HUMAN, 1);
        assertAll(
                () -> assertEquals(2, crew.count(game.getPlayers().get(0))),
                () -> assertEquals(2, crew.count(game.getPlayers().get(1)))
        );
    }

    @Test
    void testFirstWithOneCabinNotFull() {
        EnumMap<Direction, Connector> connector = new EnumMap<>(Direction.class);
        for (Direction direction : Direction.values()) {
            connector.put(direction, new Connector(ConnectorType.UNIVERSAL, true));
        }

        Cabin cabin = new Cabin("iconCabin", Direction.UP, connector, "Normal", 2);
        game.getPlayers().get(0).getSpaceship().getTiles()[1][3].addComponent(game.getPlayers().get(0).getSpaceship().getTiles(), cabin, true);
        cabin.addCrew(new Crew(CrewType.HUMAN, 1));

        epidemicCard.discover(game);
        Crew crew = new Crew(CrewType.HUMAN, 1);
        assertAll(
                () -> assertEquals(2, crew.count(game.getPlayers().get(0))),
                () -> assertEquals(2, crew.count(game.getPlayers().get(1)))
        );
    }

    @Test
    void testFirstSquareOfCabins() {
        EnumMap<Direction, Connector> connector = new EnumMap<>(Direction.class);
        for (Direction direction : Direction.values()) {
            connector.put(direction, new Connector(ConnectorType.UNIVERSAL, true));
        }

        Cabin cabin = new Cabin("iconCabin", Direction.UP, connector, "Normal", 2);
        game.getPlayers().get(0).getSpaceship().getTiles()[1][3].addComponent(game.getPlayers().get(0).getSpaceship().getTiles(), cabin, true);
        cabin.addCrew(new Crew(CrewType.HUMAN, 1));
        cabin.addCrew(new Crew(CrewType.HUMAN, 1));
        cabin = new Cabin("iconCabin", Direction.UP, connector, "Normal", 2);
        game.getPlayers().get(0).getSpaceship().getTiles()[1][2].addComponent(game.getPlayers().get(0).getSpaceship().getTiles(), cabin, true);
        cabin.addCrew(new Crew(CrewType.HUMAN, 1));
        cabin.addCrew(new Crew(CrewType.HUMAN, 1));

        epidemicCard.discover(game);
        Crew crew = new Crew(CrewType.HUMAN, 1);
        assertAll(
                () -> assertEquals(0, crew.count(game.getPlayers().get(0))),
                () -> assertEquals(2, crew.count(game.getPlayers().get(1)))
        );
    }
}