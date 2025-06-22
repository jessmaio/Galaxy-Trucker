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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class AbandonedShipCardTest {
    Game game;
    AbandonedShipCard abandonedShipCard = new AbandonedShipCard("AbandonedShipIcon", GameLevel.FIRST_FLIGHT, 1, 4, 2);
    EnumMap<Direction, Connector> connectors;

    @BeforeEach
    void setUp() {
        // ---Creazione players---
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

        // ---Creazione game---
        this.game = new Game("newGame", GameLevel.FIRST_FLIGHT);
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

    }

   @Test
    void firstPlayerAccepts(){
        // Simulate the first player's choice to take the card
       Player firstPlayer = game.getActivePlayers().getFirst();
       // ---Creazione Nave firstPlayer---
       // firstPlayer 2 cabine totali (1 centrale), 4 Human
       Cabin cabin1 = new Cabin("iconCabin", connectors, 2);
       cabin1.addCrew(new Crew(CrewType.HUMAN),0);
       cabin1.addCrew(new Crew(CrewType.HUMAN),1);
       firstPlayer.getSpaceship().getTiles()[2][2].addComponent(firstPlayer.getSpaceship().getTiles(), cabin1, true);
       firstPlayer.getController().getCabins().add(cabin1);
       int totalCrew = firstPlayer.getController().getCabins().stream()
               .mapToInt(cabin -> cabin.getCrew().size())
               .sum();
       int initialCrew = cabin1.getCrew().size();
       int initialCredits = firstPlayer.getCredits();
       int initialPosition = firstPlayer.getPosition();
       System.out.println("Initial Total Crew: " + totalCrew);
       System.out.println("Crew in cabin1: " + initialCrew);
       System.out.println("Initial Credits: " + initialCredits);
       System.out.println("Initial Position: " + initialPosition);

       // ---Avvia la carta---
       game.getController().nextGamePhase();
       game.getController().nextGamePhase();
       abandonedShipCard.discover(game);

       String ack = abandonedShipCard.getCardActionBaseName();
       firstPlayer.getUser().getVirtualView().handleMessage(
               new Message<>(ack + "take", true));

       //simula la scelta dei membri dell'equipaggio che devono abbandonare la nave
       firstPlayer.getUser().getVirtualView().handleMessage(
               new Message<>(ack + "resources-transaction", new ResourceTransaction[]{
                       new ResourceTransaction(
                               ResourcePlacement.COMPONENT,
                               ResourcePlacement.REVOKED_BUFFER,
                               0,
                               2,2, 0
                       ),
                       new ResourceTransaction(
                               ResourcePlacement.COMPONENT,
                               ResourcePlacement.REVOKED_BUFFER,
                               0,
                               2,2, 1
                       )
               }));
       int finalCrew = cabin1.getCrew().size();
       int finalCredits = firstPlayer.getCredits();
       int finalPosition = firstPlayer.getPosition();
       totalCrew = firstPlayer.getController().getCabins().stream()
               .mapToInt(cabin -> cabin.getCrew().size())
               .sum();
       System.out.println("Crew in cabin1: " + finalCrew);
       System.out.println("Final Credits: " + finalCredits);
       System.out.println("Final Position: " + finalPosition);
       System.out.println("Total Crew: " + totalCrew);


       // ---Asserzioni---
       assertEquals(2, totalCrew);
       assertEquals(4, finalCredits);
       assertEquals(initialPosition-1, finalPosition);

    }

    @Test
    void secondPlayerAccepts(){
        Player firstPlayer = game.getActivePlayers().getFirst();
        Player secondPlayer = game.getActivePlayers().get(1);
        // ---Creazione Nave secondPlayer--- (come prima x firstPlayer)
        Cabin cabin1 = new Cabin("iconCabin", connectors, 2);
        cabin1.addCrew(new Crew(CrewType.HUMAN),0);
        cabin1.addCrew(new Crew(CrewType.HUMAN),1);
        secondPlayer.getSpaceship().getTiles()[2][2].addComponent(firstPlayer.getSpaceship().getTiles(), cabin1, true);
        secondPlayer.getController().getCabins().add(cabin1);
        int totalCrew = secondPlayer.getController().getCabins().stream()
                .mapToInt(cabin -> cabin.getCrew().size())
                .sum();
        int initialCrew = cabin1.getCrew().size();
        int initialCredits = secondPlayer.getCredits();
        int initialPosition = secondPlayer.getPosition();
        System.out.println("Initial Total Crew: " + totalCrew);
        System.out.println("Crew in cabin1: " + initialCrew);
        System.out.println("Initial Credits: " + initialCredits);
        System.out.println("Initial Position: " + initialPosition);

        // ---Avvia la carta---
        game.getController().nextGamePhase();
        game.getController().nextGamePhase();
        abandonedShipCard.discover(game);

        String ack = abandonedShipCard.getCardActionBaseName();
        firstPlayer.getUser().getVirtualView().handleMessage(
                new Message<>(ack + "take", false));

        secondPlayer.getUser().getVirtualView().handleMessage(
                new Message<>(ack + "take", true));
        secondPlayer.getUser().getVirtualView().handleMessage(
                new Message<>(ack + "resources-transaction", new ResourceTransaction[]{
                        new ResourceTransaction(
                                ResourcePlacement.COMPONENT,
                                ResourcePlacement.REVOKED_BUFFER,
                                0,
                                2,2, 0
                        ),
                        new ResourceTransaction(
                                ResourcePlacement.COMPONENT,
                                ResourcePlacement.REVOKED_BUFFER,
                                1,
                                2,2, 1
                        )
                }));
        int finalCrew = cabin1.getCrew().size();
        int finalCredits = secondPlayer.getCredits();
        int finalPosition = secondPlayer.getPosition();
        totalCrew = secondPlayer.getController().getCabins().stream()
                .mapToInt(cabin -> cabin.getCrew().size())
                .sum();
        System.out.println("Crew in cabin1: " + finalCrew);
        System.out.println("Final Credits: " + finalCredits);
        System.out.println("Final Position: " + finalPosition);
        System.out.println("Total Crew: " + totalCrew);

        // ---Asserzioni---
        assertEquals(2, totalCrew);
        assertEquals(4, finalCredits);
        assertEquals(initialPosition-1, finalPosition);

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
    void testGetFlightDays() {
        AbandonedShipCard card = new AbandonedShipCard("icon.png", GameLevel.ONE, 3, 5, 2);
        assertEquals(3, card.getFlightDays());
    }

    @Test
    void testGetCredits() {
        AbandonedShipCard card = new AbandonedShipCard("icon.png", GameLevel.ONE, 3, 5, 2);
        assertEquals(5, card.getCredits());
    }

    @Test
    void testGetCrewLost() {
        AbandonedShipCard card = new AbandonedShipCard("icon.png", GameLevel.ONE, 3, 5, 2);
        assertEquals(2, card.getCrewLost());
    }
}
