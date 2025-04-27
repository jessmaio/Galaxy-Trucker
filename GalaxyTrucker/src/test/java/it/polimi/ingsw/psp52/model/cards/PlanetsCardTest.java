package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.controller.server.GameController;
import it.polimi.ingsw.psp52.view.messages.dto.UserCredentials;
import it.polimi.ingsw.psp52.view.server.VirtualView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import it.polimi.ingsw.psp52.controller.server.PlayerController;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.resources.*;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PlanetsCardTest {
    Game game;
    List<Planet> planets;

    @BeforeEach
    void setUp() {
        //creazione players
        List<Player> players = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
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

        //creazione carta pianeti
        List<Good> goods1 = new ArrayList<>();
        List<Good> goods2 = new ArrayList<>();
        List<Good> goods3 = new ArrayList<>();
        Good good1 = new Good(GoodType.RED);
        Good good2 = new Good(GoodType.RED);
        Good good3 = new Good(GoodType.RED);
        Good good4 = new Good(GoodType.BLUE);
        Good good5 = new Good(GoodType.BLUE);
        Good good6 = new Good(GoodType.YELLOW);
        goods1.add(good1);
        goods1.add(good2);
        goods2.add(good3);
        goods2.add(good4);
        goods2.add(good5);
        goods3.add(good6);

        Planet planet1 = new Planet("planet1Icon", goods1);
        Planet planet2 = new Planet("planet2Icon", goods2);
        Planet planet3 = new Planet("planet3Icon", goods3);

        this.planets = new ArrayList<>();
        planets.add(planet1);
        planets.add(planet2);
        planets.add(planet3);

        //this.planetsCardTest = new PlanetsCard("PLANETS", "planetsCardIcon", GameLevel.FIRST_FLIGHT, 2, planets);
    }

    @Test
    void testAllOk() {
        PlanetsCard planetsCardTestOverride = new PlanetsCard("planetsCardIcon", GameLevel.FIRST_FLIGHT, 0, new ArrayList<>()){
            @Override
            public void discover(Game game){
                for (Player p : game.getActivePlayers()) {
                    int choice = game.getActivePlayers().indexOf(p);
                    if (choice >= 0 && choice < planets.size() && !planets.get(choice).isOccupied()){
                        planets.get(choice).setOccupied(true);
                        for (Good goods : planets.get(choice).getGoods()){
                            goods.grant(p,1);
                        }
                        game.changePosition(p, -2);
                    }
                }
            }
        };
        planetsCardTestOverride.discover(game);
        assertAll(
                () -> assertEquals(planets.getFirst().getGoods(), game.getActivePlayers().getFirst().getGrantedResources()),
                () -> assertEquals(planets.get(1).getGoods(), game.getActivePlayers().get(1).getGrantedResources()),
                () -> assertEquals(planets.get(2).getGoods(), game.getActivePlayers().get(2).getGrantedResources()),
                () -> assertEquals(0, game.getActivePlayers().get(3).getGrantedResources().size()),
                () -> assertEquals(0, game.getActivePlayers().getFirst().getLap()),
                () -> assertEquals(1, game.getActivePlayers().getFirst().getPosition()),
                () -> assertEquals(-1, game.getActivePlayers().get(1).getLap()),
                () -> assertEquals(17, game.getActivePlayers().get(1).getPosition()),
                () -> assertEquals(-1, game.getActivePlayers().get(2).getLap()),
                () -> assertEquals(16, game.getActivePlayers().get(2).getPosition()),
                () -> assertEquals(0, game.getActivePlayers().get(3).getLap()),
                () -> assertEquals(2, game.getActivePlayers().get(3).getPosition())
        );
    }

    @Test
    void testNoFirst() {
        PlanetsCard planetsCardTestOverride = new PlanetsCard("planetsCardIcon", GameLevel.FIRST_FLIGHT, 0, new ArrayList<>()){
            @Override
            public void discover(Game game){
                int choice;
                for (Player p : game.getActivePlayers()) {
                    if(game.getActivePlayers().indexOf(p) == 0){
                        choice = -1;
                    }else if(game.getActivePlayers().indexOf(p) == 1){
                        choice = 0;
                    }else if(game.getActivePlayers().indexOf(p) == 2){
                        choice = 1;
                    }else{
                        choice = 2;
                    }
                    if (choice >= 0 && choice < planets.size() && !planets.get(choice).isOccupied()){
                        planets.get(choice).setOccupied(true);
                        for (Good goods : planets.get(choice).getGoods()){
                            goods.grant(p,1);
                        }
                        game.changePosition(p, -2);
                    }
                }
            }
        };
        planetsCardTestOverride.discover(game);
        assertAll(
                () -> assertEquals(planets.getFirst().getGoods(), game.getActivePlayers().get(1).getGrantedResources()),
                () -> assertEquals(planets.get(1).getGoods(), game.getActivePlayers().get(2).getGrantedResources()),
                () -> assertEquals(planets.get(2).getGoods(), game.getActivePlayers().get(3).getGrantedResources()),
                () -> assertEquals(0, game.getActivePlayers().getFirst().getGrantedResources().size()),
                () -> assertEquals(0, game.getActivePlayers().getFirst().getLap()),
                () -> assertEquals(6, game.getActivePlayers().getFirst().getPosition()),
                () -> assertEquals(0, game.getActivePlayers().get(1).getLap()),
                () -> assertEquals(0, game.getActivePlayers().get(1).getPosition()),
                () -> assertEquals(-1, game.getActivePlayers().get(2).getLap()),
                () -> assertEquals(17, game.getActivePlayers().get(2).getPosition()),
                () -> assertEquals(-1, game.getActivePlayers().get(3).getLap()),
                () -> assertEquals(16, game.getActivePlayers().get(3).getPosition())
        );
    }

    @Test
    void testNoSecond() {
        PlanetsCard planetsCardTestOverride = new PlanetsCard("planetsCardIcon", GameLevel.FIRST_FLIGHT, 0, new ArrayList<>()){
            @Override
            public void discover(Game game){
                int choice;
                for (Player p : game.getActivePlayers()) {
                    if(game.getActivePlayers().indexOf(p) == 0){
                        choice = 0;
                    }else if(game.getActivePlayers().indexOf(p) == 1){
                        choice = -1;
                    }else if(game.getActivePlayers().indexOf(p) == 2){
                        choice = 1;
                    }else{
                        choice = 2;
                    }
                    if (choice >= 0 && choice < planets.size() && !planets.get(choice).isOccupied()){
                        planets.get(choice).setOccupied(true);
                        for (Good goods : planets.get(choice).getGoods()){
                            goods.grant(p,1);
                        }
                        game.changePosition(p, -2);
                    }
                }
            }
        };
        planetsCardTestOverride.discover(game);
        assertAll(
                () -> assertEquals(planets.getFirst().getGoods(), game.getActivePlayers().getFirst().getGrantedResources()),
                () -> assertEquals(planets.get(1).getGoods(), game.getActivePlayers().get(2).getGrantedResources()),
                () -> assertEquals(planets.get(2).getGoods(), game.getActivePlayers().get(3).getGrantedResources()),
                () -> assertEquals(0, game.getActivePlayers().get(1).getGrantedResources().size()),
                () -> assertEquals(0, game.getActivePlayers().getFirst().getLap()),
                () -> assertEquals(1, game.getActivePlayers().getFirst().getPosition()),
                () -> assertEquals(0, game.getActivePlayers().get(1).getLap()),
                () -> assertEquals(4, game.getActivePlayers().get(1).getPosition()),
                () -> assertEquals(-1, game.getActivePlayers().get(2).getLap()),
                () -> assertEquals(17, game.getActivePlayers().get(2).getPosition()),
                () -> assertEquals(-1, game.getActivePlayers().get(3).getLap()),
                () -> assertEquals(16, game.getActivePlayers().get(3).getPosition())
        );
    }


    @Test
    void testNoThird() {
        PlanetsCard planetsCardTestOverride = new PlanetsCard("planetsCardIcon", GameLevel.FIRST_FLIGHT, 0, new ArrayList<>()){
            @Override
            public void discover(Game game){
                int choice;
                for (Player p : game.getActivePlayers()) {
                    if(game.getActivePlayers().indexOf(p) == 0){
                        choice = 0;
                    }else if(game.getActivePlayers().indexOf(p) == 1){
                        choice = 1;
                    }else if(game.getActivePlayers().indexOf(p) == 2){
                        choice = -1;
                    }else{
                        choice = 2;
                    }
                    if (choice >= 0 && choice < planets.size() && !planets.get(choice).isOccupied()){
                        planets.get(choice).setOccupied(true);
                        for (Good goods : planets.get(choice).getGoods()){
                            goods.grant(p,1);
                        }
                        game.changePosition(p, -2);
                    }
                }
            }
        };
        planetsCardTestOverride.discover(game);
        assertAll(
                () -> assertEquals(planets.getFirst().getGoods(), game.getActivePlayers().getFirst().getGrantedResources()),
                () -> assertEquals(planets.get(1).getGoods(), game.getActivePlayers().get(1).getGrantedResources()),
                () -> assertEquals(planets.get(2).getGoods(), game.getActivePlayers().get(3).getGrantedResources()),
                () -> assertEquals(0, game.getActivePlayers().get(2).getGrantedResources().size()),
                () -> assertEquals(0, game.getActivePlayers().getFirst().getLap()),
                () -> assertEquals(1, game.getActivePlayers().getFirst().getPosition()),
                () -> assertEquals(-1, game.getActivePlayers().get(1).getLap()),
                () -> assertEquals(17, game.getActivePlayers().get(1).getPosition()),
                () -> assertEquals(0, game.getActivePlayers().get(2).getLap()),
                () -> assertEquals(3, game.getActivePlayers().get(2).getPosition()),
                () -> assertEquals(-1, game.getActivePlayers().get(3).getLap()),
                () -> assertEquals(16, game.getActivePlayers().get(3).getPosition())
        );
    }

    @Test
    void testNoFirstAndSecond() {
        PlanetsCard planetsCardTestOverride = new PlanetsCard("planetsCardIcon", GameLevel.FIRST_FLIGHT, 0, new ArrayList<>()){
            @Override
            public void discover(Game game){
                int choice;
                for (Player p : game.getActivePlayers()) {
                    if(game.getActivePlayers().indexOf(p) == 0){
                        choice = -1;
                    }else if(game.getActivePlayers().indexOf(p) == 1){
                        choice = -1;
                    }else if(game.getActivePlayers().indexOf(p) == 2){
                        choice = 0;
                    }else{
                        choice = 2;
                    }
                    if (choice >= 0 && choice < planets.size() && !planets.get(choice).isOccupied()){
                        planets.get(choice).setOccupied(true);
                        for (Good goods : planets.get(choice).getGoods()){
                            goods.grant(p,1);
                        }
                        game.changePosition(p, -2);
                    }
                }
            }
        };
        planetsCardTestOverride.discover(game);
        assertAll(
                () -> assertEquals(planets.getFirst().getGoods(), game.getActivePlayers().get(2).getGrantedResources()),
                () -> assertEquals(planets.get(2).getGoods(), game.getActivePlayers().get(3).getGrantedResources()),
                () -> assertEquals(0, game.getActivePlayers().getFirst().getGrantedResources().size()),
                () -> assertEquals(0, game.getActivePlayers().get(1).getGrantedResources().size()),
                () -> assertEquals(0, game.getActivePlayers().getFirst().getLap()),
                () -> assertEquals(6, game.getActivePlayers().getFirst().getPosition()),
                () -> assertEquals(0, game.getActivePlayers().get(1).getLap()),
                () -> assertEquals(4, game.getActivePlayers().get(1).getPosition()),
                () -> assertEquals(0, game.getActivePlayers().get(2).getLap()),
                () -> assertEquals(0, game.getActivePlayers().get(2).getPosition()),
                () -> assertEquals(-1, game.getActivePlayers().get(3).getLap()),
                () -> assertEquals(17, game.getActivePlayers().get(3).getPosition())
        );
    }

    @Test
    void testNoFirstAndThird() {
        PlanetsCard planetsCardTestOverride = new PlanetsCard("planetsCardIcon", GameLevel.FIRST_FLIGHT, 0, new ArrayList<>()){
            @Override
            public void discover(Game game){
                int choice;
                for (Player p : game.getActivePlayers()) {
                    if(game.getActivePlayers().indexOf(p) == 0){
                        choice = -1;
                    }else if(game.getActivePlayers().indexOf(p) == 1){
                        choice = 1;
                    }else if(game.getActivePlayers().indexOf(p) == 2){
                        choice = -1;
                    }else{
                        choice = 2;
                    }
                    if (choice >= 0 && choice < planets.size() && !planets.get(choice).isOccupied()){
                        planets.get(choice).setOccupied(true);
                        for (Good goods : planets.get(choice).getGoods()){
                            goods.grant(p,1);
                        }
                        game.changePosition(p, -2);
                    }
                }
            }
        };
        planetsCardTestOverride.discover(game);
        assertAll(
                () -> assertEquals(planets.get(1).getGoods(), game.getActivePlayers().get(1).getGrantedResources()),
                () -> assertEquals(planets.get(2).getGoods(), game.getActivePlayers().get(3).getGrantedResources()),
                () -> assertEquals(0, game.getActivePlayers().getFirst().getGrantedResources().size()),
                () -> assertEquals(0, game.getActivePlayers().get(2).getGrantedResources().size()),
                () -> assertEquals(0, game.getActivePlayers().getFirst().getLap()),
                () -> assertEquals(6, game.getActivePlayers().getFirst().getPosition()),
                () -> assertEquals(0, game.getActivePlayers().get(1).getLap()),
                () -> assertEquals(0, game.getActivePlayers().get(1).getPosition()),
                () -> assertEquals(0, game.getActivePlayers().get(2).getLap()),
                () -> assertEquals(3, game.getActivePlayers().get(2).getPosition()),
                () -> assertEquals(-1, game.getActivePlayers().get(3).getLap()),
                () -> assertEquals(17, game.getActivePlayers().get(3).getPosition())
        );
    }

    @Test
    void testNoFirstAndFourth() {
        PlanetsCard planetsCardTestOverride = new PlanetsCard("planetsCardIcon", GameLevel.FIRST_FLIGHT, 0, new ArrayList<>()){
            @Override
            public void discover(Game game){
                int choice;
                for (Player p : game.getActivePlayers()) {
                    if(game.getActivePlayers().indexOf(p) == 0){
                        choice = -1;
                    }else if(game.getActivePlayers().indexOf(p) == 1){
                        choice = 1;
                    }else if(game.getActivePlayers().indexOf(p) == 2){
                        choice = 0;
                    }else{
                        choice = -1;
                    }
                    if (choice >= 0 && choice < planets.size() && !planets.get(choice).isOccupied()){
                        planets.get(choice).setOccupied(true);
                        for (Good goods : planets.get(choice).getGoods()){
                            goods.grant(p,1);
                        }
                        game.changePosition(p, -2);
                    }
                }
            }
        };
        planetsCardTestOverride.discover(game);
        assertAll(
                () -> assertEquals(planets.getFirst().getGoods(), game.getActivePlayers().get(2).getGrantedResources()),
                () -> assertEquals(planets.get(1).getGoods(), game.getActivePlayers().get(1).getGrantedResources()),
                () -> assertEquals(0, game.getActivePlayers().getFirst().getGrantedResources().size()),
                () -> assertEquals(0, game.getActivePlayers().get(3).getGrantedResources().size()),
                () -> assertEquals(0, game.getActivePlayers().getFirst().getLap()),
                () -> assertEquals(6, game.getActivePlayers().getFirst().getPosition()),
                () -> assertEquals(0, game.getActivePlayers().get(1).getLap()),
                () -> assertEquals(0, game.getActivePlayers().get(1).getPosition()),
                () -> assertEquals(-1, game.getActivePlayers().get(2).getLap()),
                () -> assertEquals(17, game.getActivePlayers().get(2).getPosition()),
                () -> assertEquals(0, game.getActivePlayers().get(3).getLap()),
                () -> assertEquals(2, game.getActivePlayers().get(3).getPosition())
        );
    }

    @Test
    void testOnlyFirst() {
        PlanetsCard planetsCardTestOverride = new PlanetsCard("planetsCardIcon", GameLevel.FIRST_FLIGHT, 0, new ArrayList<>()){
            @Override
            public void discover(Game game){
                int choice;
                for (Player p : game.getActivePlayers()) {
                    if(game.getActivePlayers().indexOf(p) == 0){
                        choice = 2;
                    }else if(game.getActivePlayers().indexOf(p) == 1){
                        choice = -1;
                    }else if(game.getActivePlayers().indexOf(p) == 2){
                        choice = -1;
                    }else{
                        choice = -1;
                    }
                    if (choice >= 0 && choice < planets.size() && !planets.get(choice).isOccupied()){
                        planets.get(choice).setOccupied(true);
                        for (Good goods : planets.get(choice).getGoods()){
                            goods.grant(p,1);
                        }
                        game.changePosition(p, -2);
                    }
                }
            }
        };
        planetsCardTestOverride.discover(game);
        assertAll(
                () -> assertEquals(planets.get(2).getGoods(), game.getActivePlayers().getFirst().getGrantedResources()),
                () -> assertEquals(0, game.getActivePlayers().get(1).getGrantedResources().size()),
                () -> assertEquals(0, game.getActivePlayers().get(2).getGrantedResources().size()),
                () -> assertEquals(0, game.getActivePlayers().get(3).getGrantedResources().size()),
                () -> assertEquals(0, game.getActivePlayers().getFirst().getLap()),
                () -> assertEquals(1, game.getActivePlayers().getFirst().getPosition()),
                () -> assertEquals(0, game.getActivePlayers().get(1).getLap()),
                () -> assertEquals(4, game.getActivePlayers().get(1).getPosition()),
                () -> assertEquals(0, game.getActivePlayers().get(2).getLap()),
                () -> assertEquals(3, game.getActivePlayers().get(2).getPosition()),
                () -> assertEquals(0, game.getActivePlayers().get(3).getLap()),
                () -> assertEquals(2, game.getActivePlayers().get(3).getPosition())
        );
    }

    @Test
    void testOnlySecond() {
        PlanetsCard planetsCardTestOverride = new PlanetsCard("planetsCardIcon", GameLevel.FIRST_FLIGHT, 0, new ArrayList<>()){
            @Override
            public void discover(Game game){
                int choice;
                for (Player p : game.getActivePlayers()) {
                    if(game.getActivePlayers().indexOf(p) == 0){
                        choice = -1;
                    }else if(game.getActivePlayers().indexOf(p) == 1){
                        choice = 0;
                    }else if(game.getActivePlayers().indexOf(p) == 2){
                        choice = -1;
                    }else{
                        choice = -1;
                    }
                    if (choice >= 0 && choice < planets.size() && !planets.get(choice).isOccupied()){
                        planets.get(choice).setOccupied(true);
                        for (Good goods : planets.get(choice).getGoods()){
                            goods.grant(p,1);
                        }
                        game.changePosition(p, -2);
                    }
                }
            }
        };
        planetsCardTestOverride.discover(game);
        assertAll(
                () -> assertEquals(planets.getFirst().getGoods(), game.getActivePlayers().get(1).getGrantedResources()),
                () -> assertEquals(0, game.getActivePlayers().getFirst().getGrantedResources().size()),
                () -> assertEquals(0, game.getActivePlayers().get(2).getGrantedResources().size()),
                () -> assertEquals(0, game.getActivePlayers().get(3).getGrantedResources().size()),
                () -> assertEquals(0, game.getActivePlayers().getFirst().getLap()),
                () -> assertEquals(6, game.getActivePlayers().getFirst().getPosition()),
                () -> assertEquals(0, game.getActivePlayers().get(1).getLap()),
                () -> assertEquals(0, game.getActivePlayers().get(1).getPosition()),
                () -> assertEquals(0, game.getActivePlayers().get(2).getLap()),
                () -> assertEquals(3, game.getActivePlayers().get(2).getPosition()),
                () -> assertEquals(0, game.getActivePlayers().get(3).getLap()),
                () -> assertEquals(2, game.getActivePlayers().get(3).getPosition())
        );
    }

    @Test
    void testOnlyFourth() {
        PlanetsCard planetsCardTestOverride = new PlanetsCard("planetsCardIcon", GameLevel.FIRST_FLIGHT, 0, new ArrayList<>()){
            @Override
            public void discover(Game game){
                int choice;
                for (Player p : game.getActivePlayers()) {
                    if(game.getActivePlayers().indexOf(p) == 0){
                        choice = -1;
                    }else if(game.getActivePlayers().indexOf(p) == 1){
                        choice = -1;
                    }else if(game.getActivePlayers().indexOf(p) == 2){
                        choice = -1;
                    }else{
                        choice = 1;
                    }
                    if (choice >= 0 && choice < planets.size() && !planets.get(choice).isOccupied()){
                        planets.get(choice).setOccupied(true);
                        for (Good goods : planets.get(choice).getGoods()){
                            goods.grant(p,1);
                        }
                        game.changePosition(p, -2);
                    }
                }
            }
        };
        planetsCardTestOverride.discover(game);
        assertAll(
                () -> assertEquals(planets.get(1).getGoods(), game.getActivePlayers().get(3).getGrantedResources()),
                () -> assertEquals(0, game.getActivePlayers().getFirst().getGrantedResources().size()),
                () -> assertEquals(0, game.getActivePlayers().get(1).getGrantedResources().size()),
                () -> assertEquals(0, game.getActivePlayers().get(2).getGrantedResources().size()),
                () -> assertEquals(0, game.getActivePlayers().getFirst().getLap()),
                () -> assertEquals(6, game.getActivePlayers().getFirst().getPosition()),
                () -> assertEquals(0, game.getActivePlayers().get(1).getLap()),
                () -> assertEquals(4, game.getActivePlayers().get(1).getPosition()),
                () -> assertEquals(0, game.getActivePlayers().get(2).getLap()),
                () -> assertEquals(3, game.getActivePlayers().get(2).getPosition()),
                () -> assertEquals(0, game.getActivePlayers().get(3).getLap()),
                () -> assertEquals(0, game.getActivePlayers().get(3).getPosition())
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
        List<Good> goods = new ArrayList<>();
        goods.add(new Good(GoodType.RED));
        goods.add(new Good(GoodType.BLUE));

        Planet original = new Planet("planetIcon", goods);
        original.setId(42);
        original.setOccupied(true);

        Planet copy = original.copy();

        assertNotSame(original, copy);
        assertEquals(original.getIcon(), copy.getIcon());
        assertEquals(-1, copy.getId()); // perché il costruttore copia forza id = -1
        assertFalse(copy.isOccupied());
        assertEquals(original.getGoods().size(), copy.getGoods().size());
        for (int i = 0; i < goods.size(); i++) {
            assertNotSame(original.getGoods().get(i), copy.getGoods().get(i));
            assertEquals(original.getGoods().get(i).getGoodType(), copy.getGoods().get(i).getGoodType());
        }
    }



    @Test
    void copyTest() {
        List<Planet> originalPlanets = new ArrayList<>();
        List<Good> goods = new ArrayList<>();
        goods.add(new Good(GoodType.RED));
        goods.add(new Good(GoodType.BLUE));
        Planet planet = new Planet("planetIcon", goods);
        originalPlanets.add(planet);

        PlanetsCard original = new PlanetsCard("planetsCardIcon", GameLevel.FIRST_FLIGHT, 2, originalPlanets);
        PlanetsCard copy = (PlanetsCard) original.copy();

        assertNotSame(original, copy);
        assertEquals(original.getName(), copy.getName());
        assertEquals(original.getIcon(), copy.getIcon());
        assertEquals(original.getLevel(), copy.getLevel());
        assertEquals(original.getFlightDays(), copy.getFlightDays());

        List<Planet> copyPlanets = copy.getPlanets();
        assertEquals(originalPlanets.size(), copyPlanets.size());

        for (int i = 0; i < originalPlanets.size(); i++) {
            Planet originalPlanet = originalPlanets.get(i);
            Planet copiedPlanet = copyPlanets.get(i);

            assertNotSame(originalPlanet, copiedPlanet);
            assertEquals(originalPlanet.getIcon(), copiedPlanet.getIcon());
            assertEquals(originalPlanet.getGoods().size(), copiedPlanet.getGoods().size());
            for (int j = 0; j < originalPlanet.getGoods().size(); j++) {
                assertEquals(originalPlanet.getGoods().get(j).getGoodType(),
                        copiedPlanet.getGoods().get(j).getGoodType());
                assertNotSame(originalPlanet.getGoods().get(j), copiedPlanet.getGoods().get(j));
            }
        }
    }

}