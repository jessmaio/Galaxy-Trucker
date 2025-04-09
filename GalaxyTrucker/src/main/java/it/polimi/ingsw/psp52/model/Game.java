package it.polimi.ingsw.psp52.model;

import it.polimi.ingsw.psp52.controller.server.GameController;
import it.polimi.ingsw.psp52.model.cards.Card;
import it.polimi.ingsw.psp52.model.components.Component;
import it.polimi.ingsw.psp52.model.resources.Good;

import java.util.ArrayList;
import java.util.List;

public class Game {
    private GamePhase phase;
    private final GameLevel level;
    private final List<Player> players;
    private final List<Player> abandonedPlayers;
    private final Component[] components;
    private final List<Good> goods;
    private final List<Deck> piles;
    private final Board board;
    private final List<Player> turn;
    private Card discoveredCard;

    private GameController controller;

    // TODO: remove everything except players and get others from game level
    public Game(GameLevel level, List<Player> players, Component[] components, List<Good> goods, List<Deck> piles, Board board) {
        this.phase = GamePhase.SHIP_BUILD;
        this.level = level;
        this.players = players;
        this.abandonedPlayers = new ArrayList<>();
        this.components = components;
        this.goods = goods;
        this.piles = piles;
        this.board = board;
        this.turn = players;
        this.discoveredCard = null;
    }

    public GamePhase getPhase() {
        return phase;
    }

    public void setPhase(GamePhase phase) {
        this.phase = phase;
    }

    public List<Player> getTurn() {
        return turn;
    }

    public void nextTurn() {
        if (!turn.isEmpty()) {
            turn.removeFirst();
        }
    }

    public void resetTurn() {
        turn.addAll(players);
    }

    public Card getDiscoveredCard() {
        return discoveredCard;
    }

    public void setDiscoveredCard(Card discoveredCard) {
        this.discoveredCard = discoveredCard;
    }

    public GameLevel getLevel() {
        return level;
    }

    public List<Player> getPlayers() {
        return players;
    }

    public List<Player> getAbandonedPlayers() {
        return abandonedPlayers;
    }

    public Component[] getComponents() {
        return components;
    }

    public List<Good> getGoods() {
        return goods;
    }

    public List<Deck> getPiles() {
        return piles;
    }

    public Board getBoard() {
        return board;
    }

    public boolean takeComponent(Player player, int index) {
        if (player.getHand() == null && index >= 0 && index < components.length && components[index] != null) {
            Component component = components[index];
            component.discover();
            player.setHand(component);
            components[index] = null;
            return true;
        }
        return false;
    }

    public boolean returnComponent(Player player) {
        if (player.getHand() != null) {
            int firstFreeIndex = 0;
            while (firstFreeIndex < components.length && components[firstFreeIndex] != null) {
                firstFreeIndex++;
            }
            if (firstFreeIndex < components.length) {
                components[firstFreeIndex] = player.getHand();
                player.setHand(null);
                return true;
            }
        }
        return false;
    }

    public void changePosition(Player player, int flightDays) {
        if (flightDays != 0) {
            if (flightDays > 0) {
                increasePosition(player, flightDays);
            }
            else {
                decreasePosition(player, -flightDays);
            }
        }
    }

    private void increasePosition(Player player, int flightDays) {
        int newPosition = player.getPosition();
        board.getPath()[player.getPosition()].setOccupied(false);
        int pathLength = board.getPath().length;
        for (int i = 0; i < flightDays; i++) {
            do {
                newPosition++;
                if (newPosition >= pathLength) {
                    newPosition -= pathLength;
                    player.setLap(player.getLap() + 1);
                }
            } while (board.getPath()[newPosition].isOccupied());
        }
        player.setPosition(newPosition);
        board.getPath()[player.getPosition()].setOccupied(true);
    }

    private void decreasePosition(Player player, int flightDays) {
        int newPosition = player.getPosition();
        board.getPath()[player.getPosition()].setOccupied(false);
        int pathLength = board.getPath().length;
        for (int i = 0; i < flightDays; i++) {
            do {
                newPosition--;
                if (newPosition < 0) {
                    newPosition += pathLength;
                    player.setLap(player.getLap() - 1);
                }
            } while (board.getPath()[newPosition].isOccupied());
        }
        player.setPosition(newPosition);
        board.getPath()[player.getPosition()].setOccupied(true);
    }

    public GameController getController() {
        return controller;
    }

    public void bindController(GameController controller) {
        if (this.controller == null) {
            this.controller = controller;
        }
    }
}
