package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.controller.server.PlayerController;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.components.*;
import it.polimi.ingsw.psp52.model.resources.Crew;
import it.polimi.ingsw.psp52.model.resources.CrewType;
import it.polimi.ingsw.psp52.model.resources.Good;
import it.polimi.ingsw.psp52.model.resources.GoodType;
import it.polimi.ingsw.psp52.model.cards.IncomingFire;
import it.polimi.ingsw.psp52.model.cards.IncomingFireType;
import it.polimi.ingsw.psp52.model.Direction;



import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CombatZoneCardTest {
    Game game;
    CombatZoneCard combatZoneCard;
    List<IncomingFire> incomingFire1 = new ArrayList<>();
    List<IncomingFire> incomingFire2 = new ArrayList<>();
    EnumMap<Direction, Float> firepower;
    EnumMap<Direction, Connector> connectors;

    @BeforeEach
    void setUp() {
        //creazione board
        BoardPosition[] path = new BoardPosition[18];
        for (int i = 0; i < 18; i++) {
            path[i] = new BoardPosition(i, 1, 0);
        }
        int[] startPositions = {6, 4, 3, 2};
        int[] finishOrderReward = {4, 3, 2, 1};

        Board board = new Board(path, startPositions, new BoardPosition[0], finishOrderReward, 2, 1, -1, "boardIcon");

        //creazione players
        List<Player> players = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            players.add(new Player(new User(i, "user", "pswUser"), PlayerColor.RED));
            players.get(i).bindController(new PlayerController(players.get(i)));
            Tile[][] tiles = createSpaceshipTiles();
            players.get(i).setSpaceship(new Spaceship(4, 5, tiles, "icon"));
        }

        //creazione game
        this.game = new Game(GameLevel.FIRST_FLIGHT, players, new Component[0], new ArrayList<>(), new ArrayList<>(), board);

        //set delle caselle occupate
        for (int i = 0; i < players.size(); i++) {
            players.get(i).setPosition(startPositions[i]);
            game.getBoard().getPath()[startPositions[i]].setOccupied(true);
        }

        //creazioni connettori per components
        connectors = new EnumMap<>(Direction.class);
        for (Direction direction : Direction.values()) {
            connectors.put(direction, new Connector(ConnectorType.UNIVERSAL));
        }

        firepower = new EnumMap<>(Direction.class);
        firepower.put(Direction.UP, 1.0f);
        firepower.put(Direction.DOWN, 0.5f);
        firepower.put(Direction.LEFT, 0.5f);
        firepower.put(Direction.RIGHT, 0.5f);

        //inizzializzazione cabine
        Cabin centralCabin1 = new Cabin("iconCentralCabin", connectors, "Central", 2);
        game.getActivePlayers().getFirst().getSpaceship().getTiles()[3][3].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), centralCabin1, true);
        Cabin cabin1 = new Cabin("iconCabin", connectors, "Normal", 2);
        game.getActivePlayers().getFirst().getSpaceship().getTiles()[3][2].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), cabin1, true);
        Cabin cabin2 = new Cabin("iconCabin", connectors, "Normal", 2);
        game.getActivePlayers().getFirst().getSpaceship().getTiles()[3][4].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), cabin2, true);

        Cabin centralCabin2 = new Cabin("iconCentralCabin", connectors, "Central", 2);
        game.getActivePlayers().get(1).getSpaceship().getTiles()[3][3].addComponent(game.getActivePlayers().get(1).getSpaceship().getTiles(), centralCabin2, true);
        Cabin cabin3 = new Cabin("iconCabin", connectors, "Normal", 2);
        game.getActivePlayers().get(1).getSpaceship().getTiles()[3][1].addComponent(game.getActivePlayers().get(1).getSpaceship().getTiles(), cabin3, true);
        Cabin cabin4 = new Cabin("iconCabin", connectors, "Normal", 2);
        game.getActivePlayers().get(1).getSpaceship().getTiles()[3][4].addComponent(game.getActivePlayers().get(1).getSpaceship().getTiles(), cabin4, true);
        Cabin cabin5 = new Cabin("iconCabin", connectors, "Normal", 2);
        game.getActivePlayers().get(1).getSpaceship().getTiles()[3][5].addComponent(game.getActivePlayers().get(1).getSpaceship().getTiles(), cabin5, true);
        Cabin cabin6 = new Cabin("iconCabin", connectors, "Normal", 2);
        game.getActivePlayers().get(1).getSpaceship().getTiles()[3][2].addComponent(game.getActivePlayers().get(1).getSpaceship().getTiles(), cabin6, true);

        //inizzializzazione equipaggio sulla nave (player 1 ha più equipaggio)
        centralCabin1.addCrew(new Crew(CrewType.HUMAN, 1));
        centralCabin1.addCrew(new Crew(CrewType.HUMAN, 1));
        cabin1.addCrew(new Crew(CrewType.HUMAN, 1));
        cabin1.addCrew(new Crew(CrewType.HUMAN, 1));
        cabin2.addCrew(new Crew(CrewType.HUMAN, 1));
        cabin2.addCrew(new Crew(CrewType.HUMAN, 1));

        centralCabin2.addCrew(new Crew(CrewType.HUMAN, 1));
        centralCabin2.addCrew(new Crew(CrewType.HUMAN, 1));
        cabin3.addCrew(new Crew(CrewType.HUMAN, 1));
        cabin3.addCrew(new Crew(CrewType.HUMAN, 1));
        cabin4.addCrew(new Crew(CrewType.HUMAN, 1));
        cabin4.addCrew(new Crew(CrewType.HUMAN, 1));
        cabin5.addCrew(new Crew(CrewType.HUMAN, 1));
        cabin5.addCrew(new Crew(CrewType.HUMAN, 1));
        cabin6.addCrew(new Crew(CrewType.HUMAN, 1));
        cabin6.addCrew(new Crew(CrewType.HUMAN, 1));

        incomingFire1.add(new IncomingFire(IncomingFireType.CANNON_LIGHT, Direction.DOWN));
        incomingFire1.add(new IncomingFire(IncomingFireType.CANNON_HEAVY, Direction.DOWN));
        incomingFire1.getFirst().setFile(2);
        incomingFire1.get(1).setFile(3);

        incomingFire2.add(new IncomingFire(IncomingFireType.CANNON_LIGHT, Direction.UP));
        incomingFire2.add(new IncomingFire(IncomingFireType.CANNON_LIGHT, Direction.LEFT));
        incomingFire2.add(new IncomingFire(IncomingFireType.CANNON_LIGHT, Direction.RIGHT));
        incomingFire2.add(new IncomingFire(IncomingFireType.CANNON_HEAVY, Direction.DOWN));
        incomingFire2.getFirst().setFile(2);
        incomingFire2.get(1).setFile(2);
        incomingFire2.get(2).setFile(3);
        incomingFire2.get(3).setFile(3);

    }


    @Test
    void testCombatZone1() {
        int flightDays = 3;
        int resourceLoss = 2;
        List<IncomingFire> incomingFire = incomingFire1;
        CombatZoneCard combatZoneCardTestOverride = new CombatZoneCard("CombatZone1Icon", GameLevel.FIRST_FLIGHT, flightDays, resourceLoss, incomingFire){

            private Player crewCriterion(List<Player> players) {
                Crew crew = new Crew(CrewType.ANY, 0);
                Player target = null;
                int min = Integer.MAX_VALUE;
                for (Player p : players) {
                    int amount = crew.count(p);
                    if (amount < min) {
                        target = p;
                        min = amount;
                    }
                }
                return target;
            }

            private Player enginePowerCriterion(List<Player> players) {
                int min = Integer.MAX_VALUE;
                Player target = null;
                for (Player p : players) {
                    int enginePower = p.getController().getEngines().stream().mapToInt(e -> e.getEnginePower(p)).sum();
                    if (enginePower > 0) {
                        Crew brownAlien = new Crew(CrewType.BROWN_ALIEN, 2);
                        enginePower += brownAlien.count(p);
                    }
                    if (enginePower < min) {
                        target = p;
                        min = enginePower;
                    }
                }
                return target;
            }

            private Player firepowerCriterion(List<Player> players) {
                float min = Float.MAX_VALUE;
                Player target = null;
                for (Player p : players) {
                    float firepower = (float) p.getController().getCannons().stream().mapToDouble(c -> c.getFirepower(p)).sum();
                    if (firepower > 0) {
                        Crew purpleAlien = new Crew(CrewType.PURPLE_ALIEN, 2);
                        firepower += purpleAlien.count(p);
                    }
                    if (firepower < min) {
                        target = p;
                        min = firepower;
                    }
                }
                return target;
            }

            private void giveFlightDays(Game game, Player p) {
                game.changePosition(p, -flightDays);
            }

            private void revokeCrew(Player p) {
                Crew c = new Crew(CrewType.ANY, 1);
                c.revoke(p, resourceLoss);
            }

            private void revokeGoods(Player p) {
                Good g = new Good(GoodType.BLUE);
                g.revoke(p, resourceLoss);
            }

            private void fireShots(Player p) {
                for (IncomingFire shot : incomingFire) {
                    //int fireLine = p.getController().throwDice();
                    //shot.setFile(fireLine);
                    shot.fire(p);
                }
            }


            @Override
            public void discover(Game game) {
                if (game.getActivePlayers().size() == 1) {
                    return;
                }
                if (getLevel() == GameLevel.FIRST_FLIGHT) { // Volo di prova
                    Player p = crewCriterion(game.getActivePlayers());
                    giveFlightDays(game, p);
                    p = enginePowerCriterion(game.getActivePlayers());
                    revokeCrew(p);
                    p = firepowerCriterion(game.getActivePlayers());
                    fireShots(p);
                }
                else { // Volo di livello II
                    Player p = firepowerCriterion(game.getActivePlayers());
                    giveFlightDays(game, p);
                    p = enginePowerCriterion(game.getActivePlayers());
                    revokeGoods(p);
                    p = crewCriterion(game.getActivePlayers());
                    fireShots(p);
                }
            }
        };

        //inizzializzazione cannoni (player 1 ha più cannoni)
        for(int i = 2; i < 5; i++){
            game.getActivePlayers().getFirst().getSpaceship().getTiles()[2][i].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), new Cannon("iconCannon", connectors, firepower, 0), true);
        }
        for(int i = 1; i < 6; i++){
            game.getActivePlayers().get(1).getSpaceship().getTiles()[2][i].addComponent(game.getActivePlayers().get(1).getSpaceship().getTiles(), new Cannon("iconCannon", connectors, firepower, 0), true);
        }
        //inizzializzazione motori (player 0 ha più motori)
        for(int i = 2; i < 5; i++){
            if(i != 3){
                game.getActivePlayers().get(1).getSpaceship().getTiles()[4][i].addComponent(game.getActivePlayers().get(1).getSpaceship().getTiles(), new Engine("iconEngine", connectors, 1, 0), true);
            }
        }
        for(int i = 1; i < 6; i++){
            if(i != 3){
                game.getActivePlayers().getFirst().getSpaceship().getTiles()[4][i].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), new Engine("iconEngine", connectors, 1, 0), true);
            }
        }
        Component component1 = game.getActivePlayers().getFirst().getSpaceship().getTiles()[4][2].getComponent();
        Component component2 = game.getActivePlayers().getFirst().getSpaceship().getTiles()[3][3].getComponent();
        combatZoneCardTestOverride.discover(game);
        assertAll(
                () -> assertEquals(0, game.getActivePlayers().getFirst().getLap()),
                () -> assertEquals(2, game.getActivePlayers().getFirst().getPosition()),
                () -> assertEquals(0, game.getActivePlayers().getFirst().getRevokedResources().size()),

                () -> assertTrue(game.getActivePlayers().getFirst().getDiscardPile().contains(component1)),
                () -> assertNull(game.getActivePlayers().getFirst().getSpaceship().getTiles()[4][2].getComponent()),
                () -> assertTrue(game.getActivePlayers().getFirst().getDiscardPile().contains(component2)),
                () -> assertNull(game.getActivePlayers().getFirst().getSpaceship().getTiles()[3][3].getComponent()),

                () -> assertEquals(0, game.getActivePlayers().get(1).getLap()),
                () -> assertEquals(4, game.getActivePlayers().get(1).getPosition()),
                () -> assertEquals(2, game.getActivePlayers().get(1).getRevokedResources().size())
        );

    }

    @Test
    void testCombatZone2() {
        int flightDays = 4;
        int resourceLoss = 3;
        List<IncomingFire> incomingFire = incomingFire2;
        combatZoneCard = new CombatZoneCard("CombatZone2Icon", GameLevel.TWO, flightDays, resourceLoss, incomingFire){

            private Player crewCriterion(List<Player> players) {
                Crew crew = new Crew(CrewType.ANY, 0);
                Player target = null;
                int min = Integer.MAX_VALUE;
                for (Player p : players) {
                    int amount = crew.count(p);
                    if (amount < min) {
                        target = p;
                        min = amount;
                    }
                }
                return target;
            }

            private Player enginePowerCriterion(List<Player> players) {
                int min = Integer.MAX_VALUE;
                Player target = null;
                for (Player p : players) {
                    int enginePower = p.getController().getEngines().stream().mapToInt(e -> e.getEnginePower(p)).sum();
                    if (enginePower > 0) {
                        Crew brownAlien = new Crew(CrewType.BROWN_ALIEN, 2);
                        enginePower += brownAlien.count(p);
                    }
                    if (enginePower < min) {
                        target = p;
                        min = enginePower;
                    }
                }
                return target;
            }

            private Player firepowerCriterion(List<Player> players) {
                float min = Float.MAX_VALUE;
                Player target = null;
                for (Player p : players) {
                    float firepower = (float) p.getController().getCannons().stream().mapToDouble(c -> c.getFirepower(p)).sum();
                    if (firepower > 0) {
                        Crew purpleAlien = new Crew(CrewType.PURPLE_ALIEN, 2);
                        firepower += purpleAlien.count(p);
                    }
                    if (firepower < min) {
                        target = p;
                        min = firepower;
                    }
                }
                return target;
            }

            private void giveFlightDays(Game game, Player p) {
                game.changePosition(p, -flightDays);
            }

            private void revokeCrew(Player p) {
                Crew c = new Crew(CrewType.ANY, 1);
                c.revoke(p, resourceLoss);
            }

            private void revokeGoods(Player p) {
                Good g = new Good(GoodType.BLUE);
                g.revoke(p, resourceLoss);
            }

            private void fireShots(Player p) {
                for (IncomingFire shot : incomingFire) {
                    //int fireLine = p.getController().throwDice();
                    //shot.setFile(fireLine);
                    shot.fire(p);
                }
            }


            @Override
            public void discover(Game game) {
                if (game.getActivePlayers().size() == 1) {
                    return;
                }
                if (getLevel() == GameLevel.FIRST_FLIGHT) { // Volo di prova
                    Player p = crewCriterion(game.getActivePlayers());
                    giveFlightDays(game, p);
                    p = enginePowerCriterion(game.getActivePlayers());
                    revokeCrew(p);
                    p = firepowerCriterion(game.getActivePlayers());
                    fireShots(p);
                }
                else { // Volo di livello II
                    Player p = firepowerCriterion(game.getActivePlayers());
                    giveFlightDays(game, p);
                    p = enginePowerCriterion(game.getActivePlayers());
                    revokeGoods(p);
                    p = crewCriterion(game.getActivePlayers());
                    fireShots(p);
                }
            }
        };

        //inizzializzazione cannoni (player 1 ha più cannoni)
        for(int i = 2; i < 5; i++){
            game.getActivePlayers().getFirst().getSpaceship().getTiles()[2][i].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), new Cannon("iconCannon", connectors, firepower, 0), true);
        }
        for(int i = 1; i < 6; i++){
            game.getActivePlayers().get(1).getSpaceship().getTiles()[2][i].addComponent(game.getActivePlayers().get(1).getSpaceship().getTiles(), new Cannon("iconCannon", connectors, firepower, 0), true);
        }
        //inizzializzazione motori (player 0 ha più motori)
        for(int i = 2; i < 5; i++){
            if(i != 3){
                game.getActivePlayers().get(1).getSpaceship().getTiles()[4][i].addComponent(game.getActivePlayers().get(1).getSpaceship().getTiles(), new Engine("iconEngine", connectors, 1, 0), true);
            }
        }
        for(int i = 1; i < 6; i++){
            if(i != 3){
                game.getActivePlayers().getFirst().getSpaceship().getTiles()[4][i].addComponent(game.getActivePlayers().getFirst().getSpaceship().getTiles(), new Engine("iconEngine", connectors, 1, 0), true);
            }
        }

        CargoHold cargoHold;
        for(int i = 2; i < 5; i++){
            cargoHold = new CargoHold("iconCargoHold", connectors, "Special", 3);
            game.getActivePlayers().get(1).getSpaceship().getTiles()[1][i].addComponent(game.getActivePlayers().get(1).getSpaceship().getTiles(), cargoHold, true);
            for(int j = 0; j < 3; j++){
                cargoHold.addGood(new Good(GoodType.RED));
            }
        }

        Component component1 = game.getActivePlayers().getFirst().getSpaceship().getTiles()[2][2].getComponent();
        Component component2 = game.getActivePlayers().getFirst().getSpaceship().getTiles()[2][3].getComponent();
        Component component3 = game.getActivePlayers().getFirst().getSpaceship().getTiles()[3][3].getComponent();
        Component component4 = game.getActivePlayers().getFirst().getSpaceship().getTiles()[3][4].getComponent();
        combatZoneCard.discover(game);
        assertAll(
                () -> assertEquals(0, game.getActivePlayers().getFirst().getLap()),
                () -> assertEquals(1, game.getActivePlayers().getFirst().getPosition()),
                () -> assertEquals(0, game.getActivePlayers().getFirst().getRevokedResources().size()),

                () -> assertTrue(game.getActivePlayers().getFirst().getDiscardPile().contains(component1)),
                () -> assertNull(game.getActivePlayers().getFirst().getSpaceship().getTiles()[1][2].getComponent()),
                () -> assertTrue(game.getActivePlayers().getFirst().getDiscardPile().contains(component2)),
                () -> assertNull(game.getActivePlayers().getFirst().getSpaceship().getTiles()[2][3].getComponent()),
                () -> assertTrue(game.getActivePlayers().getFirst().getDiscardPile().contains(component3)),
                () -> assertNull(game.getActivePlayers().getFirst().getSpaceship().getTiles()[3][3].getComponent()),
                () -> assertTrue(game.getActivePlayers().getFirst().getDiscardPile().contains(component4)),
                () -> assertNull(game.getActivePlayers().getFirst().getSpaceship().getTiles()[3][4].getComponent()),

                () -> assertEquals(0, game.getActivePlayers().get(1).getLap()),
                () -> assertEquals(4, game.getActivePlayers().get(1).getPosition()),
                () -> assertEquals(3, game.getActivePlayers().get(1).getRevokedResources().size())
        );
    }


    @Test
    void testCopy() {
        CombatZoneCard original = new CombatZoneCard("combatIcon.png", GameLevel.FIRST_FLIGHT, 3, 2, incomingFire1);
        CombatZoneCard copy = (CombatZoneCard) original.copy();

        assertNotSame(original, copy);
        assertEquals(original.getName(), copy.getName());
        assertEquals(original.getIcon(), copy.getIcon());
        assertEquals(original.getGameLevel(), copy.getGameLevel());
        assertEquals(original.getFlightDays(), copy.getFlightDays());
        assertEquals(original.getResourceLost(), copy.getResourceLost());

        List<IncomingFire> originalFires = original.getIncomingFire();
        List<IncomingFire> copiedFires = copy.getIncomingFire();

        assertNotSame(originalFires, copiedFires);
        assertEquals(originalFires.size(), copiedFires.size());

        for (int i = 0; i < originalFires.size(); i++) {
            IncomingFire of = originalFires.get(i);
            IncomingFire cf = copiedFires.get(i);

            assertNotSame(of, cf);
            assertEquals(of.getDirection(), cf.getDirection());
            assertEquals(of.getFile(), cf.getFile());
            assertEquals(of.getIncomingFireType(), cf.getIncomingFireType());
        }
    }

    @Test
    void testCrewCriterion() throws Exception {
        CombatZoneCard card = new CombatZoneCard("testIcon", GameLevel.FIRST_FLIGHT, 3, 2, incomingFire1);

        // Ottieni il metodo privato crewCriterion(List<Player>)
        var method = CombatZoneCard.class.getDeclaredMethod("crewCriterion", List.class);
        method.setAccessible(true); // Rendi accessibile il metodo privato

        // con invoke richiama il metodo crewCriterion
        Player selected = (Player) method.invoke(card, game.getPlayers());

        // Player 0 ha meno crew nel setup quindi deve essere quello selezionato
        assertEquals(game.getPlayers().getFirst(), selected);
    }

    @Test
    void testEnginePowerCriterion() throws Exception {
        CombatZoneCard card = new CombatZoneCard("testIcon", GameLevel.FIRST_FLIGHT, 3, 2, incomingFire1);

        //Inizializzazione motori (player 0 ha più motori)
        for(int i = 2; i < 5; i++){
            if(i != 3){
                game.getPlayers().get(1).getSpaceship().getTiles()[4][i].addComponent(game.getPlayers().get(1).getSpaceship().getTiles(), new Engine("iconEngine", connectors, 1, 0), true);
            }
        }
        for(int i = 1; i < 6; i++){
            if(i != 3){
                game.getPlayers().getFirst().getSpaceship().getTiles()[4][i].addComponent(game.getPlayers().getFirst().getSpaceship().getTiles(), new Engine("iconEngine", connectors, 1, 0), true);
            }
        }

        var method = CombatZoneCard.class.getDeclaredMethod("enginePowerCriterion", List.class);
        method.setAccessible(true);

        Player selected = (Player) method.invoke(card, game.getPlayers());

        assertEquals(game.getPlayers().get(1), selected);
    }

    @Test
    void firePowerCriterion() throws Exception{
        CombatZoneCard card = new CombatZoneCard("testIcon", GameLevel.FIRST_FLIGHT, 3, 2, incomingFire1);

        //Inizializzazione cannoni (player 1 ha più cannoni)
        for(int i = 2; i < 5; i++){
            game.getPlayers().getFirst().getSpaceship().getTiles()[2][i].addComponent(game.getPlayers().getFirst().getSpaceship().getTiles(), new Cannon("iconCannon", connectors, firepower, 0), true);
        }
        for(int i = 1; i < 6; i++){
            game.getPlayers().get(1).getSpaceship().getTiles()[2][i].addComponent(game.getPlayers().get(1).getSpaceship().getTiles(), new Cannon("iconCannon", connectors, firepower, 0), true);
        }

        var method = CombatZoneCard.class.getDeclaredMethod("firepowerCriterion", List.class);
        method.setAccessible(true);

        Player selected = (Player) method.invoke(card, game.getPlayers());

        assertEquals(game.getPlayers().get(0), selected);

    }


    @Test
    void testGiveFlightDays() throws Exception {
        int flightDays = 3;


        CombatZoneCard card = new CombatZoneCard("icon", GameLevel.FIRST_FLIGHT, flightDays, 0, incomingFire1);
        Player player = game.getPlayers().getFirst();

        // Imposta posizione iniziale
        player.setPosition(10);

        // Chiama metodo privato
        var method = CombatZoneCard.class.getDeclaredMethod("giveFlightDays", Game.class, Player.class);
        method.setAccessible(true);
        method.invoke(card, game, player);

        // Verifica che sia arretrato correttamente
        assertEquals(7, player.getPosition());
    }

    @Test
    void revokeCrew() throws Exception {
        int resourceLoss = 100;
        CombatZoneCard card = new CombatZoneCard("icon", GameLevel.FIRST_FLIGHT, 0, resourceLoss, incomingFire1);
        Player player = game.getPlayers().getFirst();

        // Chiama metodo privato
        var method = CombatZoneCard.class.getDeclaredMethod("revokeCrew", Player.class);
        method.setAccessible(true);
        method.invoke(card, player);

        // Verifica che il player abbia abbandonato il viaggio
        assertTrue(player.hasAbandoned());
    }

    //TODO : test revokeGoods e test revokeCrew quando il controller sarà implementato

   /* @Test
    void testFireShots() {
        Player player = game.getPlayers().getFirst();
        Tile[][] tiles = player.getSpaceship().getTiles();

        // Aggiunta cabine su celle libere
        Cabin cabin1 = new Cabin("iconCabin", connectors, "Normal", 2);
        Cabin cabin2 = new Cabin("iconCabin", connectors, "Normal", 2);

        assertTrue(tiles[3][5].addComponent(tiles, cabin1, true));
        assertTrue(tiles[3][1].addComponent(tiles, cabin2, true));

        // Colpi sui file 5 e 1
        IncomingFire fire1 = new IncomingFire(IncomingFireType.CANNON_LIGHT, Direction.DOWN);
        fire1.setFile(5);
        IncomingFire fire2 = new IncomingFire(IncomingFireType.CANNON_HEAVY, Direction.DOWN);
        fire2.setFile(1);

        // Verifica che le cabine siano presenti
        assertNotNull(tiles[3][5].getComponent());
        assertNotNull(tiles[3][1].getComponent());

        // Esecuzione dei colpi
        fire1.fire(player);
        fire2.fire(player);

        // Verifica che siano state distrutte
        assertNull(tiles[3][5].getComponent());
        assertNull(tiles[3][1].getComponent());
    }*/
    // inutile




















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