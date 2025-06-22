package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.controller.server.GameController;
import it.polimi.ingsw.psp52.controller.server.PlayerController;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.components.Cabin;
import it.polimi.ingsw.psp52.model.components.CargoHold;
import it.polimi.ingsw.psp52.model.components.Connector;
import it.polimi.ingsw.psp52.model.components.ConnectorType;
import it.polimi.ingsw.psp52.model.resources.Crew;
import it.polimi.ingsw.psp52.model.resources.CrewType;
import it.polimi.ingsw.psp52.model.resources.Good;
import it.polimi.ingsw.psp52.model.resources.GoodType;
import it.polimi.ingsw.psp52.view.messages.Message;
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

class AbandonedStationCardTest {

    Game game;
    AbandonedStationCard abandonedStationCard;
    EnumMap<Direction, Connector> connectors;

    @BeforeEach
    void setUp() {
        List<Player> players = new ArrayList<>();

        for (int i = 0; i < 3; i++) {
            User user = new User(new UserCredentials("user" + i, "pswUser"));
            MockVirtualView view = new MockVirtualView();
            user.setVirtualView(view);

            Player player = new Player(user);
            player.bindController(new PlayerController(player));

            // Crea la spaceship UNA volta sola per ogni player
            Tile[][] tiles = createSpaceshipTiles();
            Spaceship spaceship = new Spaceship(4, 5, tiles, "icon");
            player.setSpaceship(spaceship);

            players.add(player);
        }

        // Crea il gioco
        this.game = new Game("test", GameLevel.FIRST_FLIGHT);
        game.getPlayers().addAll(players);
        game.bindController(new GameController(game));

        game.startBuilding();
        game.startAdventure();
        game.getTurn().addAll(game.getActivePlayers());

        // Posiziona i giocatori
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

        // Creo la lista goods
        List<Good> goods = new ArrayList<>();
        goods.add(new Good(GoodType.BLUE));
        goods.add(new Good(GoodType.GREEN));

        // Creo la carta AbandonedStationCard
        this.abandonedStationCard = new AbandonedStationCard("abandonedIcon", GameLevel.FIRST_FLIGHT, 2, 3, goods);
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
    void testAbandonedStationCard_threePlayers_correctCrewChecks() {
        Player player1 = game.getActivePlayers().get(0);
        Player player2 = game.getActivePlayers().get(1);
        Player player3 = game.getActivePlayers().get(2);

        int initialPosition1 = player1.getPosition();
        int initialPosition2 = player2.getPosition();
        int initialPosition3 = player3.getPosition();

        // CargoHold per tutti
        CargoHold cargo1 = new CargoHold("cargoIcon", new EnumMap<>(connectors), "Standard", 3);
        CargoHold cargo2 = new CargoHold("cargoIcon", new EnumMap<>(connectors), "Standard", 3);
        CargoHold cargo3 = new CargoHold("cargoIcon", new EnumMap<>(connectors), "Standard", 3);

        player1.getSpaceship().getTiles()[1][2].addComponent(player1.getSpaceship().getTiles(), cargo1, true);
        player1.getController().getCargoHolds().add(cargo1);

        player2.getSpaceship().getTiles()[1][2].addComponent(player2.getSpaceship().getTiles(), cargo2, true);
        player2.getController().getCargoHolds().add(cargo2);

        player3.getSpaceship().getTiles()[1][2].addComponent(player3.getSpaceship().getTiles(), cargo3, true);
        player3.getController().getCargoHolds().add(cargo3);

        // Aggiunta cabine:
        //Player1: 4 membri equipaggio
        Cabin cabin1 = new Cabin("cabinIcon", new EnumMap<>(connectors), 2);
        cabin1.addCanHouse(CrewType.HUMAN);
        cabin1.addCrew(new Crew(CrewType.HUMAN), 0);
        cabin1.addCrew(new Crew(CrewType.HUMAN), 1);
        player1.getSpaceship().getTiles()[1][3].addComponent(player1.getSpaceship().getTiles(), cabin1, true);
        player1.getController().getCabins().add(cabin1);


        // Player3: 4 membri equipaggio
        Cabin cabin4 = new Cabin("cabinIcon", new EnumMap<>(connectors), 2);
        cabin4.addCanHouse(CrewType.HUMAN);
        cabin4.addCrew(new Crew(CrewType.HUMAN), 0);
        cabin4.addCrew(new Crew(CrewType.HUMAN), 1);
        player3.getSpaceship().getTiles()[1][3].addComponent(player3.getSpaceship().getTiles(), cabin4, true);
        player3.getController().getCabins().add(cabin4);


        // Avvio carta
        game.getController().nextGamePhase();
        game.getController().nextGamePhase();
        abandonedStationCard.discover(game);

        // Player1 rifiuta
        player1.getUser().getVirtualView().setUser(player1.getUser());
        player1.getUser().getVirtualView().handleMessage(new Message<>("card/abandoned-station/take", false));

        // Player2 accetta ma non ha abbastanza crew ( fallisce)
        player2.getUser().getVirtualView().setUser(player2.getUser());
        player2.getUser().getVirtualView().handleMessage(new Message<>("card/abandoned-station/take", true));

        //error
        player2.getUser().getVirtualView().handleMessage(new Message<>("card/abandoned-station/take", false));

        // Player3 accetta
        player3.getUser().getVirtualView().setUser(player3.getUser());
        player3.getUser().getVirtualView().handleMessage(new Message<>("card/abandoned-station/take", true));

        // Player3 deposita i goods
        player3.getUser().getVirtualView().handleMessage(new Message<>("card/abandoned-station/resources-transaction", new ResourceTransaction[]{
                new ResourceTransaction(ResourcePlacement.GRANTED_BUFFER, ResourcePlacement.COMPONENT, 0, 1, 2, 0),
                new ResourceTransaction(ResourcePlacement.GRANTED_BUFFER, ResourcePlacement.COMPONENT, 0, 1, 2, 1)
        }));

        // --- Asserzioni ---
        assertEquals(initialPosition1, player1.getPosition(), "Player1 non deve cambiare posizione (rifiutato).");
        assertEquals(initialPosition2, player2.getPosition(), "Player2 non deve cambiare posizione (crew insufficiente).");

        assertNotEquals(initialPosition3, player3.getPosition(), "Player3 deve essersi mosso.");
        assertTrue(player3.getPosition() < initialPosition3 || player3.getPosition() > initialPosition3,
                "Player3 deve essersi mosso indietro oppure aver fatto wrap-around.");

        boolean player3HasGoods = player3.getController().getCargoHolds().stream()
                .flatMap(cargo -> cargo.getGoods().stream())
                .count() >= 2;
        assertTrue(player3HasGoods, "Il CargoHold di Player3 deve contenere almeno due goods.");

        assertEquals(2, abandonedStationCard.getFlightDays(), "La carta deve avere 2 flight days.");
    }
}
