package it.polimi.ingsw.psp52.model;

import it.polimi.ingsw.psp52.model.cards.Card;
import it.polimi.ingsw.psp52.model.components.Component;
import it.polimi.ingsw.psp52.model.resources.Good;

import java.util.ArrayList;
import java.util.List;

public class Game {
    private final GameLevel level;
    private final List<Player> players;
    private final List<Player> abandonedPlayers;
    private final Component[] components;
    private final List<Good> goods = new ArrayList<>();
    private final List<Deck> piles = new ArrayList<>();
    private final Board board;
    private final List<Player> turn;
    private Card discoveredCard;

    public Game(GameLevel level, List<Player> players, Component[] components, List<Good> goods, List<Deck> piles, Board board) {
        this.level = level;
        this.players = players;
        this.abandonedPlayers = new ArrayList<>();
        this.components = new Component[components.length];
        for (int i = 0; i < components.length; i++) {
            this.components[i] = components[i].copy();
        }
        this.goods.addAll(goods);
        this.piles.addAll(piles);
        this.board = board.copy();
        this.turn = players;
        this.discoveredCard = null;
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

    //flightDays > 0
    private void increasePositionOld(Player player, int flightDays) {
        int tmpPosition = player.getPosition();
        int pathLength = board.getPath().length;
        for (int i = 0; i < flightDays; i++) {
            if (tmpPosition + i + 1 >= pathLength) {
                tmpPosition -= pathLength;
            }
            if(board.getPath()[tmpPosition + i + 1].isOccupied()){
                flightDays++;
            }
        }
        board.getPath()[player.getPosition()].setOccupied(false);
        player.setPosition(tmpPosition);
        //player.position += flightDays;
        while (player.getPosition() >= pathLength) {
            player.setPosition(player.getPosition() - pathLength);
            //player.position -= pathLength;
            player.setLap(player.getLap() + 1);
            //player.lap++;
        }
        board.getPath()[player.getPosition()].setOccupied(true);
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

    //flightDays < 0
    private void decreasePositionOld(Player player, int flightDays) {
        int tmpPosition = player.getPosition();
        int pathLength = board.getPath().length;
        for (int i = 0; i > flightDays; i--) {
            if (tmpPosition + i - 1 < 0) {
                tmpPosition += pathLength;
            }
            if(board.getPath()[tmpPosition + i - 1].isOccupied()){
                flightDays--;
            }
        }
        board.getPath()[player.getPosition()].setOccupied(false);
        player.setPosition(tmpPosition);
        //player.position += flightDays;
        while (player.getPosition() < 0) {
            player.setPosition(player.getPosition() + pathLength);
            //player.position += pathLength;
            player.setLap(player.getLap() - 1);
            //player.lap--;
        }
        board.getPath()[player.getPosition()].setOccupied(true);
    }
}
