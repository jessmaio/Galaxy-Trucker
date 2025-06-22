package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.controller.server.GameController;
import it.polimi.ingsw.psp52.controller.server.PlayerController;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.components.*;
import it.polimi.ingsw.psp52.model.resources.*;
import it.polimi.ingsw.psp52.model.Direction;


import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.dto.ComponentChoice;
import it.polimi.ingsw.psp52.view.messages.dto.ResourcePlacement;
import it.polimi.ingsw.psp52.view.messages.dto.ResourceTransaction;
import it.polimi.ingsw.psp52.view.messages.dto.UserCredentials;
import it.polimi.ingsw.psp52.view.server.MockVirtualView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class CombatZoneCardTest {
    Game game;
    List<IncomingFire> fires1 = List.of(
            new IncomingFire(IncomingFireType.CANNON_LIGHT, Direction.DOWN),
            new IncomingFire(IncomingFireType.CANNON_HEAVY, Direction.DOWN)
    );
    List<IncomingFire> fires2 = List.of(
            new IncomingFire(IncomingFireType.CANNON_LIGHT, Direction.UP),
            new IncomingFire(IncomingFireType.CANNON_LIGHT, Direction.LEFT),
            new IncomingFire(IncomingFireType.CANNON_LIGHT, Direction.RIGHT),
            new IncomingFire(IncomingFireType.CANNON_HEAVY, Direction.DOWN)
    );
    CombatZoneCard combatZoneCard1 = new CombatZoneCard("CombatZoneIcon", GameLevel.FIRST_FLIGHT, 1, 2, fires1);
    EnumMap<Direction, Connector> connectors;
    Set<Direction> shieldedDirections;

    @BeforeEach
    void setUp() {
        // Creazione lista giocatori
        List<Player> players = new ArrayList<>();
        int n = 2; // numero di giocatori
        for (int i = 0; i < n; i++) {
            // Crea user e view
            User user = new User(new UserCredentials("user" + i, "pswUser"));
            MockVirtualView view = new MockVirtualView();
            user.setVirtualView(view); // collega view <-> user
            // Crea player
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
            p.setSpaceship(new Spaceship(4, 5, createSpaceshipTiles(), "icon"));
        }

        game.startBuilding();
        game.startAdventure();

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
        // Direzioni protette
        shieldedDirections = new HashSet<>();
        shieldedDirections.add(Direction.UP);
        shieldedDirections.add(Direction.LEFT);
        shieldedDirections.add(Direction.RIGHT);
        shieldedDirections.add(Direction.DOWN);

        // ---Spaceships creation---
        // Components creation
        Cabin cabin0 = new Cabin("cabinIcon", connectors, 2);
        //Cabin cabin1 = new Cabin("cabinIcon", connectors, 2);
        Engine engine0 = new Engine("engineIcon", connectors, 1, 0);
        Engine engine1 = new Engine("engineIcon", connectors, 2, 1);
        CargoHold cargo0 = new CargoHold("cargoIcon", connectors, "Standard", 3);
        CargoHold cargo1 = new CargoHold("cargoIcon", connectors, "Special", 2);
        BatteryUnit batteryUnit0 = new BatteryUnit("batteryIcon", connectors, 3);
        BatteryUnit batteryUnit1 = new BatteryUnit("batteryIcon", connectors, 3);
        Cannon cannon0 = new Cannon("cannonIcon", connectors, 2, 1);
        Cannon cannon1 = new Cannon("cannonIcon", connectors, 2, 1);
        Cannon cannon2 = new Cannon("cannonIcon", connectors, 1, 0);
        Shield shield0 = new Shield("shieldIcon", connectors, shieldedDirections, 1);

        Player p0 = game.getActivePlayers().getFirst();
        // Player p0 ship
        // 1 cabin(2), 1 Engine(1), 1 CargoHold(3), 1 BatteryUnit(2), 1 Cannon(2), 1 Shield
        p0.getSpaceship().getTiles()[2][2].addComponent(p0.getSpaceship().getTiles(), cabin0, true);
        p0.getSpaceship().getTiles()[3][3].addComponent(p0.getSpaceship().getTiles(), engine0, true);
        p0.getSpaceship().getTiles()[1][2].addComponent(p0.getSpaceship().getTiles(), cargo0, true);
        p0.getSpaceship().getTiles()[1][3].addComponent(p0.getSpaceship().getTiles(), cannon0, true);
        p0.getSpaceship().getTiles()[3][2].addComponent(p0.getSpaceship().getTiles(), batteryUnit0, true);
        p0.getSpaceship().getTiles()[2][4].addComponent(p0.getSpaceship().getTiles(), shield0, true);
        // adding Resources to Player 1
        //cabin0.addCrew(new Crew(CrewType.HUMAN), 0);
        //cabin0.addCrew(new Crew(CrewType.HUMAN), 1);
        cargo0.addGood(new Good(GoodType.YELLOW),0);
        cargo0.addGood(new Good(GoodType.GREEN),1);
        cargo0.addGood(new Good(GoodType.BLUE), 2);
        batteryUnit0.addBattery(new Battery(),0);
        batteryUnit0.addBattery(new Battery(),1);
        batteryUnit0.addBattery(new Battery(),2);

        Player p1 = game.getActivePlayers().get(1);
        // Player p1 ship
        // 1 cabin(1), 1 Engine (2), 1 CargoHold(2 sp), 1 BatteryUnit(3), 2 Cannon(3)
        //p1.getSpaceship().getTiles()[2][2].addComponent(p1.getSpaceship().getTiles(), cabin1, true);
        p1.getSpaceship().getTiles()[3][3].addComponent(p1.getSpaceship().getTiles(), engine1, true);
        p1.getSpaceship().getTiles()[3][2].addComponent(p1.getSpaceship().getTiles(), batteryUnit1, true);
        p1.getSpaceship().getTiles()[1][2].addComponent(p1.getSpaceship().getTiles(), cargo1, true);
        p1.getSpaceship().getTiles()[1][3].addComponent(p1.getSpaceship().getTiles(), cannon1, true);
        p1.getSpaceship().getTiles()[2][4].addComponent(p1.getSpaceship().getTiles(), cannon2, true);
        // adding Resources to Player 2
        //cabin1.addCrew(new Crew(CrewType.HUMAN), 0);
        cargo1.addGood(new Good(GoodType.RED),0);
        cargo1.addGood(new Good(GoodType.GREEN),1);
        batteryUnit1.addBattery(new Battery(),0);
        batteryUnit1.addBattery(new Battery(),1);
        batteryUnit1.addBattery(new Battery(),2);

    }

    @Test
    void crewCriterion(){
        // Card Behaviour: who has the least crew members loses 1 flightDay
        // Player 2 has the least crew members
        Player p1 = game.getActivePlayers().getFirst();
        Player p2 = game.getActivePlayers().get(1);
        int start1 = p1.getPosition();
        int start2 = p2.getPosition();

        System.out.println("Initial position p1: " + start1);
        System.out.println("Initial position p2: " + start2);

        // ---Card discover---
        game.getController().nextGamePhase();
        combatZoneCard1.discover(game);

        int expectedPosition = start2 - 1;
        assertEquals(expectedPosition, p2.getPosition());
        assertEquals(start1, p1.getPosition());
        assertEquals(game.getPlayers().getFirst().getPosition(), p1.getPosition());

        System.out.println("Final position p1: " + p1.getPosition());
        System.out.println("Final position p2: " + p2.getPosition());
    }

    @Test
    void enginePowerCriterion(){
        // Card Behaviour: who has less enginePower loses 2 crew members
        // Player 1 has the least enginePower (Player 2 activates the double-engine)
        Player p1 = game.getActivePlayers().getFirst();
        Player p2 = game.getActivePlayers().get(1);

        /* Makes sure the engine are active ?
        double totalEnginePower = p1.getController().getEngines().stream()
                .mapToDouble(e -> {
                    for (Engine engine : p1.getController().getEngines()) {
                        e.setActive(true);
                        float fp = e.getEnginePower();
                        e.setActive(false);
                        return fp;
                    }
                    return 0;
                }).sum();
         */


        // ---Card discover---
        game.getController().nextGamePhase();
        combatZoneCard1.discover(game);

        int startCrew1 = p1.getController().getCabins().stream()
                .mapToInt(c -> c.getCrew().size()).sum();
        int startBatteries2 = p2.getController().getBatteryUnits().stream()
                .mapToInt(bu -> bu.getBatteries().size()).sum();

        System.out.println("Initial crew p1: " + startCrew1);
        System.out.println("Initial batteries p2: " + startBatteries2);

        // Crew Criterion -> Player 2 loses 1 flightDay (checked before)

        // Engine Criterion -> Player 1 doesn't have Engines to activate
        // Handle Player 2 Engines activation choice:
        String ack = combatZoneCard1.getCardActionBaseName();

        // Player 1 (p1) non attiva nessun componente
        p1.getUser().getVirtualView().handleMessage(
                new Message<>(ack + "activate-components", new ComponentChoice[0])
        );


        p2.getUser().getVirtualView().handleMessage(
                new Message<>(ack + "activate-components", new ComponentChoice[]{
                        new ComponentChoice(3,3)
                })
        );
        // Handle Player 2 battery removal choice:
        p2.getUser().getVirtualView().handleMessage(
                new Message<>(ack + "resources-transaction", new ResourceTransaction[]{
                        new ResourceTransaction(
                            ResourcePlacement.COMPONENT,
                            ResourcePlacement.REVOKED_BUFFER,
                            0, 3,2, 0
                )})
        );
        // Handle Player 1 crew removal choice (2 crew members):
        p1.getUser().getVirtualView().handleMessage(
                new Message<>(ack + "resources-transaction", new ResourceTransaction[]{
                        new ResourceTransaction(
                                ResourcePlacement.COMPONENT,
                                ResourcePlacement.REVOKED_BUFFER,
                                0, 2, 2, 0
                        ),
                        new ResourceTransaction(
                                ResourcePlacement.COMPONENT,
                                ResourcePlacement.REVOKED_BUFFER,
                                0, 2, 2, 1
                        )
                }));

        int finalCrew1 = p1.getController().getCabins().stream()
                .mapToInt(c -> c.getCrew().size()).sum();
        int finalBatteries2 = p2.getController().getBatteryUnits().stream()
                .mapToInt(bu -> bu.getBatteries().size()).sum();

        System.out.println("Final crew p1: " + finalCrew1);
        System.out.println("Final batteries p2: " + finalBatteries2);

        assertEquals(startCrew1 - 2, finalCrew1);
        assertEquals(startBatteries2 - 1, finalBatteries2);

    }

    @SuppressWarnings("unchecked")
    @Test
    void firePowerCriterion(){
        // Card Behaviour: who has less firePower gets incomingFire attack
        // Player 1 has the least firePower
        Player p1 = game.getActivePlayers().getFirst();
        Player p2 = game.getActivePlayers().get(1);

        // ---Spaceships creation---
        // ---Card discover---
        game.getController().nextGamePhase();
        game.getController().nextGamePhase();
        combatZoneCard1.discover(game);
        // Crew Criterion -> Player 2 loses 1 flightDay (checked before)

        // Engine Criterion -> Player 1 doesn't have Engines to activate
        // Handle Player 2 Engines activation choice:
        String ack = combatZoneCard1.getCardActionBaseName();

        // p1 non attiva nessun componente
        p1.getUser().getVirtualView().handleMessage(
                new Message<>(ack + "activate-components", new ComponentChoice[0])
        );

        p2.getUser().getVirtualView().handleMessage(
                new Message<>(ack + "activate-components", new ComponentChoice[]{
                        new ComponentChoice(3,3)
                })
        );
        // Handle Player 2 battery removal choice:
        p2.getUser().getVirtualView().handleMessage(
                new Message<>(ack + "resources-transaction", new ResourceTransaction[]{
                        new ResourceTransaction(
                                ResourcePlacement.COMPONENT,
                                ResourcePlacement.REVOKED_BUFFER,
                                0, 3,2, 0
                        )})
        );
        // Handle Player 1 crew removal choice (2 crew members):
        p1.getUser().getVirtualView().handleMessage(
                new Message<>(ack + "resources-transaction", new ResourceTransaction[]{
                        new ResourceTransaction(
                                ResourcePlacement.COMPONENT,
                                ResourcePlacement.REVOKED_BUFFER,
                                0, 2, 2, 0
                        ),
                        new ResourceTransaction(
                                ResourcePlacement.COMPONENT,
                                ResourcePlacement.REVOKED_BUFFER,
                                0, 2, 2, 1
                        )
                }));
        // FirePower Criterion -> Both Players activate Double Cannons
        // Handle Player 1 Cannons activation choice:
        p1.getUser().getVirtualView().handleMessage(
                new Message<>(ack + "activate-components", new ComponentChoice[]{
                        new ComponentChoice(1,3)
                })
        );
        p1.getUser().getVirtualView().handleMessage(
                new Message<>(ack + "resources-transaction", new ResourceTransaction[]{
                        new ResourceTransaction(
                                ResourcePlacement.COMPONENT,
                                ResourcePlacement.REVOKED_BUFFER,
                                0, 3, 2, 0
                        )})
        );
        // Handle Player 2 Cannons activation choice:
        p2.getUser().getVirtualView().handleMessage(
                new Message<>(ack + "activate-components", new ComponentChoice[]{
                        new ComponentChoice(1,3)
                })
        );
        p2.getUser().getVirtualView().handleMessage(
                new Message<>(ack + "resources-transaction", new ResourceTransaction[]{
                        new ResourceTransaction(
                                ResourcePlacement.COMPONENT,
                                ResourcePlacement.REVOKED_BUFFER,
                                0, 3, 2, 1
                        )})
        );
        // Player 1 gets incomingFire attack
        // ---I incomingFire---
        // Handle Player 1 throw dice:
        p1.getUser().getVirtualView().handleMessage(
                new Message<>(ack + "throw-dice", null)
        );
        int file1 = Arrays.stream(game.getDiceValues()).mapToInt(Integer::intValue).sum();
        int recordedFile1 = combatZoneCard1.getIncomingFire().getFirst().getFile();


        // Handle Player 1 Shield activation choice I incomingFire:
        p1.getUser().getVirtualView().handleMessage(
                new Message<>(ack + "activate-components", new ComponentChoice[]{
                        new ComponentChoice(2,4)
                })
        );
        p1.getUser().getVirtualView().handleMessage(
                new Message<>(ack + "resources-transaction", new ResourceTransaction[]{
                        new ResourceTransaction(
                                ResourcePlacement.COMPONENT,
                                ResourcePlacement.REVOKED_BUFFER,
                                0, 3, 2, 1
                        )})
        );
        // ---II IncomingFire---
        p1.getUser().getVirtualView().handleMessage(
                new Message<>(ack + "throw-dice", null)
        );
        int file2 = Arrays.stream(game.getDiceValues()).mapToInt(Integer::intValue).sum();
        int recordedFile2 = combatZoneCard1.getIncomingFire().get(1).getFile();

        // Handle Player 1 Shield activation choice for II incomingFire::
        p1.getUser().getVirtualView().handleMessage(
                new Message<>(ack + "activate-components", new ComponentChoice[]{
                        new ComponentChoice(2,4)
                })
        );
        p1.getUser().getVirtualView().handleMessage(
                new Message<>(ack + "resources-transaction", new ResourceTransaction[]{
                        new ResourceTransaction(
                                ResourcePlacement.COMPONENT,
                                ResourcePlacement.REVOKED_BUFFER,
                                0, 3, 2, 2
                        )})
        );

        System.out.println("Fine carta");

        //---Assertions---
        // Check that the incomingFire fire-line corresponds to the dice thrown
        assertEquals(file1, recordedFile1);
        assertEquals(file2, recordedFile2);
        // End-game checks
        assertTrue(game.getTurn().isEmpty());
        assertNotEquals(GamePhase.CARD_DISCOVERED, game.getPhase());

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

/*
* // ---Spaceships creation---
        // Player 1 ship
        Cabin c0 = new Cabin("c", connectors, "std", 2);
        Cabin c1 = new Cabin("c", connectors, "std", 2);
        p1.getSpaceship().getTiles()[2][2].addComponent(p1.getSpaceship().getTiles(), c0, true);
        c0.addCrew(new Crew(CrewType.HUMAN), 0);
        c0.addCrew(new Crew(CrewType.HUMAN), 1);
        p1.getController().getCabins().add(c0);
        // Player 2 ship
        p2.getSpaceship().getTiles()[2][2].addComponent(p2.getSpaceship().getTiles(), c1, true);
        c1.addCrew(new Crew(CrewType.HUMAN), 0);
        p2.getController().getCabins().add(c1);

* // ---Spaceships creation---
        Engine engine0 = new Engine("engineIcon", connectors, 1, 0);
        CargoHold cargo0 = new CargoHold("cargoIcon", connectors, "std", 3);
        p1.getSpaceship().getTiles()[3][3].addComponent(p1.getSpaceship().getTiles(), engine0, true);
        p1.getSpaceship().getTiles()[2][2].addComponent(p1.getSpaceship().getTiles(), cargo0, true);
        // adding good-Resources to Player1 (2 to withdraw)
        cargo0.addGood(new Good(GoodType.YELLOW),0);
        cargo0.addGood(new Good(GoodType.GREEN),1);
        cargo0.addGood(new Good(GoodType.BLUE), 2);

        Engine engine1 = new Engine("engineIcon", connectors, 2, 1);
        CargoHold cargo1 = new CargoHold("cargoIcon", connectors, "std", 3);
        BatteryUnit batteryUnit1 = new BatteryUnit("batteryIcon", connectors, 3);
        p1.getSpaceship().getTiles()[3][3].addComponent(p1.getSpaceship().getTiles(), engine1, true);
        p1.getSpaceship().getTiles()[2][2].addComponent(p1.getSpaceship().getTiles(), batteryUnit1, true);
        p1.getSpaceship().getTiles()[2][4].addComponent(p1.getSpaceship().getTiles(), cargo1, true);
        cargo1.addGood(new Good(GoodType.YELLOW),0);
        cargo1.addGood(new Good(GoodType.GREEN),1);
        cargo1.addGood(new Good(GoodType.BLUE), 2);
        batteryUnit1.addBattery(new Battery(),0);
        batteryUnit1.addBattery(new Battery(),1);
        batteryUnit1.addBattery(new Battery(),2);
*
* */