package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.controller.server.GameController;
import it.polimi.ingsw.psp52.controller.server.PlayerController;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.components.*;
import it.polimi.ingsw.psp52.model.resources.*;
import it.polimi.ingsw.psp52.util.generators.SpaceshipsGenerator;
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

class MeteorsCardTest {
    Game game;
    List<IncomingFire> meteors = List.of(
            new IncomingFire(IncomingFireType.METEOR_BIG, Direction.UP),
            new IncomingFire(IncomingFireType.METEOR_SMALL, Direction.LEFT),
            new IncomingFire(IncomingFireType.METEOR_SMALL, Direction.RIGHT)
    );
    MeteorsCard meteorsCard = new MeteorsCard("Meteors", GameLevel.FIRST_FLIGHT, meteors);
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
        Cabin cabin1 = new Cabin("cabinIcon", connectors, 2);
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
        cabin0.addCrew(new Crew(CrewType.HUMAN), 0);
        cabin0.addCrew(new Crew(CrewType.HUMAN), 1);
        cargo0.addGood(new Good(GoodType.YELLOW),0);
        cargo0.addGood(new Good(GoodType.GREEN),1);
        cargo0.addGood(new Good(GoodType.BLUE), 2);
        batteryUnit0.addBattery(new Battery(),0);
        batteryUnit0.addBattery(new Battery(),1);
        batteryUnit0.addBattery(new Battery(),2);

        Player p1 = game.getActivePlayers().get(1);
        // Player p1 ship
        // 1 cabin(1), 1 Engine (2), 1 CargoHold(2 sp), 1 BatteryUnit(3), 2 Cannon(3)
        p1.getSpaceship().getTiles()[2][2].addComponent(p1.getSpaceship().getTiles(), cabin1, true);
        p1.getSpaceship().getTiles()[3][3].addComponent(p1.getSpaceship().getTiles(), engine1, true);
        p1.getSpaceship().getTiles()[3][2].addComponent(p1.getSpaceship().getTiles(), batteryUnit1, true);
        p1.getSpaceship().getTiles()[1][2].addComponent(p1.getSpaceship().getTiles(), cargo1, true);
        p1.getSpaceship().getTiles()[1][3].addComponent(p1.getSpaceship().getTiles(), cannon1, true);
        p1.getSpaceship().getTiles()[2][4].addComponent(p1.getSpaceship().getTiles(), cannon2, true);
        // adding Resources to Player 2
        cabin1.addCrew(new Crew(CrewType.HUMAN), 0);
        cargo1.addGood(new Good(GoodType.RED),0);
        cargo1.addGood(new Good(GoodType.GREEN),1);
        batteryUnit1.addBattery(new Battery(),0);
        batteryUnit1.addBattery(new Battery(),1);
        batteryUnit1.addBattery(new Battery(),2);

    }

    @SuppressWarnings("unchecked")
    @Test
    void completeTest() {
        Player p1 = game.getActivePlayers().getFirst();
        Player p2 = game.getActivePlayers().get(1);

        game.getController().nextGamePhase();
        game.getController().nextGamePhase();
        meteorsCard.discover(game);

        String ack = meteorsCard.getCardActionBaseName();
        //---I Meteor--- (Direction UP)
        // First player has to throw the dice (I DADI ORA RESTITUISCONO SOLO ACK NON PIU IL VALORE DEI DADI, IL VALORE DEI DAI LO OTTENGO DAL GAME)
        p1.getUser().getVirtualView().handleMessage(
                new Message<>(ack + "throw-dice", null)
        );
        int diceResult1 = Arrays.stream(game.getDiceValues()).mapToInt(Integer::intValue).sum();
        // Check dice result and Meteors fire line match
        assertEquals(meteorsCard.getMeteors().getFirst().getFile(), diceResult1);
        assertTrue(diceResult1 >= 2 && diceResult1 <= 12);
        // Both Players could activate their components -> activateComponents
        // Handle Player 1 components activation (Double Cannon)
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
                                0,3,2,0
                        )
                })
        );
        // Check if the components are activated
        assertTrue(((Cannon)p1.getSpaceship().getTiles()[1][3].getComponent()).isActive());

        // Handle Player 2 components activation (Double cannon)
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
                                0,3,2,0
                        )
                })
        );
        // After this the Meteor fire is triggered (all players have activated their components)
        // Components are de-activated for next Meteor
        //---II Meteor--- (Direction LEFT)
        p1.getUser().getVirtualView().handleMessage(
                new Message<>(ack + "throw-dice", null)
        );
        int diceResult2 = Arrays.stream(game.getDiceValues()).mapToInt(Integer::intValue).sum();
        assertEquals(meteorsCard.getMeteors().get(1).getFile(), diceResult2);
        // Player 1 choose to activate Shield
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
                                0,3,2,1
                        )
                })
        );
        // Player 2 choose to do not activate any component (doesn't have Shield anyway)
        p2.getUser().getVirtualView().handleMessage(
                new Message<>(ack + "activate-components", new ComponentChoice[0])
        );
        //---III Meteor--- (Direction RIGHT)
        p1.getUser().getVirtualView().handleMessage(
                new Message<>(ack + "throw-dice", null)
        );
        int diceResult3 = Arrays.stream(game.getDiceValues()).mapToInt(Integer::intValue).sum();

        // Player 1 choose to do not activate Shield
        p1.getUser().getVirtualView().handleMessage(
                new Message<>(ack + "activate-components", new ComponentChoice[0])
        );
        // Player 2 choose to do not activate any Component
        p2.getUser().getVirtualView().handleMessage(
                new Message<>(ack + "activate-components", new ComponentChoice[0])
        );
        System.out.println("Fine carta");

        //---Assertions---

        // Check if the components are de-activated
        /*assertFalse(((Cannon)p1.getSpaceship().getTiles()[1][3].getComponent()).isActive());
        assertFalse(((Cannon)p2.getSpaceship().getTiles()[1][3].getComponent()).isActive());
        assertFalse(((Cannon)p2.getSpaceship().getTiles()[2][4].getComponent()).isActive());
        assertFalse(((Shield)p1.getSpaceship().getTiles()[2][4].getComponent()).isActive());*/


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