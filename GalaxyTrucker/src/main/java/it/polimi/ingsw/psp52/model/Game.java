package it.polimi.ingsw.psp52.model;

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

    public Game(GameLevel level, List<Player> players, Board board, Component[] components) {
        this.level = level;
        this.players = players;
        this.abandonedPlayers = new ArrayList<>();
        this.board = board;
        this.components = components;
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
                decreasePosition(player, flightDays);
            }
        }
    }

    //flightDays > 0
    private void increasePosition(Player player, int flightDays) {
        int tmpPosition = player.getPosition();
        int pathLength = board.getPath().length;
        for (int i = 0; i < flightDays; i++) {
            if (tmpPosition + i + 1 >= pathLength) {
                tmpPosition -= pathLength;
                if(board.getPath()[tmpPosition + i + 1].getOccupied()){
                    flightDays++;
                }
            }
        }
        board.getPath()[player.getPosition()].setOccupied(false);
        player.setPosition(player.getPosition() + flightDays);
        //player.position += flightDays;
        while (player.getPosition() >= pathLength) {
            player.setPosition(player.getPosition() - pathLength);
            //player.position -= pathLength;
            player.setLap(player.getLap() + 1);
            //player.lap++;
        }
        board.getPath()[player.getPosition()].setOccupied(true);
    }

    //flightDays < 0
    private void decreasePosition(Player player, int flightDays) {
        int tmpPosition = player.getPosition();
        int pathLength = board.getPath().length;
        for (int i = 0; i > flightDays; i--) {
            if (tmpPosition + i - 1 < 0) {
                tmpPosition += pathLength;
                if(board.getPath()[tmpPosition + i - 1].getOccupied()){
                    flightDays--;
                }
            }
        }
        board.getPath()[player.getPosition()].setOccupied(false);
        player.setPosition(player.getPosition() + flightDays);
        //player.position += flightDays;
        while(player.getPosition() < 0){
            player.setPosition(player.getPosition() - pathLength);
            //player.position += pathLength;
            player.setLap(player.getLap() - 1);
            //player.lap--;
        }
        board.getPath()[player.getPosition()].setOccupied(true);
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
}
