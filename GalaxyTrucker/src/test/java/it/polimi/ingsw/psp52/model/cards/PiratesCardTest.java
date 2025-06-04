package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.controller.server.GameController;
import it.polimi.ingsw.psp52.controller.server.PlayerController;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.components.*;
import it.polimi.ingsw.psp52.model.resources.Battery;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.dto.ComponentChoice;
import it.polimi.ingsw.psp52.view.messages.dto.ResourcePlacement;
import it.polimi.ingsw.psp52.view.messages.dto.ResourceTransaction;
import it.polimi.ingsw.psp52.view.messages.dto.UserCredentials;
import it.polimi.ingsw.psp52.view.server.MockVirtualView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PiratesCardTest {

    Game game;
    PiratesCard piratesCard;
    EnumMap<Direction, Connector> connectors;

    @BeforeEach
    void setUp() {
        List<Player> players = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            User user = new User(new UserCredentials("user" + i, "pswUser"));
            MockVirtualView view = new MockVirtualView();
            user.setVirtualView(view);
            Player player = new Player(user);
            player.bindController(new PlayerController(player));
            Tile[][] tiles = createSpaceshipTiles();
            player.setSpaceship(new Spaceship(4, 5, tiles, "icon"));
            players.add(player);
        }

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

        for (int i = 0; i < players.size(); i++) {
            int pos = game.getBoard().getStartPositions()[i];
            players.get(i).setPosition(pos);
            game.getBoard().getPath()[pos].setOccupied(true);
        }

        connectors = new EnumMap<>(Direction.class);
        for (Direction direction : Direction.values()) {
            connectors.put(direction, new Connector(ConnectorType.UNIVERSAL));
        }

        List<IncomingFire> fire = new ArrayList<>();
        fire.add(new IncomingFire(IncomingFireType.CANNON_LIGHT, Direction.UP));
        this.piratesCard = new PiratesCard("piratesIcon", GameLevel.FIRST_FLIGHT, 2, 2, 3, fire);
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
    void testPiratesCard() {
        for (int i = 0; i < 4; i++) {
            Player player = game.getActivePlayers().get(i);
            Tile[][] tiles = player.getSpaceship().getTiles();

            // BatteryUnit con batterie
            BatteryUnit batteryUnit = new BatteryUnit("batteryIcon", new EnumMap<>(connectors), 2);
            batteryUnit.addBattery(new Battery(), 0);
            batteryUnit.addBattery(new Battery(), 1);
            tiles[1][4].addComponent(tiles, batteryUnit, true);
            tiles[2][4].addComponent(tiles, new Cabin("", connectors, 2), true);
            if (i == 0) {
                // Primo player: cannoni da 1.0
                Cannon cannon = new Cannon("cannon1Icon", new EnumMap<>(connectors), 1.0f, 0);
                tiles[2][3].addComponent(tiles, cannon, true);
            } else if (i == 1) {
                // Secondo player: cannoni da 2.0
                Cannon cannon = new Cannon("cannon2Icon", new EnumMap<>(connectors), 2.0f, 1);
                tiles[2][3].addComponent(tiles, cannon, true);
            } else if (i == 2) {
                // Terzo player: cannoni 2+1
                Cannon cannon1 = new Cannon("cannon2Icon", new EnumMap<>(connectors), 2.0f, 1);
                Cannon cannon2 = new Cannon("cannon1Icon", new EnumMap<>(connectors), 1.0f, 0);
                tiles[2][2].addComponent(tiles, cannon1, true);
                tiles[2][3].addComponent(tiles, cannon2, true);
            } else if (i == 3) {
                // Quarto player: senza cannoni
            }
        }



        game.getController().nextGamePhase();
        piratesCard.discover(game);

        Player player1 = game.getActivePlayers().get(0);
        Player player2 = game.getActivePlayers().get(1);

        Tile[][] tiles = player1.getSpaceship().getTiles();

        Engine engine1 = new Engine("engineIcon", new EnumMap<>(connectors), 2, 1);
        Engine engine2 = new Engine("engineIcon", new EnumMap<>(connectors), 2, 1);
        Engine engine3 = new Engine("engineIcon", new EnumMap<>(connectors), 2, 1);
        Engine engine4 = new Engine("engineIcon", new EnumMap<>(connectors), 2, 1);
        Engine engine5 = new Engine("engineIcon", new EnumMap<>(connectors), 2, 1);

        tiles[3][1].addComponent(tiles, engine1, true);
        tiles[3][2].addComponent(tiles, engine2, true);
        tiles[3][3].addComponent(tiles, engine3, true);
        tiles[3][4].addComponent(tiles, engine4, true);
        tiles[3][5].addComponent(tiles, engine5, true);


        // Player1 combatte con cannon da 1 che non basta
        player1.getUser().getVirtualView().setUser(player1.getUser());
        player1.getUser().getVirtualView().handleMessage(
                new Message<>("card/pirates/activate-components", new ComponentChoice[]{new ComponentChoice(2, 3)})
        );

        // Player1 tira i dadi per subire l'attacco
        Message<?> response = player1.getUser().getVirtualView().handleMessage(
                new Message<>("card/pirates/throw-dice", null)
        );


        // Player1 decide di non attivare scudi
        player1.getUser().getVirtualView().handleMessage(
                new Message<>("card/pirates/activate-components", new ComponentChoice[0]) // Nessun scudo attivato
        );


        //Verifica se un componente è stato eliminato o no

        Integer[] dice = (Integer[]) response.getBody();
        int file = Arrays.stream(dice).mapToInt(Integer::intValue).sum();

        Spaceship spaceship = player1.getSpaceship();
        Tile[][] tilesPlayer1 = spaceship.getTiles();
        Direction direction = Direction.UP;

        boolean shipHit = true;
        if (direction == Direction.UP || direction == Direction.DOWN) {
            if (file < 5 || file > 9) {
                shipHit = false;
            } else {
                file = file - spaceship.getStartingCol();
            }
        } else if (direction == Direction.LEFT || direction == Direction.RIGHT) {
            if (file < 5 || file > 9) {
                shipHit = false;
            } else {
                file = file - spaceship.getStartingRow();
            }
        }

        long remainingComponents = Arrays.stream(tilesPlayer1)
                .flatMap(Arrays::stream)
                .filter(tile -> tile.getComponent() != null)
                .count();

        if (shipHit) {
            assertEquals(7, remainingComponents, "Doveva essere distrutto un componente");
        } else {
            assertEquals(8, remainingComponents, "Non doveva essere distrutto nessun componente");
        }




        // Player2 combatte con cannon da 2.0 (vittoria)
        player2.getUser().getVirtualView().setUser(player2.getUser());
        player2.getUser().getVirtualView().handleMessage(
                new Message<>("card/pirates/activate-components", new ComponentChoice[]{new ComponentChoice(2, 3)})
        );
        player2.getUser().getVirtualView().handleMessage(
                new Message<>("card/pirates/resources-transaction", new ResourceTransaction[]{
                        new ResourceTransaction(ResourcePlacement.COMPONENT, ResourcePlacement.REVOKED_BUFFER, 0, 1, 2, 0)
                })
        );



        // --- Verifica getter della carta
        assertEquals(2, piratesCard.getFlightDays(), "La flightDays della carta deve essere 2.");
        assertEquals(2, piratesCard.getRequiredFirepower(), "La requiredFirepower della carta deve essere 2.");
        assertEquals(3, piratesCard.getCredits(), "La credits della carta deve essere 3.");
        assertEquals(1, piratesCard.getIncomingFire().size(), "La carta deve avere 1 incoming fire.");
        assertNotNull(piratesCard.copy(), "Il metodo copy() dovrebbe restituire un oggetto non nullo.");
    }
}

