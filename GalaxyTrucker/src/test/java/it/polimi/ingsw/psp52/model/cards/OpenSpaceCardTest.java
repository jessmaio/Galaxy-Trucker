package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.controller.server.GameController;
import it.polimi.ingsw.psp52.controller.server.PlayerController;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.components.*;
import it.polimi.ingsw.psp52.model.resources.*;
import it.polimi.ingsw.psp52.view.messages.dto.ResourcePlacement;
import it.polimi.ingsw.psp52.view.messages.dto.UserCredentials;
import it.polimi.ingsw.psp52.view.server.MockVirtualView;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.dto.ResourceTransaction;
import it.polimi.ingsw.psp52.view.messages.dto.ComponentChoice;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OpenSpaceCardTest {
    Game game;
    OpenSpaceCard openSpaceCard = new OpenSpaceCard("OpenSpaceIcon", GameLevel.FIRST_FLIGHT);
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
            player.bindController(new PlayerController(player));

            Tile[][] tiles = createSpaceshipTiles(); // <-- crea nuove tiles per ogni player
            player.setSpaceship(new Spaceship(4, 5, tiles, "icon"));

            players.add(player);
        }

        // Creazione gioco
        this.game = new Game("test", GameLevel.FIRST_FLIGHT);
        game.getPlayers().addAll(players);
        GameController gameController = new GameController(game);
        game.bindController(gameController);

        /*for (Player p : players) {
            p.bindController(new PlayerController(p));
            p.setSpaceship(new Spaceship(4,5, createSpaceshipTiles(), "icon"));
        }*/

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

        // Aggiunta cabina iniziale con alieno marrone per ogni spaceship
        for (Player p : game.getActivePlayers()) {
            Cabin cabin = new Cabin("iconCabin", connectors, 2);
            p.getSpaceship().getTiles()[1][3].addComponent(p.getSpaceship().getTiles(), cabin, true);
            cabin.addCanHouse(CrewType.BROWN_ALIEN);
            cabin.addCrew(new Crew(CrewType.BROWN_ALIEN), 0);
        }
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

    @Test
    void testOpenSpaceCard_fullFlow_withAndWithoutBatteries() {
        // Player 0 con batterie
        Player playerWithBattery = game.getActivePlayers().getFirst();
        Spaceship spaceship1 = playerWithBattery.getSpaceship();
        Tile[][] tiles1 = spaceship1.getTiles();

        // Aggiungi BatteryUnit con batterie
        BatteryUnit batteryUnit = new BatteryUnit("batteryIcon", new EnumMap<>(connectors), 2);
        batteryUnit.addBattery(new Battery(), 0);
        batteryUnit.addBattery(new Battery(), 1);
        tiles1[1][2].addComponent(tiles1, batteryUnit, true);

        // Aggiungi Engine valido
        Engine engine1 = new Engine("engineIcon", new EnumMap<>(connectors), 2, 1);
        tiles1[2][3].addComponent(tiles1, engine1, true);
        playerWithBattery.getController().getEngines().add(engine1);

        int posIniziale1 = playerWithBattery.getPosition();

        // Player 1 senza batterie
        Player playerNoBattery = game.getActivePlayers().get(1);
        Spaceship spaceship2 = playerNoBattery.getSpaceship();
        Tile[][] tiles2 = spaceship2.getTiles();

        Engine engine2 = new Engine("engineIcon", new EnumMap<>(connectors), 2, 1);
        tiles2[2][3].addComponent(tiles2, engine2, true);
        playerNoBattery.getController().getEngines().add(engine2);

        int posIniziale2 = playerNoBattery.getPosition();

        // Avvia la carta
        game.getController().nextGamePhase();
        openSpaceCard.discover(game);

// FAI ATTIVARE MOTORE AL PRIMO PLAYER
        playerWithBattery.getUser().getVirtualView().setUser(playerWithBattery.getUser());
        Message<?> response = playerWithBattery.getUser().getVirtualView().handleMessage(
                new Message<>("card/open-space/activate-components", new ComponentChoice[]{new ComponentChoice(2, 3)})
        );

// FAI FARE LA RESOURCE TRANSACTION DEL PRIMO PLAYER (prima sposta batteria dalla BatteryUnit al revoked buffer)
        response = playerWithBattery.getUser().getVirtualView().handleMessage(
                new Message<>("card/open-space/resources-transaction", new ResourceTransaction[]{
                        new ResourceTransaction(
                                ResourcePlacement.COMPONENT,         // FROM: da COMPONENT
                                ResourcePlacement.REVOKED_BUFFER,    // TO: a REVOKED_BUFFER
                                0,                                   // Slot 0 nella BatteryUnit
                                1, 2, 0                              // Coordinate BatteryUnit (row=1, col=2)
                        )

                })
        );

// ADESSO CAMBIA TURNO

// FAI ATTIVARE MOTORE AL SECONDO PLAYER
        playerNoBattery.getUser().getVirtualView().setUser(playerNoBattery.getUser());
        response = playerNoBattery.getUser().getVirtualView().handleMessage(
                new Message<>("card/open-space/activate-components", new ComponentChoice[]{new ComponentChoice(2, 3)})
        );

        // FAI FARE UNA NUOVA ATTIVAZIONE (null) AL PLAYER 1
        response = playerNoBattery.getUser().getVirtualView().handleMessage(
                new Message<>("card/open-space/activate-components", new ComponentChoice[0])
        );

        // --- Asserzioni finali ---
        assertTrue(playerWithBattery.getPosition() > posIniziale1, "Player con batterie deve muoversi.");
        assertFalse(playerWithBattery.hasAbandoned(), "Player con batterie non deve abbandonare.");

        assertEquals(2, playerNoBattery.getPosition(), "Player senza batterie deve rimanere fermo, perché va a meno uno quando finisce il 'turno'.");
        assertTrue(playerNoBattery.hasAbandoned(), "Player senza batterie deve abbandonare.");
    }
}

