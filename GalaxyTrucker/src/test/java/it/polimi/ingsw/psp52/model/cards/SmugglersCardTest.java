package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.controller.server.GameController;
import it.polimi.ingsw.psp52.controller.server.PlayerController;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.components.*;
import it.polimi.ingsw.psp52.model.resources.*;
import it.polimi.ingsw.psp52.view.messages.dto.UserCredentials;
import it.polimi.ingsw.psp52.view.server.VirtualView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SmugglersCardTest {
    Game game;
    SmugglersCard smugglersCard;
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

        //inizzializzazione cannoni
        Cannon cannon1 = new Cannon("iconCannon", connectors, 1f, 0);
        game.getActivePlayers().getFirst().getSpaceship().getTiles()[2][3].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), cannon1, true);
        Cannon cannon2 = new Cannon("iconCannon", connectors, 1f, 0);
        game.getActivePlayers().getFirst().getSpaceship().getTiles()[2][1].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), cannon2, true);
        Cannon cannon3 = new Cannon("iconCannon", connectors, 1f, 0);
        game.getActivePlayers().getFirst().getSpaceship().getTiles()[2][4].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), cannon3, true);

        Cannon cannon4 = new Cannon("iconCannon", connectors, 1f, 0);
        game.getActivePlayers().get(1).getSpaceship().getTiles()[2][3].addComponent(game.getActivePlayers().get(1).getSpaceship().getTiles(), cannon4, true);
        Cannon cannon5 = new Cannon("iconCannon", connectors, 1f, 0);
        game.getActivePlayers().get(1).getSpaceship().getTiles()[2][1].addComponent(game.getActivePlayers().get(1).getSpaceship().getTiles(), cannon5, true);
        Cannon cannon6 = new Cannon("iconCannon", connectors, 1f, 0);
        game.getActivePlayers().get(1).getSpaceship().getTiles()[2][4].addComponent(game.getActivePlayers().get(1).getSpaceship().getTiles(), cannon6, true);
        Cannon cannon7 = new Cannon("iconCannon", connectors, 1f, 0);
        game.getActivePlayers().get(1).getSpaceship().getTiles()[2][5].addComponent(game.getActivePlayers().get(1).getSpaceship().getTiles(), cannon7, true);
        Cannon cannon8 = new Cannon("iconCannon", connectors, 1f, 0);
        game.getActivePlayers().get(1).getSpaceship().getTiles()[2][2].addComponent(game.getActivePlayers().get(1).getSpaceship().getTiles(), cannon8, true);

        CargoHold cargoHold1 = new CargoHold("iconCargoHold", connectors, "Special", 3);
        game.getActivePlayers().getFirst().getSpaceship().getTiles()[3][3].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), cargoHold1, true);
        CargoHold cargoHold2 = new CargoHold("iconCargoHold", connectors, "Special", 3);
        game.getActivePlayers().getFirst().getSpaceship().getTiles()[3][4].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), cargoHold2, true);

        CargoHold cargoHold3 = new CargoHold("iconCargoHold", connectors, "Special", 3);
        game.getActivePlayers().get(1).getSpaceship().getTiles()[3][3].addComponent(game.getActivePlayers().get(1).getSpaceship().getTiles(), cargoHold3, true);
        CargoHold cargoHold4 = new CargoHold("iconCargoHold", connectors, "Special", 3);
        game.getActivePlayers().get(1).getSpaceship().getTiles()[3][4].addComponent(game.getActivePlayers().get(1).getSpaceship().getTiles(), cargoHold4, true);

        //creazione good to grant
        Good good1 = new Good(GoodType.YELLOW);
        Good good2 = new Good(GoodType.GREEN);
        Good good3 = new Good(GoodType.BLUE);
        goods.add(good1);
        goods.add(good2);
        goods.add(good3);

        //creazione good to revoke
        Good good4 = new Good(GoodType.RED);
        Good good5 = new Good(GoodType.RED);
        Good good6 = new Good(GoodType.GREEN);
        Good good7 = new Good(GoodType.BLUE);
        Good good8 = new Good(GoodType.YELLOW);

        Good good9 = new Good(GoodType.RED);
        Good good10 = new Good(GoodType.RED);
        Good good11 = new Good(GoodType.GREEN);
        Good good12 = new Good(GoodType.BLUE);
        Good good13 = new Good(GoodType.YELLOW);

        cargoHold1.addGood(good4, 0);
        cargoHold1.addGood(good5, 1);
        cargoHold1.addGood(good6, 2);
        cargoHold2.addGood(good7, 0);
        cargoHold2.addGood(good8, 1);
        cargoHold3.addGood(good9, 0);
        cargoHold3.addGood(good10, 1);
        cargoHold3.addGood(good11, 2);
        cargoHold4.addGood(good12, 0);
        cargoHold4.addGood(good13, 1);
    }

    @Test
    void testFirstPlayerPositive() {
        smugglersCard = new SmugglersCard("SmugglersIcon", GameLevel.FIRST_FLIGHT, 1, 2, 2, goods);
        smugglersCard.discover(game);
        assertAll(
                () -> assertEquals(5, game.getActivePlayers().getFirst().getPosition()),
                () -> assertEquals(goods, game.getActivePlayers().getFirst().getGrantedResources()),
                () -> assertEquals(0, game.getActivePlayers().getFirst().getRevokedResources().size()),
                () -> assertEquals(4, game.getActivePlayers().get(1).getPosition()),
                () -> assertEquals(0, game.getActivePlayers().get(1).getGrantedResources().size()),
                () -> assertEquals(0, game.getActivePlayers().get(1).getRevokedResources().size())
        );
    }

    @Test
    void testFirstPlayerNegativeAndSecondPlayerPositive() {
        smugglersCard = new SmugglersCard("SmugglersIcon", GameLevel.FIRST_FLIGHT, 1, 4, 2, goods);
        smugglersCard.discover(game);
        assertAll(
                () -> assertEquals(6, game.getActivePlayers().getFirst().getPosition()),
                () -> assertEquals(0, game.getActivePlayers().getFirst().getGrantedResources().size()),
                () -> assertEquals(2, game.getActivePlayers().getFirst().getRevokedResources().size()),
                () -> assertEquals(3, game.getActivePlayers().get(1).getPosition()),
                () -> assertEquals(goods, game.getActivePlayers().get(1).getGrantedResources()),
                () -> assertEquals(0, game.getActivePlayers().get(1).getRevokedResources().size())
        );
    }

    @Test
    void testAllNegative() {
        smugglersCard = new SmugglersCard("SmugglersIcon", GameLevel.FIRST_FLIGHT, 1, 6, 2, goods);
        smugglersCard.discover(game);
        assertAll(
                () -> assertEquals(6, game.getActivePlayers().getFirst().getPosition()),
                () -> assertEquals(0, game.getActivePlayers().getFirst().getGrantedResources().size()),
                () -> assertEquals(2, game.getActivePlayers().getFirst().getRevokedResources().size()),
                () -> assertEquals(4, game.getActivePlayers().get(1).getPosition()),
                () -> assertEquals(0, game.getActivePlayers().get(1).getGrantedResources().size()),
                () -> assertEquals(2, game.getActivePlayers().get(1).getRevokedResources().size())
        );
    }

    @Test
    void testFirstPlayerDrawAndSecondPlayerPositive() {
        smugglersCard = new SmugglersCard("SmugglersIcon", GameLevel.FIRST_FLIGHT, 1, 3, 2, goods);
        smugglersCard.discover(game);
        assertAll(
                () -> assertEquals(6, game.getActivePlayers().getFirst().getPosition()),
                () -> assertEquals(0, game.getActivePlayers().getFirst().getGrantedResources().size()),
                () -> assertEquals(0, game.getActivePlayers().getFirst().getRevokedResources().size()),
                () -> assertEquals(3, game.getActivePlayers().get(1).getPosition()),
                () -> assertEquals(goods, game.getActivePlayers().get(1).getGrantedResources()),
                () -> assertEquals(0, game.getActivePlayers().get(1).getRevokedResources().size())
        );
    }

    @Test
    void testFirstPlayerDrawAndSecondPlayerNegative() {
        smugglersCard = new SmugglersCard("SmugglersIcon", GameLevel.FIRST_FLIGHT, 1, 3, 2, goods);
        for(int i = 3; i < 6; i++){
            game.getActivePlayers().get(1).getSpaceship().getTiles()[2][i].addComponent(game.getActivePlayers().get(1).getSpaceship().getTiles(), new SewerPipes("sewerPipesIcon", connectors), true);
        }
        smugglersCard.discover(game);
        assertAll(
                () -> assertEquals(6, game.getActivePlayers().getFirst().getPosition()),
                () -> assertEquals(0, game.getActivePlayers().getFirst().getGrantedResources().size()),
                () -> assertEquals(0, game.getActivePlayers().getFirst().getRevokedResources().size()),
                () -> assertEquals(4, game.getActivePlayers().get(1).getPosition()),
                () -> assertEquals(0, game.getActivePlayers().get(1).getGrantedResources().size()),
                () -> assertEquals(2, game.getActivePlayers().get(1).getRevokedResources().size())
        );
    }

    @Test
    void testSecondPlayerDraw() {
        smugglersCard = new SmugglersCard("SmugglersIcon", GameLevel.FIRST_FLIGHT, 1, 5, 2, goods);
        smugglersCard.discover(game);
        assertAll(
                () -> assertEquals(6, game.getActivePlayers().getFirst().getPosition()),
                () -> assertEquals(0, game.getActivePlayers().getFirst().getGrantedResources().size()),
                () -> assertEquals(2, game.getActivePlayers().getFirst().getRevokedResources().size()),
                () -> assertEquals(4, game.getActivePlayers().get(1).getPosition()),
                () -> assertEquals(0, game.getActivePlayers().get(1).getGrantedResources().size()),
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
        List<Good> originalGoods = new ArrayList<>();
        originalGoods.add(new Good(GoodType.RED));
        originalGoods.add(new Good(GoodType.BLUE));

        SmugglersCard original = new SmugglersCard("iconSmugglers", GameLevel.FIRST_FLIGHT, 2, 5, 3, originalGoods);
        SmugglersCard copy = (SmugglersCard) original.copy();

        assertNotSame(original, copy);
        assertEquals(original.getName(), copy.getName());
        assertEquals(original.getIcon(), copy.getIcon());
        assertEquals(original.getLevel(), copy.getLevel());
        assertEquals(original.getFlightDays(), copy.getFlightDays());
        assertEquals(original.getRequiredFirepower(), copy.getRequiredFirepower());
        assertEquals(original.getGoodsLost(), copy.getGoodsLost());
        assertEquals(original.getGoods().size(), copy.getGoods().size());

        for (int i = 0; i < originalGoods.size(); i++) {
            assertNotSame(original.getGoods().get(i), copy.getGoods().get(i));
            assertEquals(original.getGoods().get(i).getGoodType(), copy.getGoods().get(i).getGoodType());
        }
    }

}