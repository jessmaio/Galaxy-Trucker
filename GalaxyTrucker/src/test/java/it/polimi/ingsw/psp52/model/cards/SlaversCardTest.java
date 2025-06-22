package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.controller.server.GameController;
import it.polimi.ingsw.psp52.controller.server.PlayerController;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.components.*;
import it.polimi.ingsw.psp52.model.resources.*;

import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.dto.ComponentChoice;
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

class SlaversCardTest {
    Game game;
    SlaversCard slaversCard = new SlaversCard("SlaversIcon", GameLevel.FIRST_FLIGHT, 2, 5, 10, 3);
    EnumMap<Direction, Connector> connectors;

    @BeforeEach
    void setUp() {
        // Creazione players
        List<Player> players = new ArrayList<>();

        for (int i = 0; i < 2; i++) {
            // Crea user e view
            User user = new User(new UserCredentials("user" + i, "pswUser"));
            MockVirtualView view = new MockVirtualView();
            user.setVirtualView(view); // collega view <-> user

            // Crea player
            Player player = new Player(user);
            players.add(player);
        }

        // Creazione game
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

        // Creazioni connettori universali per components
        connectors = new EnumMap<>(Direction.class);
        for (Direction direction : Direction.values()) {
            connectors.put(direction, new Connector(ConnectorType.UNIVERSAL));
        }

    }
    @Test
    void firstPlayerWins() {
        Player firstPlayer = game.getActivePlayers().getFirst();
        // Creazione Nave firstPlayer
        // firstPlayer 2 cabine totali, 6 cannoni
        Cabin cabin1 = new Cabin("iconCabin", connectors, 2);
        Cannon cannon1 = new Cannon("iconCannon", connectors, 2f, 0);
        Cannon cannon2 = new Cannon("iconCannon", connectors, 2f, 0);
        Cannon cannon3 = new Cannon("iconCannon", connectors, 2f, 0);
        cabin1.addCrew(new Crew(CrewType.HUMAN),0);
        cabin1.addCrew(new Crew(CrewType.HUMAN),1);
        firstPlayer.getSpaceship().getTiles()[2][2].addComponent(firstPlayer.getSpaceship().getTiles(), cabin1, true);
        firstPlayer.getController().getCabins().add(cabin1);
        firstPlayer.getSpaceship().getTiles()[1][2].addComponent(firstPlayer.getSpaceship().getTiles(), cannon1, true);
        firstPlayer.getSpaceship().getTiles()[1][3].addComponent(firstPlayer.getSpaceship().getTiles(), cannon2, true);
        firstPlayer.getSpaceship().getTiles()[2][4].addComponent(firstPlayer.getSpaceship().getTiles(), cannon3, true);
        firstPlayer.getController().getCannons().add(cannon1);
        firstPlayer.getController().getCannons().add(cannon2);
        firstPlayer.getController().getCannons().add(cannon3);

        int totalCrew = firstPlayer.getController().getCabins().stream()
                .mapToInt(c -> c.getCrew().size()).sum();
        double totalFirepower = firstPlayer.getController().getCannons().stream()
                .mapToDouble(c -> {
                    for (Cannon cannon : firstPlayer.getController().getCannons()) {
                        c.setActive(true);
                        float fp = c.getFirepower();
                        c.setActive(false);
                        return fp;
                    }
                    return 0;
                }).sum();
        System.out.println("Total firepower: " + totalFirepower);
        System.out.println("Total Crew: " + totalCrew);

        // Avvia la carta
        game.getController().nextGamePhase();
        game.getController().nextGamePhase();
        slaversCard.discover(game);

        String ack = slaversCard.getCardActionBaseName();
        firstPlayer.getUser().getVirtualView().handleMessage(
                new Message<>(ack + "activate-components", new ComponentChoice[]{
                        new ComponentChoice(1, 2),
                        new ComponentChoice(1, 3),
                        new ComponentChoice(2, 4)
                })
        );
        firstPlayer.getUser().getVirtualView().handleMessage(
                new Message<>(ack + "resources-transaction", new ResourceTransaction[0])
        );


        int finalCredits = firstPlayer.getCredits();
        System.out.println("Final Credits: " + finalCredits);
        assertEquals(10, finalCredits);
    }
    @Test
    void withActivation(){
        Player firstPlayer = game.getActivePlayers().getFirst();
        // Creazione Nave firstPlayer
        // firstPlayer 2 cabine totali, 3 cannoni (6 potenza di fuoco totale)
        Cabin cabin1 = new Cabin("iconCabin", connectors, 2);
        Cannon cannon1 = new Cannon("iconCannon", connectors, 2f, 1);
        Cannon cannon2 = new Cannon("iconCannon", connectors, 2f, 1);
        Cannon cannon3 = new Cannon("iconCannon", connectors, 2f, 1);
        BatteryUnit batteryUnit = new BatteryUnit("iconBattery", connectors, 3);
        firstPlayer.getSpaceship().getTiles()[2][2].addComponent(firstPlayer.getSpaceship().getTiles(), cabin1, true);
        firstPlayer.getController().getCabins().add(cabin1);
        firstPlayer.getSpaceship().getTiles()[1][2].addComponent(firstPlayer.getSpaceship().getTiles(), cannon1, true);
        firstPlayer.getController().getCannons().add(cannon1);
        firstPlayer.getSpaceship().getTiles()[1][3].addComponent(firstPlayer.getSpaceship().getTiles(), cannon2, true);
        firstPlayer.getController().getCannons().add(cannon2);
        firstPlayer.getSpaceship().getTiles()[2][4].addComponent(firstPlayer.getSpaceship().getTiles(), cannon3, true);
        firstPlayer.getController().getCannons().add(cannon3);
        firstPlayer.getSpaceship().getTiles()[3][2].addComponent(firstPlayer.getSpaceship().getTiles(), batteryUnit, true);
        cabin1.addCrew(new Crew(CrewType.HUMAN),0);
        cabin1.addCrew(new Crew(CrewType.HUMAN),1);
        batteryUnit.addBattery(new Battery(), 0);
        batteryUnit.addBattery(new Battery(), 1);
        batteryUnit.addBattery(new Battery(), 2);

        int totalCrew = firstPlayer.getController().getCabins().stream()
                .mapToInt(c -> c.getCrew().size()).sum();

        double totalFirepower = firstPlayer.getController().getCannons().stream()
                .mapToDouble(c -> {
                    if (c.isAlwaysActive() ||
                            c.getRequiredCharge() == 0 ||
                            firstPlayer.getController().getCannons().stream().anyMatch((c2) -> c.getRow().equals(c2.getRow()) && c.getColumn().equals(c2.getColumn()))) {
                        c.setActive(true);
                        float fp = c.getFirepower();
                        c.setActive(false);
                        return fp;
                    }
                    return 0;
                }).sum();
        System.out.println("Total firepower: " + totalFirepower);
        System.out.println("Total Crew: " + totalCrew);

        // Avvia la carta
        game.getController().nextGamePhase();
        game.getController().nextGamePhase();
        slaversCard.discover(game);

        firstPlayer.getUser().getVirtualView().setUser(firstPlayer.getUser());
        String ack = slaversCard.getCardActionBaseName();
        firstPlayer.getUser().getVirtualView().handleMessage(
                new Message<>(ack + "activate-components", new ComponentChoice[]{
                        new ComponentChoice(1, 2),
                        new ComponentChoice(1, 3),
                        new ComponentChoice(2, 4)
                }));
        firstPlayer.getUser().getVirtualView().handleMessage(
                new Message<>(ack + "resources-transaction", new ResourceTransaction[]{
                        new ResourceTransaction(
                                ResourcePlacement.COMPONENT,
                                ResourcePlacement.REVOKED_BUFFER,
                                0,
                                3,2, 0
                        ),
                        new ResourceTransaction(
                                ResourcePlacement.COMPONENT,
                                ResourcePlacement.REVOKED_BUFFER,
                                1,
                                3,2, 1
                        ),
                        new ResourceTransaction(
                                ResourcePlacement.COMPONENT,
                                ResourcePlacement.REVOKED_BUFFER,
                                2,
                                3,2, 2
                        )
                }));
        totalCrew = firstPlayer.getController().getCabins().stream()
                .mapToInt(c -> c.getCrew().size()).sum();
        int finalCredits = firstPlayer.getCredits();
        int finalBatteries = firstPlayer.getController().getBatteryUnits().stream()
                .mapToInt(b -> b.getBatteries().size()).sum();
        System.out.println("Total Crew: " + totalCrew);
        System.out.println("Final Credits: " + finalCredits);
        System.out.println("Final Batteries: " + finalBatteries);
        assertEquals(10, finalCredits);
        assertEquals(0, finalBatteries);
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
    void testGetters() {
        SlaversCard card = new SlaversCard("icon", GameLevel.FIRST_FLIGHT, 3, 5, 2, 1);

        assertEquals(3, card.getFlightDays());
        assertEquals(5, card.getRequiredFirepower());
        assertEquals(2, card.getCredits());
        assertEquals(1, card.getCrewLost());
    }


}