package it.polimi.ingsw.psp52.model.cards;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import it.polimi.ingsw.psp52.controller.PlayerController;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.components.*;
import it.polimi.ingsw.psp52.model.resources.*;

import java.util.EnumMap;
import java.util.ArrayList;
import java.util.List;

class AbandonedShipCardTest {
    Game game;
    AbandonedShipCard abandonedShipCard;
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
        Cabin centralCabin1 = new Cabin("iconCentralCabin", Direction.UP, connectors, "Central", 2);
        game.getPlayers().get(0).getSpaceship().getTiles()[2][3].addComponent(game.getPlayers().get(0).getSpaceship().getTiles(), centralCabin1, true);

        Cabin cabin1 = new Cabin("iconCabin", Direction.UP, connectors, "Normal", 2);
        game.getPlayers().get(0).getSpaceship().getTiles()[2][2].addComponent(game.getPlayers().get(0).getSpaceship().getTiles(), cabin1, true);

        Cabin cabin2 = new Cabin("iconCabin", Direction.UP, connectors, "Normal", 2);
        game.getPlayers().get(0).getSpaceship().getTiles()[3][3].addComponent(game.getPlayers().get(0).getSpaceship().getTiles(), cabin2, true);

        Cabin centralCabin2 = new Cabin("iconCentralCabin", Direction.UP, connectors, "Central", 2);
        game.getPlayers().get(1).getSpaceship().getTiles()[2][3].addComponent(game.getPlayers().get(1).getSpaceship().getTiles(), centralCabin2, true);

        Cabin cabin3 = new Cabin("iconCabin", Direction.UP, connectors, "Normal", 2);
        game.getPlayers().get(1).getSpaceship().getTiles()[2][2].addComponent(game.getPlayers().get(1).getSpaceship().getTiles(), cabin3, true);

        Cabin cabin4 = new Cabin("iconCabin", Direction.UP, connectors, "Normal", 2);
        game.getPlayers().get(1).getSpaceship().getTiles()[3][3].addComponent(game.getPlayers().get(1).getSpaceship().getTiles(), cabin4, true);

        Cabin cabin5 = new Cabin("iconCabin", Direction.UP, connectors, "Normal", 2);
        game.getPlayers().get(1).getSpaceship().getTiles()[2][4].addComponent(game.getPlayers().get(1).getSpaceship().getTiles(), cabin5, true);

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
   }

    @Test
    void testFirstPlayerPositive() {
        abandonedShipCard = new AbandonedShipCard("ABANDONED SHIP", "AbandonedShipIcon", GameLevel.FIRST_FLIGHT, 1, 4, 3);
        abandonedShipCard.discover(game);
        assertAll(
                () -> assertEquals(4, game.getPlayers().get(0).getCredits()),
                () -> assertEquals(5, game.getPlayers().get(0).getPosition()),
                () -> assertEquals(3, game.getPlayers().get(0).getRevokedResources().size()),
                () -> assertEquals(0, game.getPlayers().get(1).getCredits()),
                () -> assertEquals(4, game.getPlayers().get(1).getPosition()),
                () -> assertEquals(0, game.getPlayers().get(1).getRevokedResources().size())
        );
    }

    @Test
    void testFirstPlayerNegativeAndSecondPositive() {
        abandonedShipCard = new AbandonedShipCard("ABANDONED SHIP", "AbandonedShipIcon", GameLevel.FIRST_FLIGHT, 1, 4, 7);
        abandonedShipCard.discover(game);
        assertAll(
                () -> assertEquals(0, game.getPlayers().get(0).getCredits()),
                () -> assertEquals(6, game.getPlayers().get(0).getPosition()),
                () -> assertEquals(0, game.getPlayers().get(0).getRevokedResources().size()),
                () -> assertEquals(4, game.getPlayers().get(1).getCredits()),
                () -> assertEquals(3, game.getPlayers().get(1).getPosition()),
                () -> assertEquals(7, game.getPlayers().get(1).getRevokedResources().size())
        );
    }

    @Test
    void testFirstAndSecondPlayerNegative() {
        abandonedShipCard = new AbandonedShipCard("ABANDONED SHIP", "AbandonedShipIcon", GameLevel.FIRST_FLIGHT, 1, 4, 9);
        abandonedShipCard.discover(game);
        assertAll(
                () -> assertEquals(0, game.getPlayers().get(0).getCredits()),
                () -> assertEquals(6, game.getPlayers().get(0).getPosition()),
                () -> assertEquals(0, game.getPlayers().get(0).getRevokedResources().size()),
                () -> assertEquals(0, game.getPlayers().get(1).getCredits()),
                () -> assertEquals(4, game.getPlayers().get(1).getPosition()),
                () -> assertEquals(0, game.getPlayers().get(1).getRevokedResources().size())
        );
    }

    @Test
    void testFirstPlayerLimit() {
        abandonedShipCard = new AbandonedShipCard("ABANDONED SHIP", "AbandonedShipIcon", GameLevel.FIRST_FLIGHT, 1, 4, 6);
        abandonedShipCard.discover(game);
        assertAll(
                () -> assertEquals(0, game.getPlayers().get(0).getCredits()),
                () -> assertEquals(6, game.getPlayers().get(0).getPosition()),
                () -> assertEquals(0, game.getPlayers().get(0).getRevokedResources().size()),
                () -> assertEquals(4, game.getPlayers().get(1).getCredits()),
                () -> assertEquals(3, game.getPlayers().get(1).getPosition()),
                () -> assertEquals(6, game.getPlayers().get(1).getRevokedResources().size())
        );
    }

    @Test
    void testSecondPlayerLimit() {
        abandonedShipCard = new AbandonedShipCard("ABANDONED SHIP", "AbandonedShipIcon", GameLevel.FIRST_FLIGHT, 1, 4, 8);
        abandonedShipCard.discover(game);
        assertAll(
                () -> assertEquals(0, game.getPlayers().get(0).getCredits()),
                () -> assertEquals(6, game.getPlayers().get(0).getPosition()),
                () -> assertEquals(0, game.getPlayers().get(0).getRevokedResources().size()),
                () -> assertEquals(0, game.getPlayers().get(1).getCredits()),
                () -> assertEquals(4, game.getPlayers().get(1).getPosition()),
                () -> assertEquals(0, game.getPlayers().get(1).getRevokedResources().size())
        );
    }
}