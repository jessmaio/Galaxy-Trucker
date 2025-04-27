package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.controller.server.GameController;
import it.polimi.ingsw.psp52.view.messages.dto.UserCredentials;
import it.polimi.ingsw.psp52.view.server.VirtualView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import it.polimi.ingsw.psp52.controller.server.PlayerController;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.components.*;
import it.polimi.ingsw.psp52.model.resources.*;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;

class AbandonedStationCardTest {
    Game game;
    AbandonedStationCard abandonedStationCard;
    List<Good> goods = new ArrayList<>();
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

        Cabin cabin1 = new Cabin("iconCabin", connectors, "Normal", 2);
        game.getActivePlayers().getFirst().getSpaceship().getTiles()[2][2].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), cabin1, true);

        Cabin cabin2 = new Cabin("iconCabin", connectors, "Normal", 2);
        game.getActivePlayers().getFirst().getSpaceship().getTiles()[3][3].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), cabin2, true);

        Cabin centralCabin2 = new Cabin("iconCentralCabin", connectors, "Central", 2);
        game.getActivePlayers().get(1).getSpaceship().getTiles()[2][3].addComponent(game.getActivePlayers().get(1).getSpaceship().getTiles(), centralCabin2, true);

        Cabin cabin3 = new Cabin("iconCabin", connectors, "Normal", 2);
        game.getActivePlayers().get(1).getSpaceship().getTiles()[2][2].addComponent(game.getActivePlayers().get(1).getSpaceship().getTiles(), cabin3, true);

        Cabin cabin4 = new Cabin("iconCabin", connectors, "Normal", 2);
        game.getActivePlayers().get(1).getSpaceship().getTiles()[3][3].addComponent(game.getActivePlayers().get(1).getSpaceship().getTiles(), cabin4, true);

        Cabin cabin5 = new Cabin("iconCabin", connectors, "Normal", 2);
        game.getActivePlayers().get(1).getSpaceship().getTiles()[2][4].addComponent(game.getActivePlayers().get(1).getSpaceship().getTiles(), cabin5, true);


        //creazione equipaggio
        Crew crew1 = new Crew(CrewType.HUMAN);
        Crew crew2 = new Crew(CrewType.HUMAN);
        Crew crew3 = new Crew(CrewType.HUMAN);
        Crew crew4 = new Crew(CrewType.HUMAN);
        Crew crew5 = new Crew(CrewType.HUMAN);
        Crew crew6 = new Crew(CrewType.HUMAN);

        Crew crew7 = new Crew(CrewType.HUMAN);
        Crew crew8 = new Crew(CrewType.HUMAN);
        Crew crew9 = new Crew(CrewType.HUMAN);
        Crew crew10 = new Crew(CrewType.HUMAN);
        Crew crew11 = new Crew(CrewType.HUMAN);
        Crew crew12 = new Crew(CrewType.HUMAN);
        Crew crew13 = new Crew(CrewType.HUMAN);
        Crew crew14 = new Crew(CrewType.HUMAN);

        //inizzializzazione equipaggio sulla nave
        centralCabin1.addCrew(crew1, 0);
        centralCabin1.addCrew(crew2, 1);
        cabin1.addCrew(crew3, 0);
        cabin1.addCrew(crew4, 1);
        cabin2.addCrew(crew5, 0);
        cabin2.addCrew(crew6, 1);

        centralCabin2.addCrew(crew7, 0);
        centralCabin2.addCrew(crew8, 1);
        cabin3.addCrew(crew9, 0);
        cabin3.addCrew(crew10, 1);
        cabin4.addCrew(crew11, 0);
        cabin4.addCrew(crew12, 1);
        cabin5.addCrew(crew13, 0);
        cabin5.addCrew(crew14, 1);

        //creazione goods
        Good good1 = new Good(GoodType.YELLOW);
        Good good2 = new Good(GoodType.GREEN);
        goods.add(good1);
        goods.add(good2);
    }

    @Test
    void testFirstPlayerPositive(){
        abandonedStationCard = new AbandonedStationCard("AbandonedStationIcon", GameLevel.FIRST_FLIGHT, 1, 5, goods);
        abandonedStationCard.discover(game);
        assertAll(
                () -> assertEquals(5, game.getActivePlayers().getFirst().getPosition()),
                () -> assertEquals(goods, game.getActivePlayers().getFirst().getGrantedResources()),
                () -> assertEquals(4, game.getActivePlayers().get(1).getPosition()),
                () -> assertEquals(0, game.getActivePlayers().get(1).getGrantedResources().size())
        );
    }

    @Test
    void testFirstPlayerNegativeAndSecondPlayerPositive(){
        abandonedStationCard = new AbandonedStationCard("AbandonedStationIcon", GameLevel.FIRST_FLIGHT, 1, 7, goods);
        abandonedStationCard.discover(game);
        assertAll(
                () -> assertEquals(6, game.getActivePlayers().getFirst().getPosition()),
                () -> assertEquals(0, game.getActivePlayers().getFirst().getGrantedResources().size()),
                () -> assertEquals(3, game.getActivePlayers().get(1).getPosition()),
                () -> assertEquals(goods, game.getActivePlayers().get(1).getGrantedResources())
        );
    }

    @Test
    void testAllNegative(){
        abandonedStationCard = new AbandonedStationCard("AbandonedStationIcon", GameLevel.FIRST_FLIGHT, 1, 9, goods);
        abandonedStationCard.discover(game);
        assertAll(
                () -> assertEquals(6, game.getActivePlayers().getFirst().getPosition()),
                () -> assertEquals(0, game.getActivePlayers().getFirst().getGrantedResources().size()),
                () -> assertEquals(4, game.getActivePlayers().get(1).getPosition()),
                () -> assertEquals(0, game.getActivePlayers().get(1).getGrantedResources().size())
        );
    }

    @Test
    void testFirstPlayerLimit(){
        abandonedStationCard = new AbandonedStationCard("AbandonedStationIcon", GameLevel.FIRST_FLIGHT, 1, 6, goods);
        abandonedStationCard.discover(game);
        assertAll(
                () -> assertEquals(5, game.getActivePlayers().getFirst().getPosition()),
                () -> assertEquals(goods, game.getActivePlayers().getFirst().getGrantedResources()),
                () -> assertEquals(4, game.getActivePlayers().get(1).getPosition()),
                () -> assertEquals(0, game.getActivePlayers().get(1).getGrantedResources().size())
        );
    }

    @Test
    void testSecondPlayerLimit(){
        abandonedStationCard = new AbandonedStationCard("AbandonedStationIcon", GameLevel.FIRST_FLIGHT, 1, 8, goods);
        abandonedStationCard.discover(game);
        assertAll(
                () -> assertEquals(6, game.getActivePlayers().getFirst().getPosition()),
                () -> assertEquals(0, game.getActivePlayers().getFirst().getGrantedResources().size()),
                () -> assertEquals(3, game.getActivePlayers().get(1).getPosition()),
                () -> assertEquals(goods, game.getActivePlayers().get(1).getGrantedResources())
        );
    }

    @Test
    void testCopy() {
        List<Good> goods = List.of(new Good(GoodType.BLUE), new Good(GoodType.GREEN));
        AbandonedStationCard original = new AbandonedStationCard("station.png", GameLevel.TWO, 4, 2, goods);
        AbandonedStationCard copy = (AbandonedStationCard) original.copy();

        assertNotSame(original, copy);
        assertEquals(original.getName(), copy.getName());
        assertEquals(original.getIcon(), copy.getIcon());
        assertEquals(original.getLevel(), copy.getLevel());
        assertEquals(original.getFlightDays(), copy.getFlightDays());
        assertEquals(original.getCrewRequired(), copy.getCrewRequired());
        assertEquals(original.getGoods(), copy.getGoods());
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