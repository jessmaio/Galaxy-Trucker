package it.polimi.ingsw.psp52.controller.server;

import it.polimi.ingsw.psp52.controller.MessageDispatcher;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.cards.Card;
import it.polimi.ingsw.psp52.view.server.VirtualView;

import java.util.Collections;
import java.util.List;

public class GameController {
    // General handlers valid for all players
    private final MessageDispatcher beforeStartDispatcher = new MessageDispatcher();

    private final Game game;

    public GameController(GameLevel level) {
        this(new Game(level));
    }

    public GameController(Game game) {
        this.game = game;
        game.bindController(this);

        beforeStartDispatcher.registerHandler(GamePhase.BEFORE_START.name() + "/exit", this::exitGame);

        if (!this.game.getActivePlayers().isEmpty()) {
            this.game.getActivePlayers().getFirst()
                    .getUser().getVirtualView()
                    .getDispatcher().registerHandler(GamePhase.BEFORE_START.name() + "/start", this::startGame);
        }
    }

    public MessageDispatcher getDispatcher() {
        return beforeStartDispatcher;
    }

    public Game getGame() {
        return game;
    }

    private synchronized Game startGame(VirtualView virtualView, Object body) {
        if (game.getPhase() == GamePhase.BEFORE_START &&
                game.getPlayers().size() > 1 &&
                game.getActivePlayers().getFirst().getUser().equals(virtualView.getUser())) {
            nextGamePhase();
            return game;
        }
        return null;
    }

    private synchronized Object exitGame(VirtualView virtualView, Object body) {
        if (game.getPhase() == GamePhase.BEFORE_START && game.getActivePlayers().stream()
                .anyMatch(p -> p.getUser().equals(virtualView.getUser()))) {
            Player player = game.getActivePlayers().stream().filter((p) -> p.getUser().equals(virtualView.getUser())).findFirst().orElse(null);
            if (player != null) {
                game.removePlayer(player);
                virtualView.getUser().setPlayer(null);
                virtualView.getDispatcher().clearAll();
                virtualView.getDispatcher().registerAllHandlers(HomeController.getInstance().getDispatcher());

                // If leader exits, lobby control passes to next player
                if (!game.getActivePlayers().isEmpty()) {
                    game.getActivePlayers().getFirst()
                            .getUser().getVirtualView()
                            .getDispatcher().registerHandler(GamePhase.BEFORE_START.name() + "/start", this::startGame);
                }
            }
        }
        return null;
    }

    private boolean placeRocket(VirtualView virtualView, Object body) {
        for (int i = 0; i < game.getBoard().getStartPositions().length; i++) {
            if (game.placeRocket(virtualView.getUser().getPlayer(), game.getBoard().getStartPositions()[i])) {
                virtualView.getUser().getPlayer().setFinishedBuilding(true);
                if (game.getActivePlayers().stream().allMatch(Player::hasFinishedBuilding)) {
                    nextGamePhase();
                }
                virtualView.getDispatcher().clear(game.getPhase().name() + "/components");
                virtualView.getDispatcher().clear(game.getPhase().name() + "/board");
                return true;
            }
        }
        return false;
    }

    public boolean chooseSpaceship(VirtualView virtualView, Object body) {
        Integer index;
        try {
            index = (Integer) body;
        }
        catch (ClassCastException e) {
            return false;
        }
        Player player = virtualView.getUser().getPlayer();
        List<Spaceship> spaceshipPieces = player.getSpaceship().getSpaceshipPieces(player, game.getPhase() != GamePhase.SHIP_FIX);
        if (index < 0 || index >= spaceshipPieces.size()) {
            return false;
        }
        player.setSpaceship(spaceshipPieces.get(index));
        player.getSpaceship().checkIntegrity();
        return true;
    }

    private boolean discoverCard(VirtualView virtualView, Object body) {
        if (game.getPhase() == GamePhase.ADVENTURE_IDLE &&
                virtualView.getUser().equals(game.getActivePlayers().getFirst().getUser())) {
            Card card = game.getPiles().getFirst().draw();
            if (card != null) {
                game.setDiscoveredCard(card);
            }
            nextGamePhase();
            return card != null;
        }
        return false;
    }

    public void nextGamePhase() {
        switch (game.getPhase()) {
            case BEFORE_START -> {
                game.setPhase(GamePhase.SHIP_BUILD);
                game.startBuilding();
            }
            case SHIP_BUILD -> {
                game.setPhase(GamePhase.SHIP_FIX);
                for (Player player : game.getActivePlayers()) {
                    player.setFinishedBuilding(true);
                    player.getDiscardPile().add(player.getHand());
                    player.setHand(null);
                    for (int i = 0; i < player.getReservedComponents().length; i++) {
                        if (player.getReservedComponents()[i] != null) {
                            player.getDiscardPile().add(player.getReservedComponents()[i]);
                            player.getReservedComponents()[i] = null;
                        }
                    }
                    // Remove rocket from board if player placed it
                    if (player.getPosition() != -1 &&
                            (player.getSpaceship().getSpaceshipPieces(player, false).size() > 1 ||
                            !player.getSpaceship().checkIntegrity())) {
                        game.getBoard().getPath()[player.getPosition()].setOccupied(false);
                        player.setPosition(-1);
                        player.setFinishedBuilding(false);
                    }
                    // TODO: push players that don't have to fix the ship forward
                }
            }
            case SHIP_FIX -> {
                game.setPhase(GamePhase.ADVENTURE_IDLE);
                game.startAdventure();
            }
            case ADVENTURE_IDLE -> {
                game.setPhase(GamePhase.CARD_DISCOVERED);
                Card card = game.getDiscoveredCard();
                if (card != null) {
                    card.discover(game);
                }
                game.resetTurn();
            }
            case CARD_DISCOVERED -> {
                game.setDiscoveredCard(null);
                game.getPlayers().sort((player1, player2) -> {
                    int compareResult = Integer.compare(player2.getLap(), player1.getLap());
                    if (compareResult == 0) {
                        compareResult = Integer.compare(player2.getPosition(), player1.getPosition());
                    }
                    return compareResult;
                });
                game.getActivePlayers().clear();
                game.getActivePlayers().addAll(game.getPlayers());
                if (game.getPiles().getFirst().getCards().isEmpty()) {
                    game.setPhase(GamePhase.END_OF_GAME);
                    game.endOfGame();
                }
                else {
                    game.setPhase(GamePhase.ADVENTURE_IDLE);
                }
            }
        }
        setPhaseHandlers();
    }

    private void setPhaseHandlers() {
        for (Player player : game.getPlayers()) {
            VirtualView view = player.getUser().getVirtualView();
            view.getDispatcher().clearAll();
        }

        switch (game.getPhase()) {
            case SHIP_BUILD -> {
                for (Player player : game.getPlayers()) {
                    VirtualView view = player.getUser().getVirtualView();
                    view.getDispatcher().registerHandler(game.getPhase().name() + "/piles/look",
                            (virtualView, body) -> {
                                Integer index;
                                try {
                                    index = (Integer) body;
                                }
                                catch (ClassCastException e) {
                                    return null;
                                }
                                if (index > 0 && index < game.getPiles().size()) {
                                    return game.getPiles().get(index).getCards();
                                }
                                return null;
                            });

                    view.getDispatcher().registerHandler(game.getPhase().name() + "/components/take",
                            (virtualView, body) -> {
                                Integer index;
                                try {
                                    index = (Integer) body;
                                }
                                catch (ClassCastException e) {
                                    return false;
                                }
                                return game.takeComponent(virtualView.getUser().getPlayer(), index);
                            });
                    view.getDispatcher().registerHandler(game.getPhase().name() + "/components/return",
                            (virtualView, body) -> game.returnComponent(virtualView.getUser().getPlayer()));
                    view.getDispatcher().registerHandler(game.getPhase().name() + "/components/reserve",
                            (virtualView, body) -> virtualView.getUser().getPlayer().reserveComponent());
                    view.getDispatcher().registerHandler(game.getPhase().name() + "/components/de-reserve",
                            (virtualView, body) -> {
                                Integer index;
                                try {
                                    index = (Integer) body;
                                }
                                catch (ClassCastException e) {
                                    return false;
                                }
                                return virtualView.getUser().getPlayer().takeReservedComponent(index);
                            });
                    view.getDispatcher().registerHandler(game.getPhase().name() + "/components/rotate",
                            (virtualView, body) -> {
                                Direction direction;
                                try {
                                    direction = (Direction) body;
                                }
                                catch (ClassCastException e) {
                                    return null;
                                }
                                if (virtualView.getUser().getPlayer().getHand() != null) {
                                    virtualView.getUser().getPlayer().getHand().rotate(direction);
                                    return true;
                                }
                                return false;
                            });
                    view.getDispatcher().registerHandler(game.getPhase().name() + "/components/place",
                            (virtualView, body) -> {
                                Integer[] position;
                                try {
                                    position = (Integer[]) body;
                                }
                                catch (ClassCastException e) {
                                    return false;
                                }
                                if (position != null && position.length == 2) {
                                    return virtualView.getUser().getPlayer().addComponent(position[0], position[1]);
                                }
                                return false;
                            });

                    view.getDispatcher().registerHandler(game.getPhase().name() + "/board/place-rocket", this::placeRocket);
                    if (game.getBoard().getHourglassSlots() != null && game.getBoard().getHourglassSlots().length > 0) {
                        view.getDispatcher().registerHandler(game.getPhase().name() + "/hourglass/rotate",
                                (virtualView, body) -> null); // TODO: implement the hourglass
                    }
                }
            }
            case SHIP_FIX -> {
                for (Player player : game.getPlayers()) {
                    VirtualView view = player.getUser().getVirtualView();
                    view.getDispatcher().registerHandler(game.getPhase().name() + "/components/discard",
                            (virtualView, body) -> {
                                Integer[] position;
                                try {
                                    position = (Integer[]) body;
                                }
                                catch (ClassCastException e) {
                                    return false;
                                }
                                if (position != null && position.length == 2) {
                                    if (virtualView.getUser().getPlayer().discardComponent(position[0], position[1])) {
                                        virtualView.getUser().getPlayer().getSpaceship().checkIntegrity();
                                        return true;
                                    }
                                }
                                return false;
                            });

                    // Move to checkIntegrity
                    view.getDispatcher().registerHandler(game.getPhase().name() + "/board/place-rocket", this::placeRocket);
                }
            }
            case ADVENTURE_IDLE -> {
                for (Player player : game.getPlayers()) {
                    VirtualView view = player.getUser().getVirtualView();
                    view.getDispatcher().registerHandler(game.getPhase().name() + "/abandon",
                            (virtualView, body) -> {
                                if (!virtualView.getUser().getPlayer().hasAbandoned()) {
                                    virtualView.getUser().getPlayer().abandonTrip();
                                    game.getActivePlayers().remove(virtualView.getUser().getPlayer());
                                    game.getAbandonedPlayers().add(virtualView.getUser().getPlayer());
                                    if (!game.getActivePlayers().isEmpty()) {
                                        game.getActivePlayers().getFirst()
                                                .getUser().getVirtualView()
                                                .getDispatcher().registerHandler(game.getPhase().name() + "/discover-card", this::discoverCard);
                                    }
                                    return true;
                                }
                                return false;
                            });
                }
                if (!game.getActivePlayers().isEmpty()) {
                    game.getActivePlayers().getFirst()
                            .getUser().getVirtualView()
                            .getDispatcher().registerHandler(game.getPhase().name() + "/discover-card", this::discoverCard);
                }
            }
            default -> {

            }
        }
    }
}
