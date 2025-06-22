package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.controller.server.GameController;
import it.polimi.ingsw.psp52.controller.server.PlayerController;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.components.*;
import it.polimi.ingsw.psp52.util.generators.SpaceshipsGenerator;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.dto.ComponentChoice;
import it.polimi.ingsw.psp52.view.messages.dto.UserCredentials;
import it.polimi.ingsw.psp52.view.server.MockVirtualView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class MeteorsCardSplitTest {

    Game game;

    @BeforeEach
    void setUp() {
        List<Player> players = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            User user = new User(new UserCredentials("user" + i, "psw"));
            MockVirtualView view = new MockVirtualView();
            user.setVirtualView(view);
            Player player = new Player(user);
            player.setColor(i == 0 ? PlayerColor.RED : PlayerColor.BLUE);
            players.add(player);
        }

        game = new Game("test", GameLevel.FIRST_FLIGHT);
        game.getPlayers().addAll(players);
        game.bindController(new GameController(game));

        for (Player p : players) {
            p.bindController(new PlayerController(p));
            p.setSpaceship(SpaceshipsGenerator.generateSpaceship(GameLevel.FIRST_FLIGHT, p));
        }

        game.startBuilding();
        game.startAdventure();

        for (int i = 0; i < players.size(); i++) {
            int pos = game.getBoard().getStartPositions()[i];
            players.get(i).setPosition(pos);
            game.getBoard().getPath()[pos].setOccupied(true);
        }
    }

    @Test
    void splitShipOnMeteorHit() {
        Player player = game.getActivePlayers().getFirst();
        MockVirtualView view = (MockVirtualView) player.getUser().getVirtualView();

        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        for (Direction d : Direction.values())
            connectors.put(d, new Connector(ConnectorType.UNIVERSAL));

        Tile[][] tiles = player.getSpaceship().getTiles();
        tiles[2][1].addComponent(tiles, new Cabin("icon", connectors, 2), true);
        tiles[2][2].addComponent(tiles, new Cabin("icon", connectors, 2), true);
        tiles[2][4].addComponent(tiles, new Cabin("icon", connectors, 2), true);
        tiles[2][5].addComponent(tiles, new Cabin("icon", connectors, 2), true);

        Player second = game.getActivePlayers().get(1);
        Tile[][] secondTiles = second.getSpaceship().getTiles();
        EnumMap<Direction, Connector> secondConnectors = new EnumMap<>(Direction.class);
        for (Direction d : Direction.values())
            secondConnectors.put(d, new Connector(ConnectorType.UNIVERSAL));
        secondTiles[3][3].addComponent(secondTiles, new Cabin("icon", secondConnectors, 2), true);

        // Crea carta meteoriti e setup
        IncomingFire meteor = new IncomingFire(IncomingFireType.METEOR_BIG, Direction.DOWN);
        MeteorsCard splitCard = new MeteorsCard("Meteors", GameLevel.FIRST_FLIGHT, List.of(meteor));
        game.setDiscoveredCard(splitCard);
        game.getPiles().getFirst().getCards().clear();
        game.getPiles().getFirst().getCards().add(splitCard);

        game.getController().nextGamePhase(); // SHIP_BUILD -> ADVENTURE_IDLE
        game.getController().nextGamePhase(); // ADVENTURE_IDLE -> CARD_DISCOVERED
        splitCard.discover(game);

        // Simula lancio dadi e imposta meteorite per colpire colonna 3
        view.handleMessage(new Message<>(splitCard.getCardActionBaseName() + "throw-dice", null));
        game.getDiceValues()[0] = 2;
        game.getDiceValues()[1] = 5;
        meteor.setFile(7);

        // Attivazioni
        view.handleMessage(new Message<>(splitCard.getCardActionBaseName() + "activate-components", new ComponentChoice[0]));
        MockVirtualView secondView = (MockVirtualView) second.getUser().getVirtualView();
        secondView.handleMessage(new Message<>(splitCard.getCardActionBaseName() + "activate-components", new ComponentChoice[0]));

        // Verifica divisione nave
        assertEquals(2, player.getSpaceshipPieces().size());

        // Simula scelta del pezzo da tenere
        view.handleMessage(new Message<>("card/meteors/spaceship/choose", 0));
        assertNotNull(player.getSpaceship());
    }

}
