
package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.controller.server.GameController;
import it.polimi.ingsw.psp52.controller.server.PlayerController;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.components.CargoHold;
import it.polimi.ingsw.psp52.model.components.Connector;
import it.polimi.ingsw.psp52.model.components.ConnectorType;
import it.polimi.ingsw.psp52.model.resources.*;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.dto.ResourcePlacement;
import it.polimi.ingsw.psp52.view.messages.dto.ResourceTransaction;
import it.polimi.ingsw.psp52.view.messages.dto.UserCredentials;
import it.polimi.ingsw.psp52.view.server.MockVirtualView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import java.util.EnumMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PlanetsCardTest {

    Game game;
    PlanetsCard planetsCard;
    EnumMap<Direction, Connector> connectors;

    @BeforeEach
    void setUp() {
        // Crea giocatori
        List<Player> players = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            User user = new User(new UserCredentials("user" + i, "pswUser"));
            MockVirtualView view = new MockVirtualView();
            user.setVirtualView(view);
            Player player = new Player(user);
            player.bindController(new PlayerController(player));

            Tile[][] tiles = createSpaceshipTiles();
            player.setSpaceship(new Spaceship(4, 5, tiles, "icon"));

            players.add(player);
        }

        // Crea gioco
        this.game = new Game("test", GameLevel.FIRST_FLIGHT);
        game.getPlayers().addAll(players);
        game.bindController(new GameController(game));
        /*for (Player p : players) {
            p.bindController(new PlayerController(p));
            p.setSpaceship(new Spaceship(4, 5, createSpaceshipTiles(), "icon"));
        }*/

        game.startBuilding();
        game.startAdventure();
        game.getTurn().addAll(game.getActivePlayers());

        // Posiziona su mappa
        for (int i = 0; i < players.size(); i++) {
            int pos = game.getBoard().getStartPositions()[i];
            players.get(i).setPosition(pos);
            game.getBoard().getPath()[pos].setOccupied(true);
        }

        connectors = new EnumMap<>(Direction.class);
        for (Direction direction : Direction.values()) {
            connectors.put(direction, new Connector(ConnectorType.UNIVERSAL));
        }

        // Crea lista pianeti
        List<Planet> planets = new ArrayList<>();
        Planet planet0 = new Planet("planet0Icon", new ArrayList<>());
        planet0.getGoods().add(new Good(GoodType.BLUE));
        planets.add(planet0);

        Planet planet1 = new Planet("planet1Icon", new ArrayList<>());
        planet1.getGoods().add(new Good(GoodType.GREEN));
        planets.add(planet1);

        this.planetsCard = new PlanetsCard("planetsIcon", GameLevel.FIRST_FLIGHT, 2, planets);
    }

    private Tile[][] createSpaceshipTiles() {
        Tile[][] tiles = new Tile[5][7];
        for (int i = 0; i < tiles.length; i++) {
            for (int j = 0; j < tiles[i].length; j++) {
                tiles[i][j] = (j == 0 || j == 6 || (j == 3 && i == 4)) ? new EmptyTile(i, j) : new BuildingTile(i, j);
            }
        }
        return tiles;
    }

    @Test
    void testPlanetsCard_twoPlayers_landingDifferentPlanets() {
        Player player1 = game.getActivePlayers().get(0);
        Player player2 = game.getActivePlayers().get(1);

        int initialPosition1 = player1.getPosition();
        int initialPosition2 = player2.getPosition();

        // Aggiungi CargoHold per entrambi i giocatori
        CargoHold cargo1 = new CargoHold("cargoIcon", new EnumMap<>(connectors), "Normal", 2);
        player1.getSpaceship().getTiles()[1][3].addComponent(player1.getSpaceship().getTiles(), cargo1, true);
        //player1.getController().getCargoHolds().add(cargo1);

        CargoHold cargo2 = new CargoHold("cargoIcon", new EnumMap<>(connectors), "Normal", 2);
        player2.getSpaceship().getTiles()[1][3].addComponent(player2.getSpaceship().getTiles(), cargo2, true);
        //player2.getController().getCargoHolds().add(cargo2);

        // Avvio carta
        game.getController().nextGamePhase();
        game.getController().nextGamePhase();
        planetsCard.discover(game);

        
        // Fai atterrare Player1 su planet0
        player1.getUser().getVirtualView().setUser(player1.getUser());
        Message<?> message = player1.getUser().getVirtualView().handleMessage(
                new Message<>("card/planets/land", 0)
        );
        // Fai depositare la merce guadagnata nel CargoHold di Player1
        message = player1.getUser().getVirtualView().handleMessage(
                new Message<>("card/planets/resources-transaction", new ResourceTransaction[]{
                        new ResourceTransaction(
                                ResourcePlacement.GRANTED_BUFFER,
                                ResourcePlacement.COMPONENT,
                                0,     // Prima risorsa nel granted buffer
                                1, 3,  // Coordinate CargoHold: row 1, col 2
                                0      // Slot 0 del CargoHold
                        )
                })
        );


        // Fai tentare a Player2 di atterrare su planet0 (che è già occupato)
        player2.getUser().getVirtualView().setUser(player2.getUser());
        message = player2.getUser().getVirtualView().handleMessage(
                new Message<>("card/planets/land", 0)
        );


        // Fai atterrare Player2 su planet1
        message = player2.getUser().getVirtualView().handleMessage(
                new Message<>("card/planets/land", 1)
        );
        // Fai depositare la merce guadagnata nel CargoHold di Player2
        message = player2.getUser().getVirtualView().handleMessage(
                new Message<>("card/planets/resources-transaction", new ResourceTransaction[]{
                        new ResourceTransaction(
                                ResourcePlacement.GRANTED_BUFFER,
                                ResourcePlacement.COMPONENT,
                                0,     // Prima risorsa nel granted buffer
                                1, 3,  // Coordinate CargoHold: row 1, col 2
                                0      // Slot 0 del CargoHold
                        )
                })
        );


        // Asserzioni

        assertNotEquals(initialPosition1, player1.getPosition(), "Player1 deve essersi mosso (cambiato posizione).");
        assertEquals(1, player1.getPosition(), "Player1 deve essersi mosso (cambiato posizione).");
        assertNotEquals(initialPosition2, player2.getPosition(), "Player2 deve essersi mosso (cambiato posizione).");
        assertEquals(17, player2.getPosition(), "Player2 deve essersi mosso (cambiato posizione).");

        assertTrue(player1.getPosition() < initialPosition1 || player1.getPosition() > initialPosition1,
                "Player1 deve essersi mosso indietro oppure aver fatto wrap-around.");
        assertTrue(player2.getPosition() < initialPosition2 || player2.getPosition() > initialPosition2,
                "Player2 deve essersi mosso indietro oppure aver fatto wrap-around.");

        // Player1 deve avere almeno una Good nella spaceship
        boolean hasGood1 = player1.getController().getCargoHolds().stream()
                .flatMap(cargo -> cargo.getGoods().stream())
                .findAny()
                .isPresent();
        assertTrue(hasGood1, "Player1 deve avere almeno una Good nella nave.");

        // Player2 deve avere almeno una Good nella spaceship
        boolean hasGood2 = player2.getController().getCargoHolds().stream()
                .flatMap(cargo -> cargo.getGoods().stream())
                .findAny()
                .isPresent();
        assertTrue(hasGood2, "Player2 deve avere almeno una Good nella nave.");

        // I pianeti devono risultare occupati
        assertTrue(planetsCard.getPlanets().get(0).isOccupied(), "Planet 0 deve risultare occupato.");
        assertTrue(planetsCard.getPlanets().get(1).isOccupied(), "Planet 1 deve risultare occupato.");

        // Copertura flightDays
        assertEquals(2, planetsCard.getFlightDays(), "La carta deve avere 2 flight days.");
    }

}

