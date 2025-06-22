package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.controller.server.GameController;
import it.polimi.ingsw.psp52.controller.server.PlayerController;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.components.*;
import it.polimi.ingsw.psp52.model.resources.Battery;
import it.polimi.ingsw.psp52.model.resources.Good;
import it.polimi.ingsw.psp52.model.resources.GoodType;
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

class SmugglersCardTest {

    Game game;
    SmugglersCard smugglersCard;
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

        // Creo la carta Smugglers
        List<Good> goods = new ArrayList<>();
        goods.add(new Good(GoodType.BLUE));
        this.smugglersCard = new SmugglersCard("smugglerIcon", GameLevel.FIRST_FLIGHT, 2, 2, 2, goods);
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
    void testSmugglersCard_fullScenarioWithFourPlayers() {
        // Setup componenti di tutti i giocatori
        for (int i = 0; i < 4; i++) {
            Player player = game.getActivePlayers().get(i);
            Tile[][] tiles = player.getSpaceship().getTiles();

            // BatteryUnit con 2 batterie per tutti
            BatteryUnit batteryUnit = new BatteryUnit("batteryIcon", new EnumMap<>(connectors), 2);
            batteryUnit.addBattery(new Battery(), 0);
            batteryUnit.addBattery(new Battery(), 1);
            tiles[3][2].addComponent(tiles, batteryUnit, true);

            // CargoHold Special per tutti
            CargoHold cargoHold = new CargoHold("cargoIcon", new EnumMap<>(connectors), "Special", 4);
            tiles[3][3].addComponent(tiles, cargoHold, true);
            tiles[3][4].addComponent(tiles, new Cabin("", connectors, 2), true);

            if (i == 0) {
                // Primo player: 2 rossi + 1 blu
                cargoHold.addGood(new Good(GoodType.RED), 0);
                cargoHold.addGood(new Good(GoodType.RED), 1);
                cargoHold.addGood(new Good(GoodType.BLUE), 2);

                // Cannoni: potenza 3 (2+1) ma non li userà
                Cannon cannon1 = new Cannon("cannon2Icon", new EnumMap<>(connectors), 2.0f, 1);
                Cannon cannon2 = new Cannon("cannon1Icon", new EnumMap<>(connectors), 1.0f, 0);
                tiles[2][2].addComponent(tiles, cannon1, true);
                tiles[2][3].addComponent(tiles, cannon2, true);
            } else if (i == 1) {

                // Secondo player: 2 rossi + 1 blu
                cargoHold.addGood(new Good(GoodType.RED), 0);
                cargoHold.addGood(new Good(GoodType.RED), 1);
                cargoHold.addGood(new Good(GoodType.BLUE), 2);

                // Secondo player: cannone da 1.0
                Cannon cannon = new Cannon("cannon1Icon", new EnumMap<>(connectors), 1.0f, 0);
                tiles[2][3].addComponent(tiles, cannon, true);
            } else if (i == 2) {
                // Terzo player: cannoncino da 2.0
                Cannon cannon = new Cannon("cannon2Icon", new EnumMap<>(connectors), 2.0f, 1);
                tiles[2][3].addComponent(tiles, cannon, true);
            } else if (i == 3) {
                // Quarto player: cannoni 2+1
                Cannon cannon1 = new Cannon("cannon2Icon", new EnumMap<>(connectors), 2.0f, 1);
                Cannon cannon2 = new Cannon("cannon1Icon", new EnumMap<>(connectors), 1.0f, 0);
                tiles[2][2].addComponent(tiles, cannon1, true);
                tiles[2][3].addComponent(tiles, cannon2, true);
            }
        }

        // Avvia la carta
        game.getController().nextGamePhase();
        game.getController().nextGamePhase();
        smugglersCard.discover(game);

        // --- Simulazione turni ---

        // Player1: NON attiva cannoni
        Player player1 = game.getActivePlayers().get(0);
        Player player2 = game.getActivePlayers().get(1);
        Player player3 = game.getActivePlayers().get(2);
        Player player4 = game.getActivePlayers().get(3);


        player1.getUser().getVirtualView().setUser(player1.getUser());
        Message<?> response = player1.getUser().getVirtualView().handleMessage(
                new Message<>("card/smugglers/activate-components", new ComponentChoice[0])
        );

        response = player1.getUser().getVirtualView().handleMessage(
                new Message<>("card/smugglers/resources-transaction", new ResourceTransaction[]{
                        new ResourceTransaction(
                                ResourcePlacement.COMPONENT,         // FROM: da COMPONENT
                                ResourcePlacement.REVOKED_BUFFER,    // TO: a REVOKED_BUFFER
                                0,
                                3, 3, 0                              // Coordinate CargoHold (row=1, col=3)
                        ),
                        new ResourceTransaction(
                                ResourcePlacement.COMPONENT,
                                ResourcePlacement.REVOKED_BUFFER,
                                0,
                                3, 3, 1
                        )
                })
        );


        //Player2: non attiva cannoni
        player2.getUser().getVirtualView().setUser(player2.getUser());
        response = player2.getUser().getVirtualView().handleMessage(
                new Message<>("card/smugglers/activate-components", new ComponentChoice[0])
        );


        response = player2.getUser().getVirtualView().handleMessage(
                new Message<>("card/smugglers/resources-transaction", new ResourceTransaction[]{
                        new ResourceTransaction(
                                ResourcePlacement.COMPONENT,
                                ResourcePlacement.REVOKED_BUFFER,
                                0,
                                3, 3, 0
                        ),
                        new ResourceTransaction(
                                ResourcePlacement.COMPONENT,
                                ResourcePlacement.REVOKED_BUFFER,
                                0,
                                3, 3, 1
                        )
                })
        );


        // Player3: attiva cannoncino da 2.0
        player3.getUser().getVirtualView().setUser(player3.getUser());
        response = player3.getUser().getVirtualView().handleMessage(
                new Message<>("card/smugglers/activate-components", new ComponentChoice[]{new ComponentChoice(2, 3)})
        );
        response = player3.getUser().getVirtualView().handleMessage(
                new Message<>("card/smugglers/resources-transaction", new ResourceTransaction[]{
                        new ResourceTransaction(ResourcePlacement.COMPONENT, ResourcePlacement.REVOKED_BUFFER, 0, 3, 2, 0)
                })
        );

        // Player4: attiva cannon 2.0 + cannon 1.0
        player4.getUser().getVirtualView().setUser(player4.getUser());
        response = player4.getUser().getVirtualView().handleMessage(
                new Message<>("card/smugglers/activate-components", new ComponentChoice[]{
                        new ComponentChoice(2, 2),
                        new ComponentChoice(2, 3)
                })
        );
        response = player4.getUser().getVirtualView().handleMessage(
                new Message<>("card/smugglers/resources-transaction", new ResourceTransaction[]{
                        new ResourceTransaction(ResourcePlacement.COMPONENT, ResourcePlacement.REVOKED_BUFFER, 0, 3, 2, 0)
                })
        );

        response = player4.getUser().getVirtualView().handleMessage(
                new Message<>("card/smugglers/resources-transaction", new ResourceTransaction[]{
                        new ResourceTransaction(ResourcePlacement.GRANTED_BUFFER, ResourcePlacement.COMPONENT, 0, 3, 3, 0)
                })
        );


        // --- Asserzioni finali ---
        CargoHold cargo1 = (CargoHold) player1.getSpaceship().getTiles()[3][3].getComponent();
        CargoHold cargo2 = (CargoHold) player2.getSpaceship().getTiles()[3][3].getComponent();
        CargoHold cargo3 = (CargoHold) player3.getSpaceship().getTiles()[3][3].getComponent();
        CargoHold cargo4 = (CargoHold) player4.getSpaceship().getTiles()[3][3].getComponent();

        // Player1 deve avere solo 1 merce (perde le 2 rosse)
        assertEquals(1, cargo1.getGoods().size(), "Player1 deve avere 1 merce rimasta.");

        // Player2 deve avere 0 merci
        assertEquals(1, cargo2.getGoods().size(), "Player2 deve avere 1 merce rimasta.");

        // Player3 deve avere 0 merci (non aveva merci all'inizio)
        assertEquals(0, cargo3.getGoods().size(), "Player3 deve avere 0 merci.");

        // Player4 deve avere 1 merce guadagnata
        assertEquals(1, cargo4.getGoods().size(), "Player4 deve avere 1 merce guadagnata.");

        // --- Verifica metodi getter della carta ---
        assertEquals(2, smugglersCard.getRequiredFirepower(), "La requiredFirepower della carta deve essere 2.");
        assertEquals(2, smugglersCard.getGoodsLost(), "La goodsLost della carta deve essere 2.");
        assertEquals(1, smugglersCard.getGoods().size(), "La lista di goods della carta deve contenere 1 elemento.");
        assertEquals(GoodType.BLUE, smugglersCard.getGoods().getFirst().getGoodType(), "Il tipo di good deve essere BLUE.");

    }


}