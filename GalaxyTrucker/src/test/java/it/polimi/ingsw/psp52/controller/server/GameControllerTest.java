package it.polimi.ingsw.psp52.controller.server;

import it.polimi.ingsw.psp52.controller.strategies.ResourceTransactionsStrategy;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.components.*;
import it.polimi.ingsw.psp52.model.resources.*;
import it.polimi.ingsw.psp52.util.generators.SpaceshipsGenerator;
import it.polimi.ingsw.psp52.view.messages.dto.ResourcePlacement;
import it.polimi.ingsw.psp52.view.messages.dto.ResourceTransaction;
import it.polimi.ingsw.psp52.view.messages.dto.UserCredentials;
import it.polimi.ingsw.psp52.view.server.MockVirtualView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class GameControllerTest {

    private Game game;

    @BeforeEach
    void setUp() {
        game = new Game("G1", GameLevel.FIRST_FLIGHT);
        GameController gameController = new GameController(game);
        User user = new User(new UserCredentials("username", "password"));
        user.setVirtualView(new MockVirtualView());
        Player p = new Player(user);
        p.setColor(PlayerColor.BLUE);
        game.addPlayer(p);
        Spaceship spaceship = SpaceshipsGenerator.generateSpaceship(GameLevel.FIRST_FLIGHT, p);
        p.setSpaceship(spaceship);
        Tile[][] tiles = spaceship.getTiles();

        EnumMap<Direction, Connector> universalConnectors = new EnumMap<>(Direction.class);
        for (Direction dir : Direction.values()) {
            universalConnectors.put(dir, new Connector(ConnectorType.UNIVERSAL));
        }

        // Componenti fittizi con connettori universali
        Engine engine1 = new Engine("engine1", new EnumMap<>(universalConnectors), 1, 0);
        Engine engine2 = new Engine("engine2", new EnumMap<>(universalConnectors), 1, 0);
        Engine engine3 = new Engine("engine3", new EnumMap<>(universalConnectors), 2, 1);
        CargoHold cargo1 = new CargoHold("cargo1", new EnumMap<>(universalConnectors), "Special", 2);
        CargoHold cargo2 = new CargoHold("cargo2", new EnumMap<>(universalConnectors), "Standard", 3);
        BatteryUnit battery = new BatteryUnit("battery", new EnumMap<>(universalConnectors), 2);
        BatteryUnit battery1 = new BatteryUnit("battery1", new EnumMap<>(universalConnectors), 2);
        BatteryUnit battery2 = new BatteryUnit("battery2", new EnumMap<>(universalConnectors), 2);
        Cannon cannon1 = new Cannon("cannon1", new EnumMap<>(universalConnectors), 1f, 0);
        Cannon cannon2 = new Cannon("cannon2", new EnumMap<>(universalConnectors), 1f, 0);
        Cannon cannon3 = new Cannon("cannon3", new EnumMap<>(universalConnectors), 2f, 1);
        Cannon cannon4 = new Cannon("cannon4", new EnumMap<>(universalConnectors), 2f, 1);
        Cabin cabin1 = new Cabin( "cabin1", new EnumMap<>(universalConnectors), 2);
        Cabin cabin2 = new Cabin( "cabin2", new EnumMap<>(universalConnectors), 2);
        Shield shield = new Shield("shield", new EnumMap<>(universalConnectors), new HashSet<>(Set.of(Direction.UP, Direction.RIGHT)), 1);
        Shield shield1 = new Shield("shield1", new EnumMap<>(universalConnectors), new HashSet<>(Set.of(Direction.UP, Direction.RIGHT)), 1);
        LifeSupportSystem lss = new LifeSupportSystem("lss", new EnumMap<>(universalConnectors), CrewType.PURPLE_ALIEN);

        // Discover per visualizzarli
        engine1.discover();
        engine2.discover();
        engine3.discover();
        cargo1.discover();
        cargo2.discover();
        battery.discover();
        battery1.discover();
        battery2.discover();
        cannon1.discover();
        cannon2.discover();
        cannon3.discover();
        cannon4.discover();
        cabin1.discover();
        cabin2.discover();
        shield.discover();
        shield1.discover();
        lss.discover();

        // Rotazione
        shield1.rotate(Direction.RIGHT);
        shield1.rotate(Direction.RIGHT);

        // Posizionamento
        tiles[3][3].addComponent(tiles, engine1, true);
        tiles[4][2].addComponent(tiles, engine2, true);
        // tiles[4][5].addComponent(tiles, engine3, true);
        tiles[2][4].addComponent(tiles, cargo1, true);
        tiles[3][4].addComponent(tiles, cargo2, true);
        tiles[1][3].addComponent(tiles, cannon1, true);
        tiles[1][2].addComponent(tiles, cannon2, true);
        tiles[2][1].addComponent(tiles, cannon3, true);
        tiles[2][5].addComponent(tiles, cannon4, true);
        tiles[1][4].addComponent(tiles, shield, true);
        tiles[3][1].addComponent(tiles, cabin1, true);
        tiles[3][5].addComponent(tiles, cabin2, true);
        tiles[2][2].addComponent(tiles, battery, true);
        tiles[4][1].addComponent(tiles, battery1, true);
        tiles[4][4].addComponent(tiles, battery2, true);
        tiles[3][2].addComponent(tiles, shield1, true);
        tiles[4][5].addComponent(tiles, lss, true);

        spaceship.checkIntegrity();
    }

    @Test
    void autoRemoveResourcesTransactions_1() {
        Player p = game.getPlayers().getFirst();

        // Aggiunta merci
        ((CargoHold) p.getSpaceship().getTiles()[2][4].getComponent()).addGood(new Good(GoodType.YELLOW), 0);
        ((CargoHold) p.getSpaceship().getTiles()[2][4].getComponent()).addGood(new Good(GoodType.RED), 1);
        ((CargoHold) p.getSpaceship().getTiles()[3][4].getComponent()).addGood(new Good(GoodType.BLUE), 0);
        ((CargoHold) p.getSpaceship().getTiles()[3][4].getComponent()).addGood(new Good(GoodType.YELLOW), 1);
        ((CargoHold) p.getSpaceship().getTiles()[3][4].getComponent()).addGood(new Good(GoodType.GREEN), 2);

        // Aggiunta equipaggio
        ((Cabin) p.getSpaceship().getTiles()[3][1].getComponent()).addCrew(new Crew(CrewType.HUMAN), 0);
        ((Cabin) p.getSpaceship().getTiles()[3][1].getComponent()).addCrew(new Crew(CrewType.HUMAN), 1);
        ((Cabin) p.getSpaceship().getTiles()[3][5].getComponent()).addCrew(new Crew(CrewType.PURPLE_ALIEN), 1);

        // Aggiunta batterie
        ((BatteryUnit) p.getSpaceship().getTiles()[2][2].getComponent()).addBattery(new Battery(), 1);
        ((BatteryUnit) p.getSpaceship().getTiles()[4][1].getComponent()).addBattery(new Battery(), 0);
        ((BatteryUnit) p.getSpaceship().getTiles()[4][4].getComponent()).addBattery(new Battery(), 0);
        ((BatteryUnit) p.getSpaceship().getTiles()[4][4].getComponent()).addBattery(new Battery(), 1);

        Battery b = new Battery();
        b.revoke(p, 3);

        Crew c = new Crew(CrewType.ANY);
        c.revoke(p, 3);

        Good g = new Good(GoodType.RED);
        g.revoke(p, 4);

        g.grant(p, 2);

        ResourceTransaction[] transactions = new ResourceTransactionsStrategy().getDefault(p);

        ResourceTransaction[] expectedTransactions = new ResourceTransaction[] {
                new ResourceTransaction(ResourcePlacement.COMPONENT, ResourcePlacement.REVOKED_BUFFER, 0, 2, 2, 1),
                new ResourceTransaction(ResourcePlacement.COMPONENT, ResourcePlacement.REVOKED_BUFFER, 0, 4, 1, 0),
                new ResourceTransaction(ResourcePlacement.COMPONENT, ResourcePlacement.REVOKED_BUFFER, 0, 4, 4, 0),
                new ResourceTransaction(ResourcePlacement.COMPONENT, ResourcePlacement.REVOKED_BUFFER, 0, 3, 1, 0),
                new ResourceTransaction(ResourcePlacement.COMPONENT, ResourcePlacement.REVOKED_BUFFER, 0, 3, 1, 1),
                new ResourceTransaction(ResourcePlacement.COMPONENT, ResourcePlacement.REVOKED_BUFFER, 0, 3, 5, 1),
                new ResourceTransaction(ResourcePlacement.COMPONENT, ResourcePlacement.REVOKED_BUFFER, 0, 2, 4, 1),
                new ResourceTransaction(ResourcePlacement.COMPONENT, ResourcePlacement.REVOKED_BUFFER, 0, 2, 4, 0),
                new ResourceTransaction(ResourcePlacement.COMPONENT, ResourcePlacement.REVOKED_BUFFER, 0, 3, 4, 1),
                new ResourceTransaction(ResourcePlacement.COMPONENT, ResourcePlacement.REVOKED_BUFFER, 0, 3, 4, 2),
                new ResourceTransaction(ResourcePlacement.GRANTED_BUFFER, ResourcePlacement.COMPONENT, 0, 2, 4, 0),
                new ResourceTransaction(ResourcePlacement.GRANTED_BUFFER, ResourcePlacement.COMPONENT, 0, 2, 4, 1),
        };

        assertArrayEquals(expectedTransactions, transactions);
    }

    @Test
    void autoRemoveResourcesTransactions_2() {
        Player p = game.getPlayers().getFirst();

        // Aggiunta merci
        ((CargoHold) p.getSpaceship().getTiles()[2][4].getComponent()).addGood(new Good(GoodType.YELLOW), 0);
        ((CargoHold) p.getSpaceship().getTiles()[2][4].getComponent()).addGood(new Good(GoodType.BLUE), 1);
        ((CargoHold) p.getSpaceship().getTiles()[3][4].getComponent()).addGood(new Good(GoodType.BLUE), 0);
        ((CargoHold) p.getSpaceship().getTiles()[3][4].getComponent()).addGood(new Good(GoodType.YELLOW), 1);
        ((CargoHold) p.getSpaceship().getTiles()[3][4].getComponent()).addGood(new Good(GoodType.GREEN), 2);

        // Aggiunta equipaggio
        ((Cabin) p.getSpaceship().getTiles()[2][3].getComponent()).addCrew(new Crew(CrewType.HUMAN), 0);
        ((Cabin) p.getSpaceship().getTiles()[2][3].getComponent()).addCrew(new Crew(CrewType.HUMAN), 1);
        ((Cabin) p.getSpaceship().getTiles()[3][1].getComponent()).addCrew(new Crew(CrewType.HUMAN), 0);
        ((Cabin) p.getSpaceship().getTiles()[3][1].getComponent()).addCrew(new Crew(CrewType.HUMAN), 1);
        ((Cabin) p.getSpaceship().getTiles()[3][5].getComponent()).addCrew(new Crew(CrewType.PURPLE_ALIEN), 1);

        // Aggiunta batterie
        ((BatteryUnit) p.getSpaceship().getTiles()[2][2].getComponent()).addBattery(new Battery(), 0);
        ((BatteryUnit) p.getSpaceship().getTiles()[2][2].getComponent()).addBattery(new Battery(), 1);
        ((BatteryUnit) p.getSpaceship().getTiles()[4][1].getComponent()).addBattery(new Battery(), 0);
        ((BatteryUnit) p.getSpaceship().getTiles()[4][1].getComponent()).addBattery(new Battery(), 1);
        ((BatteryUnit) p.getSpaceship().getTiles()[4][4].getComponent()).addBattery(new Battery(), 0);
        ((BatteryUnit) p.getSpaceship().getTiles()[4][4].getComponent()).addBattery(new Battery(), 1);

        Battery b = new Battery();
        b.revoke(p, 3);

        Crew c = new Crew(CrewType.ANY);
        c.revoke(p, 4);

        Good g = new Good(GoodType.RED);
        g.revoke(p, 8);

        ResourceTransaction[] transactions = new ResourceTransactionsStrategy().getDefault(p);

        ResourceTransaction[] expectedTransactions = new ResourceTransaction[] {
                new ResourceTransaction(ResourcePlacement.COMPONENT, ResourcePlacement.REVOKED_BUFFER, 0, 2, 2, 0),
                new ResourceTransaction(ResourcePlacement.COMPONENT, ResourcePlacement.REVOKED_BUFFER, 0, 2, 2, 1),
                new ResourceTransaction(ResourcePlacement.COMPONENT, ResourcePlacement.REVOKED_BUFFER, 0, 4, 1, 0),
                new ResourceTransaction(ResourcePlacement.COMPONENT, ResourcePlacement.REVOKED_BUFFER, 0, 2, 3, 0),
                new ResourceTransaction(ResourcePlacement.COMPONENT, ResourcePlacement.REVOKED_BUFFER, 0, 2, 3, 1),
                new ResourceTransaction(ResourcePlacement.COMPONENT, ResourcePlacement.REVOKED_BUFFER, 0, 3, 1, 0),
                new ResourceTransaction(ResourcePlacement.COMPONENT, ResourcePlacement.REVOKED_BUFFER, 0, 3, 1, 1),
                new ResourceTransaction(ResourcePlacement.COMPONENT, ResourcePlacement.REVOKED_BUFFER, 0, 2, 4, 0),
                new ResourceTransaction(ResourcePlacement.COMPONENT, ResourcePlacement.REVOKED_BUFFER, 0, 3, 4, 1),
                new ResourceTransaction(ResourcePlacement.COMPONENT, ResourcePlacement.REVOKED_BUFFER, 0, 3, 4, 2),
                new ResourceTransaction(ResourcePlacement.COMPONENT, ResourcePlacement.REVOKED_BUFFER, 0, 2, 4, 1),
                new ResourceTransaction(ResourcePlacement.COMPONENT, ResourcePlacement.REVOKED_BUFFER, 0, 3, 4, 0),
                new ResourceTransaction(ResourcePlacement.COMPONENT, ResourcePlacement.REVOKED_BUFFER, 0, 4, 1, 1),
                new ResourceTransaction(ResourcePlacement.COMPONENT, ResourcePlacement.REVOKED_BUFFER, 0, 4, 4, 0),
                new ResourceTransaction(ResourcePlacement.COMPONENT, ResourcePlacement.REVOKED_BUFFER, 0, 4, 4, 1),
        };

        assertArrayEquals(expectedTransactions, transactions);
    }

    @Test
    void autoRemoveResourcesTransactions_3() {
        Player p = game.getPlayers().getFirst();

        // Aggiunta merci
        ((CargoHold) p.getSpaceship().getTiles()[3][4].getComponent()).addGood(new Good(GoodType.BLUE), 0);
        ((CargoHold) p.getSpaceship().getTiles()[3][4].getComponent()).addGood(new Good(GoodType.GREEN), 1);
        ((CargoHold) p.getSpaceship().getTiles()[3][4].getComponent()).addGood(new Good(GoodType.GREEN), 2);

        // Aggiunta equipaggio
        ((Cabin) p.getSpaceship().getTiles()[3][1].getComponent()).addCrew(new Crew(CrewType.HUMAN), 0);
        ((Cabin) p.getSpaceship().getTiles()[3][1].getComponent()).addCrew(new Crew(CrewType.HUMAN), 1);
        ((Cabin) p.getSpaceship().getTiles()[3][5].getComponent()).addCrew(new Crew(CrewType.PURPLE_ALIEN), 1);

        // Aggiunta batterie
        ((BatteryUnit) p.getSpaceship().getTiles()[2][2].getComponent()).addBattery(new Battery(), 1);
        ((BatteryUnit) p.getSpaceship().getTiles()[4][1].getComponent()).addBattery(new Battery(), 0);
        ((BatteryUnit) p.getSpaceship().getTiles()[4][4].getComponent()).addBattery(new Battery(), 0);
        ((BatteryUnit) p.getSpaceship().getTiles()[4][4].getComponent()).addBattery(new Battery(), 1);

        Battery b = new Battery();
        b.revoke(p, 3);

        Crew c = new Crew(CrewType.ANY);
        c.revoke(p, 3);

        Good g = new Good(GoodType.RED);
        g.grant(p, 2);
        g.revoke(p, 4);

        g = new Good(GoodType.YELLOW);
        g.grant(p, 1);

        ResourceTransaction[] transactions = new ResourceTransactionsStrategy().getDefault(p);

        ResourceTransaction[] expectedTransactions = new ResourceTransaction[] {
                new ResourceTransaction(ResourcePlacement.GRANTED_BUFFER, ResourcePlacement.COMPONENT, 0, 2, 4, 0),
                new ResourceTransaction(ResourcePlacement.GRANTED_BUFFER, ResourcePlacement.COMPONENT, 0, 2, 4, 1),
                new ResourceTransaction(ResourcePlacement.COMPONENT, ResourcePlacement.REVOKED_BUFFER, 0, 2, 2, 1),
                new ResourceTransaction(ResourcePlacement.COMPONENT, ResourcePlacement.REVOKED_BUFFER, 0, 4, 1, 0),
                new ResourceTransaction(ResourcePlacement.COMPONENT, ResourcePlacement.REVOKED_BUFFER, 0, 4, 4, 0),
                new ResourceTransaction(ResourcePlacement.COMPONENT, ResourcePlacement.REVOKED_BUFFER, 0, 3, 1, 0),
                new ResourceTransaction(ResourcePlacement.COMPONENT, ResourcePlacement.REVOKED_BUFFER, 0, 3, 1, 1),
                new ResourceTransaction(ResourcePlacement.COMPONENT, ResourcePlacement.REVOKED_BUFFER, 0, 3, 5, 1),
                new ResourceTransaction(ResourcePlacement.COMPONENT, ResourcePlacement.REVOKED_BUFFER, 0, 3, 4, 1),
                new ResourceTransaction(ResourcePlacement.COMPONENT, ResourcePlacement.REVOKED_BUFFER, 0, 3, 4, 2),
                new ResourceTransaction(ResourcePlacement.COMPONENT, ResourcePlacement.REVOKED_BUFFER, 0, 3, 4, 0),
                new ResourceTransaction(ResourcePlacement.COMPONENT, ResourcePlacement.REVOKED_BUFFER, 0, 4, 4, 1),
                new ResourceTransaction(ResourcePlacement.GRANTED_BUFFER, ResourcePlacement.COMPONENT, 0, 3, 4, 0),
        };

        assertArrayEquals(expectedTransactions, transactions);
    }
}