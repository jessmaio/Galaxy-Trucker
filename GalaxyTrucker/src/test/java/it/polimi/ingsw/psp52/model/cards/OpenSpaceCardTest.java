package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.controller.MessageDispatcher;
import it.polimi.ingsw.psp52.controller.server.GameController;
import it.polimi.ingsw.psp52.controller.server.PlayerController;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.components.*;
import it.polimi.ingsw.psp52.model.resources.*;
import it.polimi.ingsw.psp52.view.messages.*;

import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.dto.ComponentChoice;
import it.polimi.ingsw.psp52.view.messages.dto.ResourceTransaction;
import it.polimi.ingsw.psp52.view.server.VirtualView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OpenSpaceCardTest {
    Game game;
    OpenSpaceCard openSpaceCard = new OpenSpaceCard("OpenSpaceIcon", GameLevel.FIRST_FLIGHT);
    EnumMap<Direction, Connector> connectors;

    @BeforeEach
    void setUp() {
        // --- Creazione players ---
        List<Player> players = new ArrayList<>();
        int numberOfPlayers = 2;

        for (int i = 0; i < numberOfPlayers; i++) {
            Player p = new Player(new User(new UserCredentials("user", "pswUser")));
            players.add(p);
        }
        // --- Creazione game e binding controller---
        game = new Game("newGame", GameLevel.FIRST_FLIGHT);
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

        // --- Set posizioni iniziali ---
        for (int i = 0; i < players.size(); i++) {
            players.get(i).setPosition(game.getBoard().getStartPositions()[i]);
            game.getBoard().getPath()[game.getBoard().getStartPositions()[i]].setOccupied(true);
        }

        // --- Preparazione connettori ---
        connectors = new EnumMap<>(Direction.class);
        for (Direction direction : Direction.values()) {
            connectors.put(direction, new Connector(ConnectorType.UNIVERSAL));
        }

        // --- Creazione dispatcher -> view ---
        for (Player p : game.getActivePlayers()) {
            MessageDispatcher dispatcher = new MessageDispatcher();
            VirtualView view = mock(VirtualView.class);
            when(view.getDispatcher()).thenReturn(dispatcher);
            when(view.getUser()).thenReturn(p.getUser());
            when(view.handleMessage(any(Message.class))).thenAnswer(invocation -> {
                Message<?> message = invocation.getArgument(0);
                return dispatcher.handleIncoming(view, message);});

            p.getUser().setVirtualView(view);
            // Aggiungo cabina:
            Cabin cabin = new Cabin("iconCabin", connectors, "Normal", 2);
            p.getSpaceship().getTiles()[1][3].addComponent(p.getSpaceship().getTiles(), cabin, true);
            cabin.addCanHouse(CrewType.BROWN_ALIEN);
            cabin.addCrew(new Crew(CrewType.BROWN_ALIEN), 0);
        }
    }

    @Test
    void testOpenSpaceCard_fullFlow_withAndWithoutBatteries() {
        // Player 0, con batterie
        Player playerWithBattery = game.getActivePlayers().getFirst();
        Spaceship spaceship1 = playerWithBattery.getSpaceship();
        Tile[][] tiles1 = spaceship1.getTiles();

        // Aggiungi BatteryUnit con batterie
        BatteryUnit batteryUnit = new BatteryUnit("batteryIcon", connectors, 2);
        batteryUnit.addBattery(new Battery(), 0);
        batteryUnit.addBattery(new Battery(), 1);
        tiles1[1][2].addComponent(tiles1, batteryUnit, true);

        // Aggiungi Engine valido
        Engine engine1 = new Engine("engineIcon", connectors, 2, 1);
        tiles1[2][3].addComponent(tiles1, engine1, true);
        playerWithBattery.getController().getEngines().add(engine1);

        int posIniziale1 = playerWithBattery.getPosition();
        System.out.println("Posizione iniziale (con batterie): " + posIniziale1);

        // Player 1, senza batterie
        Player playerNoBattery = game.getActivePlayers().get(1);
        Spaceship spaceship2 = playerNoBattery.getSpaceship();
        Tile[][] tiles2 = spaceship2.getTiles();

        Engine engine2 = new Engine("engineIcon", connectors, 2, 1);
        tiles2[2][3].addComponent(tiles2, engine2, true);
        playerNoBattery.getController().getEngines().add(engine2);

        int posIniziale2 = playerNoBattery.getPosition();
        System.out.println("Posizione iniziale (senza batterie): " + posIniziale2);

        // Avvia la carta
        openSpaceCard.discover(game);

        // --- PlayerWithBattery first ---
        VirtualView vv1 = playerWithBattery.getUser().getVirtualView();
        String actName = openSpaceCard.getCardActionBaseName() + "activate-engines";
        Message<ComponentChoice[]> msgActivate1 = new Message<>(actName, new ComponentChoice[]{new ComponentChoice(2,3)});
        vv1.handleMessage(msgActivate1);

        String txName = openSpaceCard.getCardActionBaseName() + "resources-transaction";
        Message<ResourceTransaction[]> msgTx1 = new Message<>(txName, new ResourceTransaction[]{});
        vv1.handleMessage(msgTx1);

        // --- PlayerNoBattery second ---
        VirtualView vv2 = playerNoBattery.getUser().getVirtualView();
        Message<ComponentChoice[]> msgActivate2 = new Message<>(actName, new ComponentChoice[]{new ComponentChoice(2,3)});
        vv2.handleMessage(msgActivate2);

        Message<ResourceTransaction[]> msgTx2 = new Message<>(txName, new ResourceTransaction[]{});
        vv2.handleMessage(msgTx2);

        // ---Fase endTurn---
        int posFinale1 = playerWithBattery.getPosition();
        System.out.println("Posizione iniziale (senza batterie): " + posFinale1);
        int posFinale2 = playerNoBattery.getPosition();
        System.out.println("Posizione iniziale (senza batterie): " + posFinale2);

        // ---Asserzioni---
        assertTrue(playerWithBattery.getPosition() > posIniziale1, "Player con batterie deve muoversi.");
        assertFalse(playerWithBattery.hasAbandoned(), "Player con batterie non deve abbandonare.");

        assertEquals(posIniziale2, playerNoBattery.getPosition(), "Player senza batterie non deve muoversi.");
        assertTrue(playerNoBattery.hasAbandoned(), "Player senza batterie deve abbandonare.");
    }


    @Test
    void testAllOk() {
        for(int i = 1; i <= 5; i++){
            game.getActivePlayers().getFirst().getSpaceship().getTiles()[2][i].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), new Engine("iconEngine", connectors, 1, 0), true);
        }
        for(int i = 1; i <= 4; i++){
            game.getActivePlayers().get(1).getSpaceship().getTiles()[2][i].addComponent(game.getActivePlayers().get(1).getSpaceship().getTiles(), new Engine("iconEngine", connectors, 1, 0), true);
        }
        openSpaceCard.discover(game);
        assertAll(
                () -> assertEquals(12, game.getActivePlayers().getFirst().getPosition()),
                () -> assertEquals(9, game.getActivePlayers().get(1).getPosition())
        );
    }

    @Test
    void testSecondNegative() {
        for(int i = 1; i <= 5; i++){
            game.getActivePlayers().getFirst().getSpaceship().getTiles()[2][i].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), new Engine("iconEngine", connectors, 1, 0), true);
        }
        openSpaceCard.discover(game);
        assertAll(
                () -> assertEquals(12, game.getActivePlayers().getFirst().getPosition()),
                () -> assertTrue(game.getActivePlayers().get(1).hasAbandoned())
        );
    }

    @Test
    void testFirstNegative() {
        for(int i = 1; i <= 4; i++){
            game.getActivePlayers().get(1).getSpaceship().getTiles()[2][i].addComponent(game.getActivePlayers().get(1).getSpaceship().getTiles(), new Engine("iconEngine", connectors, 1, 0), true);
        }
        openSpaceCard.discover(game);
        assertAll(
                () -> assertEquals(10, game.getActivePlayers().get(1).getPosition()),
                () -> assertTrue(game.getActivePlayers().getFirst().hasAbandoned())
        );
    }

    @Test
    void testOvertake() {
        for(int i = 1; i <= 2; i++){
            game.getActivePlayers().getFirst().getSpaceship().getTiles()[2][i].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), new Engine("iconEngine", connectors, 1, 0), true);
        }
        for(int i = 1; i <= 5; i++){
            game.getActivePlayers().get(1).getSpaceship().getTiles()[2][i].addComponent(game.getActivePlayers().get(1).getSpaceship().getTiles(), new Engine("iconEngine", connectors, 1, 0), true);
        }
        openSpaceCard.discover(game);
        assertAll(
                () -> assertEquals(9, game.getActivePlayers().getFirst().getPosition()),
                () -> assertEquals(11, game.getActivePlayers().get(1).getPosition())
        );
    }

    @Test
    void testOvertakeLimit() {
        for(int i = 1; i <= 2; i++){
            game.getActivePlayers().getFirst().getSpaceship().getTiles()[2][i].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), new Engine("iconEngine", connectors, 1, 0), true);
        }
        for(int i = 1; i <= 4; i++){
            game.getActivePlayers().get(1).getSpaceship().getTiles()[2][i].addComponent(game.getActivePlayers().get(1).getSpaceship().getTiles(), new Engine("iconEngine", connectors, 1, 0), true);
        }
        openSpaceCard.discover(game);
        assertAll(
                () -> assertEquals(9, game.getActivePlayers().getFirst().getPosition()),
                () -> assertEquals(10, game.getActivePlayers().get(1).getPosition())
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
        OpenSpaceCard copy = (OpenSpaceCard) openSpaceCard.copy();

        assertNotSame(openSpaceCard, copy);
        assertEquals(openSpaceCard.getName(), copy.getName());
        assertEquals(openSpaceCard.getIcon(), copy.getIcon());
        assertEquals(openSpaceCard.getLevel(), copy.getLevel());
    }
}