
package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.controller.server.GameController;
import it.polimi.ingsw.psp52.controller.server.PlayerController;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.components.*;
import it.polimi.ingsw.psp52.model.resources.Crew;
import it.polimi.ingsw.psp52.model.resources.CrewType;
import it.polimi.ingsw.psp52.view.messages.dto.UserCredentials;
import it.polimi.ingsw.psp52.view.server.MockVirtualView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EpidemicCardTest {

    Game game;
    EpidemicCard epidemicCard;
    EnumMap<Direction, Connector> connectors;

    @BeforeEach
    void setUp() {
        List<Player> players = new ArrayList<>();
        for (int i = 0; i < 1; i++) {
            User user = new User(new UserCredentials("user" + i, "pswUser"));
            MockVirtualView view = new MockVirtualView();
            user.setVirtualView(view);
            Player player = new Player(user);
            player.bindController(new PlayerController(player));
            player.setPosition(i);
            Tile[][] tiles = createSpaceshipTiles();
            player.setSpaceship(new Spaceship(4, 5, tiles, "icon"));

            players.add(player);
        }

        this.game = new Game("test", GameLevel.FIRST_FLIGHT);
        game.getPlayers().addAll(players);
        game.bindController(new GameController(game));
        for (Player p : players) {
            p.bindController(new PlayerController(p));
            p.setSpaceship(new Spaceship(4,5, createSpaceshipTiles(), "icon"));
        }

        game.startBuilding();
        game.getController().nextGamePhase();
        game.startAdventure();
        game.getTurn().addAll(game.getActivePlayers());

        for (Player p : players) {
            int pos = game.getBoard().getStartPositions()[0];
            p.setPosition(pos);
            game.getBoard().getPath()[pos].setOccupied(true);
        }

        // Inizializza connectors universali
        connectors = new EnumMap<>(Direction.class);
        for (Direction direction : Direction.values()) {
            connectors.put(direction, new Connector(ConnectorType.UNIVERSAL));
        }

        // Creo la carta Epidemic
        this.epidemicCard = new EpidemicCard("epidemicIcon", GameLevel.FIRST_FLIGHT);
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
    void testEpidemicCard_removesCrewFromConnectedCabins_andKeepsUnconnectedCabin() {
        Player player = game.getActivePlayers().getFirst();
        Tile[][] tiles = player.getSpaceship().getTiles();

        // Aggiungo due cabine collegate
        Cabin cabin1 = new Cabin("cabinIcon1", new EnumMap<>(connectors), 2);
        Cabin cabin2 = new Cabin("cabinIcon2", new EnumMap<>(connectors), 2);

        tiles[1][2].addComponent(tiles, cabin1, true);
        tiles[1][3].addComponent(tiles, cabin2, true);

        cabin1.addCanHouse(CrewType.HUMAN);
        cabin2.addCanHouse(CrewType.HUMAN);

        cabin1.addCrew(new Crew(CrewType.HUMAN), 0);
        cabin2.addCrew(new Crew(CrewType.HUMAN), 0);

        // Recupero la cabina di default in (2,3)
        Cabin defaultCabin = (Cabin) tiles[2][3].getComponent();
        assertNotNull(defaultCabin, "La cabina di default in (2,3) deve esistere.");

        // --- Nuovo blocco: creo motore e cabina scollegata ---

        Engine engine = new Engine("engineIcon", new EnumMap<>(connectors), 2, 1);
        Cabin safeCabin = new Cabin("safeCabinIcon", new EnumMap<>(connectors), 2);

        tiles[2][4].addComponent(tiles, engine, true);  // motore in (2,4)
        tiles[2][5].addComponent(tiles, safeCabin, true);  // cabina sicura in (2,5)

        safeCabin.addCanHouse(CrewType.HUMAN);
        safeCabin.addCrew(new Crew(CrewType.HUMAN), 0); // un umano salvo

        // Conferma stato iniziale
        assertEquals(1, cabin1.getCrew().size(), "Cabin1 deve iniziare con 1 crew.");
        assertEquals(1, cabin2.getCrew().size(), "Cabin2 deve iniziare con 1 crew.");
        assertEquals(2, defaultCabin.getCrew().size(), "DefaultCabin deve iniziare con 2 crew.");
        assertEquals(1, safeCabin.getCrew().size(), "SafeCabin deve iniziare con 1 crew.");

        // Avvio carta
        game.getController().nextGamePhase();
        epidemicCard.discover(game);

        // Dopo epidemia
        assertEquals(0, cabin1.getCrew().size(), "Cabin1 deve essere vuota dopo l'epidemia.");
        assertEquals(0, cabin2.getCrew().size(), "Cabin2 deve essere vuota dopo l'epidemia.");
        assertEquals(1, defaultCabin.getCrew().size(), "DefaultCabin deve avere 1 crew dopo l'epidemia.");
        assertEquals(1, safeCabin.getCrew().size(), "SafeCabin deve avere ancora 1 crew.");

        // Controlla che il player abbia esattamente 2 membri crew rimasti
        int totalCrew = new Crew(CrewType.ANY).count(player);
        assertEquals(2, totalCrew, "Il player deve avere 2 membri dell'equipaggio rimasti.");
    }


}
