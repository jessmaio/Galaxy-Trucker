package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.controller.server.GameController;
import it.polimi.ingsw.psp52.controller.server.PlayerController;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.components.*;
import it.polimi.ingsw.psp52.model.resources.Crew;
import it.polimi.ingsw.psp52.model.resources.CrewType;
import it.polimi.ingsw.psp52.model.resources.Good;
import it.polimi.ingsw.psp52.model.resources.GoodType;
import it.polimi.ingsw.psp52.model.Direction;


import it.polimi.ingsw.psp52.view.server.MockVirtualView;
import it.polimi.ingsw.psp52.view.server.VirtualView;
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
    CombatZoneCard combatZoneCard2 = new CombatZoneCard("CombatZoneIcon", GameLevel.TWO, 4, 3, fires2);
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
            p.setSpaceship(new Spaceship(4, 5, createSpaceshipTiles(), "icon"));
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
        // Direzioni protette
        shieldedDirections = new HashSet<>();
        shieldedDirections.add(Direction.UP);
        shieldedDirections.add(Direction.LEFT);
        shieldedDirections.add(Direction.RIGHT);
        shieldedDirections.add(Direction.DOWN);
    }

    @Test
    void crewCriterion(){
        // Player 1 ha + equipaggio rispetto a Player 2
        Player p1 = game.getActivePlayers().getFirst();
        Player p2 = game.getActivePlayers().get(1);
        int start1 = p1.getPosition();
        int start2 = p2.getPosition();

        System.out.println("Initial position p1: " + start1);
        System.out.println("Initial position p2: " + start2);

        Cabin c0 = new Cabin("c", connectors, "std", 2);
        Cabin c1 = new Cabin("c", connectors, "std", 2);
        p1.getSpaceship().getTiles()[2][2].addComponent(p1.getSpaceship().getTiles(), c0, true);
        c0.addCrew(new Crew(CrewType.HUMAN), 0);
        c0.addCrew(new Crew(CrewType.HUMAN), 1);
        p1.getController().getCabins().add(c0);
        p2.getSpaceship().getTiles()[2][2].addComponent(p2.getSpaceship().getTiles(), c1, true);
        c1.addCrew(new Crew(CrewType.HUMAN), 0);
        p2.getController().getCabins().add(c1);

        game.getController().nextGamePhase();
        combatZoneCard1.discover(game);

        int expectedPosition = start2 - 1;
        //assertEquals(expectedPosition, game.getActivePlayers().get(1).getPosition());
        assertEquals(expectedPosition, p2.getPosition());
        assertEquals(start1, p1.getPosition());

        System.out.println("Initial position p1: " + p1.getPosition());
        System.out.println("Initial position p2: " + p2.getPosition());
    }

    @Test
    void enginePowerCriterion(){

    }

    @Test
    void firePowerCriterion(){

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