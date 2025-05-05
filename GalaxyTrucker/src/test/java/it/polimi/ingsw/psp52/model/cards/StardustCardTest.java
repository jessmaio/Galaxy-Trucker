package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.controller.server.GameController;
import it.polimi.ingsw.psp52.controller.server.PlayerController;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.components.*;

import it.polimi.ingsw.psp52.model.resources.Crew;
import it.polimi.ingsw.psp52.model.resources.CrewType;
import it.polimi.ingsw.psp52.view.server.MockVirtualView;
import it.polimi.ingsw.psp52.view.server.VirtualView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StardustCardTest {
    Game game;
    StardustCard stardustCard = new StardustCard("StardustIcon", GameLevel.FIRST_FLIGHT);
    EnumMap<Direction, Connector> connectors;

    @BeforeEach
    void setUp() {
        // Creazione lista giocatori
        List<Player> players = new ArrayList<>();

        for (int i = 0; i < 2; i++) {
            // Crea user e view
            User user = new User(new UserCredentials("user" + i, "pswUser"));
            MockVirtualView view = new MockVirtualView();
            user.setVirtualView(view); // collega view <-> user

            // Crea player e spaceship SEPARATO
            Player player = new Player(user);
            players.add(player);
        }

        // Creazione gioco
        this.game = new Game("test", GameLevel.FIRST_FLIGHT);
        game.getPlayers().addAll(players);
        GameController gameController = new GameController(game);
        game.bindController(gameController);

        for (Player p : players) {
            p.bindController(new PlayerController(p));
            p.setSpaceship(new Spaceship(4,5, createSpaceshipTiles(), "icon"));
        }

        game.startBuilding();
        game.startAdventure();
        game.getTurn().addAll(game.getActivePlayers());


        // Posizionamento iniziale sulla board
        for (int i = 0; i < players.size(); i++) {
            int pos = game.getBoard().getStartPositions()[i];
            players.get(i).setPosition(pos);
            game.getBoard().getPath()[pos].setOccupied(true);
        }

        // Connettori universali
        connectors = new EnumMap<>(Direction.class);
        for (Direction direction : Direction.values()) {
            connectors.put(direction, new Connector(ConnectorType.UNIVERSAL));
        }
        Player firstPlayer = game.getActivePlayers().getFirst();
        Cabin cabin1 = new Cabin("iconCabin", connectors, "Standard", 2);
        firstPlayer.getSpaceship().getTiles()[2][2].addComponent(firstPlayer.getSpaceship().getTiles(), cabin1, true);
        //firstPlayer.getController().getCabins().add(cabin1);
        Player secondPlayer = game.getActivePlayers().get(1);
        Cabin cabin2 = new Cabin("iconCabin", connectors, "Standard", 2);
        firstPlayer.getSpaceship().getTiles()[1][3].addComponent(firstPlayer.getSpaceship().getTiles(), cabin2, true);
        //firstPlayer.getController().getCabins().add(cabin2);
        Cabin cabin3 = new Cabin("iconCabin", connectors, "Normal", 2);
        secondPlayer.getSpaceship().getTiles()[2][2].addComponent(secondPlayer.getSpaceship().getTiles(), cabin3, true);
        //secondPlayer.getController().getCabins().add(cabin3);
    }
    @Test
    void testFunctionality() {
        Player player1 = game.getActivePlayers().getFirst();
        Player player2 = game.getActivePlayers().get(1);

        int exposed1 = player1.getController().countExposedConnectors();
        int exposed2 = player2.getController().countExposedConnectors();

        System.out.println("Pos iniziale p1: " + player1.getPosition() + " exposed connectors: " + exposed1);
        System.out.println("Pos iniziale p2: " + player2.getPosition() + " exposed connectors: " + exposed2);

        game.getController().nextGamePhase();
        stardustCard.discover(game);
        //TODO: adesso conta tutti i connettori come exposed anche quelli saldati insieme
        // dopo checkIntegrity cambierà i connettori collegati in exposed=false
        int expected1 = 9;
        int expected2 = 12; // salta 1 in più poiché passa da una cella in cui c'è Player2
        assertEquals( expected1, player1.getPosition());
        assertEquals( expected2, player2.getPosition());

        System.out.println("Posizione finale player1: " + player1.getPosition());
        System.out.println("Posizione finale player2: " + player2.getPosition());

    }

    private Tile[][] createSpaceshipTiles() {
        Tile[][] tiles = new Tile[5][7];
        for (int i = 0; i < tiles.length; i++) {
            for (int j = 0; j < tiles[i].length; j++) {
                if (j == 0 || j == 6 || ((j == 1 || j == 5) && (i == 0 || i == 1)) || ((j == 2 || j == 4) && i == 0) || (j == 3 && i == 4)) {
                    tiles[i][j] = new EmptyTile(i, j);
                } else {
                    tiles[i][j] = new BuildingTile(i, j);
                }
            }
        }
        return tiles;
    }

}

/*
int boardSize = game.getBoard().getPath().length;
        int expected1 = Math.floorMod(initialPosition1 - exposed1, boardSize);
        int expected2 = Math.floorMod(initialPosition2 - exposed2, boardSize);

        // Numero di caselle di cui si muove il giocatore
        int moved1 = Math.floorMod(initialPosition1 - player1.getPosition(), boardSize);
        assertEquals(exposed1, moved1);*/