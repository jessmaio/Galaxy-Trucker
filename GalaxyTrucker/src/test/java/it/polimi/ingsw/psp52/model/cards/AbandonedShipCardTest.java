package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.controller.server.GameController;
import it.polimi.ingsw.psp52.view.messages.dto.UserCredentials;
import it.polimi.ingsw.psp52.view.server.VirtualView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import it.polimi.ingsw.psp52.controller.server.PlayerController;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.components.*;
import it.polimi.ingsw.psp52.model.resources.*;

import java.util.EnumMap;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AbandonedShipCardTest {
    Game game;
    AbandonedShipCard abandonedShipCard;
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

        //inizzializzazione cabine
        Cabin centralCabin1 = new Cabin("iconCentralCabin", connectors, "Central", 2);
        game.getActivePlayers().getFirst().getSpaceship().getTiles()[2][3].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), centralCabin1, true);

        Cabin cabin1 = new Cabin("iconCabin", connectors, "Standard", 2);
        game.getActivePlayers().getFirst().getSpaceship().getTiles()[2][2].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), cabin1, true);

        Cabin cabin2 = new Cabin("iconCabin", connectors, "Standard", 2);
        game.getActivePlayers().getFirst().getSpaceship().getTiles()[3][3].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), cabin2, true);

        Cabin centralCabin2 = new Cabin("iconCentralCabin", connectors, "Central", 2);
        game.getActivePlayers().get(1).getSpaceship().getTiles()[2][3].addComponent(game.getActivePlayers().get(1).getSpaceship().getTiles(), centralCabin2, true);

        Cabin cabin3 = new Cabin("iconCabin", connectors, "Standard", 2);
        game.getActivePlayers().get(1).getSpaceship().getTiles()[2][2].addComponent(game.getActivePlayers().get(1).getSpaceship().getTiles(), cabin3, true);

        Cabin cabin4 = new Cabin("iconCabin", connectors, "Standard", 2);
        game.getActivePlayers().get(1).getSpaceship().getTiles()[3][3].addComponent(game.getActivePlayers().get(1).getSpaceship().getTiles(), cabin4, true);

        Cabin cabin5 = new Cabin("iconCabin", connectors, "Standard", 2);
        game.getActivePlayers().get(1).getSpaceship().getTiles()[2][4].addComponent(game.getActivePlayers().get(1).getSpaceship().getTiles(), cabin5, true);

        //inizzializzazione equipaggio sulla nave
        centralCabin1.addCrew(new Crew(CrewType.HUMAN), 0);
        centralCabin1.addCrew(new Crew(CrewType.HUMAN), 1);
        cabin1.addCrew(new Crew(CrewType.HUMAN), 0);
        cabin1.addCrew(new Crew(CrewType.HUMAN), 1);
        cabin2.addCrew(new Crew(CrewType.HUMAN), 0);
        cabin2.addCrew(new Crew(CrewType.HUMAN), 1);

        centralCabin2.addCrew(new Crew(CrewType.HUMAN), 0);
        centralCabin2.addCrew(new Crew(CrewType.HUMAN), 1);
        cabin3.addCrew(new Crew(CrewType.HUMAN), 0);
        cabin3.addCrew(new Crew(CrewType.HUMAN), 1);
        cabin4.addCrew(new Crew(CrewType.HUMAN), 0);
        cabin4.addCrew(new Crew(CrewType.HUMAN), 1);
        cabin5.addCrew(new Crew(CrewType.HUMAN), 0);
        cabin5.addCrew(new Crew(CrewType.HUMAN), 1);
   }

    @Test
    void testFirstPlayerPositive() {
        abandonedShipCard = new AbandonedShipCard("AbandonedShipIcon", GameLevel.FIRST_FLIGHT, 1, 4, 3);
        abandonedShipCard.discover(game);
        assertAll(
                () -> assertEquals(4, game.getActivePlayers().getFirst().getCredits()),
                () -> assertEquals(3, game.getActivePlayers().getFirst().getPosition()),
                () -> assertEquals(3, game.getActivePlayers().getFirst().getRevokedResources().size()),
                () -> assertEquals(0, game.getActivePlayers().get(1).getCredits()),
                () -> assertEquals(2, game.getActivePlayers().get(1).getPosition()),
                () -> assertEquals(0, game.getActivePlayers().get(1).getRevokedResources().size())
        );
    }

    @Test
    void testFirstPlayerNegativeAndSecondPositive() {
        abandonedShipCard = new AbandonedShipCard("AbandonedShipIcon", GameLevel.FIRST_FLIGHT, 1, 4, 7);
        abandonedShipCard.discover(game);
        assertAll(
                () -> assertEquals(0, game.getActivePlayers().getFirst().getCredits()),
                () -> assertEquals(4, game.getActivePlayers().getFirst().getPosition()),
                () -> assertEquals(0, game.getActivePlayers().getFirst().getRevokedResources().size()),
                () -> assertEquals(2, game.getActivePlayers().get(1).getCredits()),
                () -> assertEquals(3, game.getActivePlayers().get(1).getPosition()),
                () -> assertEquals(7, game.getActivePlayers().get(1).getRevokedResources().size())
        );
    }

    @Test
    void testFirstAndSecondPlayerNegative() {
        abandonedShipCard = new AbandonedShipCard("AbandonedShipIcon", GameLevel.FIRST_FLIGHT, 1, 4, 9);
        abandonedShipCard.discover(game);
        assertAll(
                () -> assertEquals(0, game.getActivePlayers().getFirst().getCredits()),
                () -> assertEquals(4, game.getActivePlayers().getFirst().getPosition()),
                () -> assertEquals(0, game.getActivePlayers().getFirst().getRevokedResources().size()),
                () -> assertEquals(0, game.getActivePlayers().get(1).getCredits()),
                () -> assertEquals(2, game.getActivePlayers().get(1).getPosition()),
                () -> assertEquals(0, game.getActivePlayers().get(1).getRevokedResources().size())
        );
    }

    @Test
    void testFirstPlayerLimit() {
        abandonedShipCard = new AbandonedShipCard("AbandonedShipIcon", GameLevel.FIRST_FLIGHT, 1, 4, 6);
        abandonedShipCard.discover(game);
        assertAll(
                () -> assertEquals(0, game.getActivePlayers().getFirst().getCredits()),
                () -> assertEquals(4, game.getActivePlayers().getFirst().getPosition()),
                () -> assertEquals(0, game.getActivePlayers().getFirst().getRevokedResources().size()),
                () -> assertEquals(2, game.getActivePlayers().get(1).getCredits()),
                () -> assertEquals(3, game.getActivePlayers().get(1).getPosition()),
                () -> assertEquals(6, game.getActivePlayers().get(1).getRevokedResources().size())
        );
    }

    @Test
    void testSecondPlayerLimit() {
        abandonedShipCard = new AbandonedShipCard("AbandonedShipIcon", GameLevel.FIRST_FLIGHT, 1, 4, 8);
        abandonedShipCard.discover(game);
        assertAll(
                () -> assertEquals(0, game.getActivePlayers().getFirst().getCredits()),
                () -> assertEquals(6, game.getActivePlayers().getFirst().getPosition()),
                () -> assertEquals(0, game.getActivePlayers().getFirst().getRevokedResources().size()),
                () -> assertEquals(0, game.getActivePlayers().get(1).getCredits()),
                () -> assertEquals(4, game.getActivePlayers().get(1).getPosition()),
                () -> assertEquals(0, game.getActivePlayers().get(1).getRevokedResources().size())
        );
    }

    @Test
    void testCopy() {
        AbandonedShipCard original = new AbandonedShipCard("icon.png", GameLevel.ONE, 3, 150, 2); //TODO: rivedere i dati passati perche passati senza logica
        AbandonedShipCard copy = (AbandonedShipCard) original.copy();

        assertNotSame(original, copy);
        assertEquals(original.getName(), copy.getName());
        assertEquals(original.getIcon(), copy.getIcon());
        assertEquals(original.getLevel(), copy.getLevel());
        assertEquals(original.getFlightDays(), copy.getFlightDays());
        assertEquals(original.getCredits(), copy.getCredits());
        assertEquals(original.getCrewLost(), copy.getCrewLost());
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
}