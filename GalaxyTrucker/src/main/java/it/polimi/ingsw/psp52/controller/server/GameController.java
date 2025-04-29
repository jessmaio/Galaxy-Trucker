package it.polimi.ingsw.psp52.controller.server;

import it.polimi.ingsw.psp52.controller.MessageDispatcher;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.cards.Card;
import it.polimi.ingsw.psp52.view.messages.MessageMode;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import it.polimi.ingsw.psp52.view.messages.dto.ComponentChoice;
import it.polimi.ingsw.psp52.view.server.VirtualView;
import it.polimi.ingsw.psp52.view.messages.Message;

import java.util.List;

public class GameController {
    // General handlers valid for all players
    private final MessageDispatcher beforeStartDispatcher = new MessageDispatcher();

    private final Game game;

    public GameController(String gameName, GameLevel level) {
        this(new Game(gameName, level));
    }

    public GameController(Game game) {
        this.game = game;
        game.bindController(this);

        beforeStartDispatcher.registerHandler(GamePhase.BEFORE_START.name() + "/exit", this::exitGame, Void.class, Void.class);

        /*
        if (!this.game.getActivePlayers().isEmpty()) {
            this.game.getActivePlayers().getFirst()
                    .getUser().getVirtualView()
                    .getDispatcher().registerHandler(GamePhase.BEFORE_START.name() + "/start",
                            this::startGame,
                            Void.class,
                            Game.class);
        }
         */
        beforeStartDispatcher.registerHandler(GamePhase.BEFORE_START.name() + "/start", this::startGame, Void.class, Game.class);
    }

    public MessageDispatcher getDispatcher() {
        return beforeStartDispatcher;
    }

    public Game getGame() {
        return game;
    }

    public void notifyUpdate() {
        game.getPlayers().parallelStream().forEach((p) -> {
            p.getUser().getVirtualView().reset();
            p.getUser().getVirtualView().sendMessage(new Message<>(MessageMode.ASYNCHRONOUS, ServerMessageType.GAME_MODEL, "", game));
        });
    }

    private synchronized Message<Game> startGame(VirtualView virtualView, Object body) {
        if (game.getPhase() == GamePhase.BEFORE_START &&
                game.getPlayers().size() > 1 &&
                game.getActivePlayers().getFirst().getUser().equals(virtualView.getUser())) {
            nextGamePhase();
            LobbiesController.getInstance().updateSerial();
            return new Message<>(ServerMessageType.GAME_MODEL, game);
        }
        return new Message<>(ServerMessageType.ERROR, "You can't start the game", null);
    }

    private synchronized Message<Void> exitGame(VirtualView virtualView, Void body) {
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
                            .getDispatcher().registerHandler(GamePhase.BEFORE_START.name() + "/start", this::startGame, Void.class, Game.class);
                }
                LobbiesController.getInstance().updateSerial();
                return new Message<>(ServerMessageType.EXIT_GAME, "Out of game", null);
            }
        }
        return new Message<>(ServerMessageType.ERROR, "Can't exit from game", null);
    }

    private Message<String> placeRocket(VirtualView virtualView, Void body) {
        for (int i = 0; i < game.getBoard().getStartPositions().length; i++) {
            if (game.placeRocket(virtualView.getUser().getPlayer(), game.getBoard().getStartPositions()[i])) {
                virtualView.getUser().getPlayer().setFinishedBuilding(true);
                if (game.getActivePlayers().stream().allMatch(Player::hasFinishedBuilding)) {
                    nextGamePhase();
                }
                virtualView.getDispatcher().clear(game.getPhase().name() + "/components");
                virtualView.getDispatcher().clear(game.getPhase().name() + "/board");
                return new Message<>(ServerMessageType.ACK, null);
            }
        }
        return new Message<>(ServerMessageType.ACK, "false");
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

    private Message<Boolean> discoverCard(VirtualView virtualView, Void body) {
        if (game.getPhase() == GamePhase.ADVENTURE_IDLE &&
                virtualView.getUser().equals(game.getActivePlayers().getFirst().getUser())) {
            Card card = game.getPiles().getFirst().draw();
            if (card != null) {
                game.setDiscoveredCard(card);
            }
            nextGamePhase();
            return new Message<>(ServerMessageType.ACK, card != null);
        }
        return new Message<>(ServerMessageType.ACK, false);
    }

    public void nextGamePhase() {
        switch (game.getPhase()) {
            case BEFORE_START -> {
                game.setPhase(GamePhase.SHIP_BUILD);
                game.startBuilding();
            }
            case SHIP_BUILD -> {
                boolean allPlayersOk = true;
                for (Player player : game.getPlayers()) {
                    player.setFinishedBuilding(true);
                    player.getDiscardPile().add(player.getHand());
                    player.setHand(null);
                    for (int i = 0; i < player.getReservedComponents().length; i++) {
                        if (player.getReservedComponents()[i] != null) {
                            player.getDiscardPile().add(player.getReservedComponents()[i]);
                            player.getReservedComponents()[i] = null;
                        }
                    }

                    if (player.getPosition() != -1 &&
                            (player.getSpaceship().getSpaceshipPieces(player, false).size() > 1 ||
                            !player.getSpaceship().checkIntegrity())) {
                        player.setFinishedBuilding(false);
                        player.setPosition(-1);
                        allPlayersOk = false;
                    }

                    // Remove rockets from board. If player has finished building it will be repositioned
                    game.getBoard().getPath()[player.getPosition()].setOccupied(false);
                }
                sortPlayersByPosition();
                for (Player player : game.getPlayers().stream().filter((p) -> p.getPosition() != -1).toList()) {
                    placeRocket(player.getUser().getVirtualView(), null);
                }
                if (allPlayersOk) {
                    game.setPhase(GamePhase.ADVENTURE_IDLE);
                }
                else {
                    game.setPhase(GamePhase.SHIP_FIX);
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
                sortPlayersByPosition();
                if (game.getPiles().getFirst().getCards().isEmpty()) {
                    game.setPhase(GamePhase.END_OF_GAME);
                    game.endOfGame();
                }
                else {
                    game.setPhase(GamePhase.ADVENTURE_IDLE);
                }
            }
        }
        game.getActivePlayers().clear();
        game.getActivePlayers().addAll(game.getPlayers());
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
                            (virtualView, index) -> {
                                if (index > 0 && index < game.getPiles().size()) {
                                    return new Message<>(ServerMessageType.PILE, game.getPiles().get(index).getCards().toArray(Card[]::new));
                                }
                                return null;
                            }, Integer.class, Card[].class);

                    view.getDispatcher().registerHandler(game.getPhase().name() + "/components/take",
                            (virtualView, index) -> {
                                if (game.takeComponent(virtualView.getUser().getPlayer(), index)) {
                                    return new Message<>(ServerMessageType.ACK, null);
                                }
                                return new Message<>(ServerMessageType.ERROR, "Cannot take component", null);
                            }, Integer.class, String.class);
                    view.getDispatcher().registerHandler(game.getPhase().name() + "/components/return",
                            (virtualView, body) -> {
                                if (game.returnComponent(virtualView.getUser().getPlayer())) {
                                    return new Message<>(ServerMessageType.ACK, null);
                                }
                                return new Message<>(ServerMessageType.ERROR, "Cannot return component", null);
                            }, Void.class, String.class);
                    view.getDispatcher().registerHandler(game.getPhase().name() + "/components/reserve",
                            (virtualView, body) -> {
                                if (virtualView.getUser().getPlayer().reserveComponent()) {
                                    return new Message<>(ServerMessageType.ACK, null);
                                }
                                return new Message<>(ServerMessageType.ERROR, "Cannot reserve component", null);
                            }, Void.class, String.class);
                    view.getDispatcher().registerHandler(game.getPhase().name() + "/components/de-reserve",
                            (virtualView, index) -> {
                                if (virtualView.getUser().getPlayer().takeReservedComponent(index)) {
                                    return new Message<>(ServerMessageType.ACK, null);
                                }
                                return new Message<>(ServerMessageType.ERROR, "Cannot take reserved component", null);
                            }, Integer.class, String.class);
                    view.getDispatcher().registerHandler(game.getPhase().name() + "/components/rotate",
                            (virtualView, direction) -> {
                                if (virtualView.getUser().getPlayer().getHand() != null) {
                                    virtualView.getUser().getPlayer().getHand().rotate(direction);
                                    return new Message<>(ServerMessageType.ACK, null);
                                }
                                return new Message<>(ServerMessageType.ERROR, "Cannot rotate component", null);
                            }, Direction.class, String.class);
                    view.getDispatcher().registerHandler(game.getPhase().name() + "/components/place",
                            (virtualView, position) -> {
                                if (position == null || !virtualView.getUser().getPlayer().addComponent(position.row(), position.col())) {
                                    return new Message<>(ServerMessageType.ERROR, "Cannot place component in that position", null);
                                }
                                game.updateSerial();
                                return new Message<>(ServerMessageType.ACK, null);
                            }, ComponentChoice.class, String.class);

                    view.getDispatcher().registerHandler(game.getPhase().name() + "/board/place-rocket",
                            this::placeRocket,
                            Void.class,
                            String.class);
                    if (game.getBoard().getHourglassSlots() != null && game.getBoard().getHourglassSlots().length > 0) {
                        view.getDispatcher().registerHandler(game.getPhase().name() + "/hourglass/rotate",
                                (virtualView, body) -> null, Void.class, Void.class); // TODO: implement the hourglass
                    }
                }
            }
            case SHIP_FIX -> {
                for (Player player : game.getPlayers()) {
                    VirtualView view = player.getUser().getVirtualView();
                    view.getDispatcher().registerHandler(game.getPhase().name() + "/components/discard",
                            (virtualView, position) -> {
                                if (position != null && position.length == 2) {
                                    if (virtualView.getUser().getPlayer().discardComponent(position[0], position[1])) {
                                        virtualView.getUser().getPlayer().getSpaceship().checkIntegrity();
                                        return new Message<>(ServerMessageType.ACK, "true");
                                    }
                                }
                                return new Message<>(ServerMessageType.ERROR, "Error while discarding component", null);
                            }, Integer[].class, String.class);

                    // Move to checkIntegrity
                    view.getDispatcher().registerHandler(game.getPhase().name() + "/board/place-rocket",
                            this::placeRocket,
                            Void.class,
                            String.class);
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
                                                .getDispatcher().registerHandler(game.getPhase().name() + "/discover-card",
                                                        this::discoverCard,
                                                        Void.class, Boolean.class);
                                    }
                                    return new Message<>(ServerMessageType.ACK, true);
                                }
                                return new Message<>(ServerMessageType.ACK, false);
                            }, Void.class, Boolean.class);
                }
                if (!game.getActivePlayers().isEmpty()) {
                    game.getActivePlayers().getFirst()
                            .getUser().getVirtualView()
                            .getDispatcher().registerHandler(game.getPhase().name() + "/discover-card",
                                    this::discoverCard,
                                    Void.class,
                                    Boolean.class);
                }
            }
            default -> {

            }
        }
    }

    private void sortPlayersByPosition() {
        game.getPlayers().sort((player1, player2) -> {
            int compareResult = Integer.compare(player2.getLap(), player1.getLap());
            if (compareResult == 0) {
                compareResult = Integer.compare(player2.getPosition(), player1.getPosition());
            }
            return compareResult;
        });
    }
}
