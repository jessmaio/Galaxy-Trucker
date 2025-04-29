package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.controller.server.GameController;
import it.polimi.ingsw.psp52.controller.server.PlayerController;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.components.*;
import it.polimi.ingsw.psp52.model.resources.Battery;
import it.polimi.ingsw.psp52.model.resources.Crew;
import it.polimi.ingsw.psp52.model.resources.CrewType;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.server.MockVirtualView;
import it.polimi.ingsw.psp52.view.server.VirtualView;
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
        // Creazioni connettori universali per components
        connectors = new EnumMap<>(Direction.class);
        for (Direction direction : Direction.values()) {
            connectors.put(direction, new Connector(ConnectorType.UNIVERSAL));
        }

        shieldedDirections = new HashSet<>();
        shieldedDirections.add(Direction.UP);
        shieldedDirections.add(Direction.LEFT);
        shieldedDirections.add(Direction.RIGHT);
        shieldedDirections.add(Direction.DOWN);

    }
    @Test
    void noShieldPlayer(){
        Player p1 = game.getActivePlayers().getFirst();
        // ---Creazione Nave p1---
        // Player 1: 2 cabine totali, 3 cannoni, 1 vano batterie
        Cabin cabin1 = new Cabin("iconCabin", connectors, "Standard", 2);
        Cannon cannon1 = new Cannon("iconCannon", connectors, 1f, 0);
        Cannon cannon2 = new Cannon("iconCannon", connectors, 2f, 1);
        Cannon cannon3 = new Cannon("iconCannon", connectors, 2f, 1);
        BatteryUnit batteryUnit = new BatteryUnit("iconBattery", connectors, 3);
        p1.getSpaceship().getTiles()[2][2].addComponent(p1.getSpaceship().getTiles(), cabin1, true);
        p1.getController().getCabins().add(cabin1);
        p1.getSpaceship().getTiles()[1][2].addComponent(p1.getSpaceship().getTiles(), cannon1, true);
        p1.getController().getCannons().add(cannon1);
        p1.getSpaceship().getTiles()[1][3].addComponent(p1.getSpaceship().getTiles(), cannon2, true);
        p1.getController().getCannons().add(cannon2);
        p1.getSpaceship().getTiles()[2][4].addComponent(p1.getSpaceship().getTiles(), cannon3, true);
        p1.getController().getCannons().add(cannon3);
        p1.getSpaceship().getTiles()[3][2].addComponent(p1.getSpaceship().getTiles(), batteryUnit, true);
        cabin1.addCrew(new Crew(CrewType.HUMAN),0);
        cabin1.addCrew(new Crew(CrewType.HUMAN),1);
        batteryUnit.addBattery(new Battery(), 0);
        batteryUnit.addBattery(new Battery(), 1);
        batteryUnit.addBattery(new Battery(), 2);

        game.getController().nextGamePhase();
        meteorsCard.discover(game);

        p1.getUser().getVirtualView().setUser(p1.getUser());
        String ack = meteorsCard.getCardActionBaseName();
        @SuppressWarnings("unchecked")
        Message<Integer[]> dice = (Message<Integer[]>) p1.getUser().getVirtualView().handleMessage(
                new Message<>(ack + "throw-dice", new Object[0])
        );
        int diceResult = Arrays.stream(dice.getBody()).mapToInt(Integer::intValue).sum();

        assertEquals(meteorsCard.getMeteors().get(0).getFile(), diceResult);
        assertTrue(diceResult >= 2 && diceResult <= 12);

    }
    @Test
    void withShieldPlayer(){
        // Covered directions : All (just for this test, normally 2 directions only)
        Player p1 = game.getActivePlayers().getFirst();
        // ---Creazione Nave p1---
        // Player 1: 2 cabine totali, 3 cannoni, 1 scudo, 1 vano batterie
        Cabin cabin1 = new Cabin("iconCabin", connectors, "Standard", 2);
        Cannon cannon1 = new Cannon("iconCannon", connectors, 1f, 0);
        Cannon cannon2 = new Cannon("iconCannon", connectors, 2f, 1);
        Cannon cannon3 = new Cannon("iconCannon", connectors, 2f, 1);
        BatteryUnit batteryUnit = new BatteryUnit("iconBattery", connectors, 3);
        Shield shield = new Shield("iconShield", connectors, shieldedDirections, 1);
        p1.getSpaceship().getTiles()[2][2].addComponent(p1.getSpaceship().getTiles(), cabin1, true);
        p1.getController().getCabins().add(cabin1);
        p1.getSpaceship().getTiles()[1][2].addComponent(p1.getSpaceship().getTiles(), cannon1, true);
        p1.getController().getCannons().add(cannon1);
        p1.getSpaceship().getTiles()[1][3].addComponent(p1.getSpaceship().getTiles(), cannon2, true);
        p1.getController().getCannons().add(cannon2);
        p1.getSpaceship().getTiles()[2][4].addComponent(p1.getSpaceship().getTiles(), cannon3, true);
        p1.getController().getCannons().add(cannon3);
        p1.getSpaceship().getTiles()[3][2].addComponent(p1.getSpaceship().getTiles(), batteryUnit, true);
        cabin1.addCrew(new Crew(CrewType.HUMAN),0);
        cabin1.addCrew(new Crew(CrewType.HUMAN),1);
        batteryUnit.addBattery(new Battery(), 0);
        batteryUnit.addBattery(new Battery(), 1);
        batteryUnit.addBattery(new Battery(), 2);

        game.getController().nextGamePhase();
        meteorsCard.discover(game);

        p1.getUser().getVirtualView().setUser(p1.getUser());
        String ack = meteorsCard.getCardActionBaseName();
        @SuppressWarnings("unchecked")
        Message<Integer[]> dice = (Message<Integer[]>) p1.getUser().getVirtualView().handleMessage(
                new Message<>(ack + "throw-dice", new Object[0])
        );
        int diceResult = Arrays.stream(dice.getBody()).mapToInt(Integer::intValue).sum();

        assertEquals(meteorsCard.getMeteors().get(0).getFile(), diceResult);
        assertTrue(diceResult >= 2 && diceResult <= 12);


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