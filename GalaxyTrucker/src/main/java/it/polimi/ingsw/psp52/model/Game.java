package it.polimi.ingsw.psp52.model;

import java.util.ArrayList;
import java.util.List;

public class Game {
    private GameLevel level;
    private Player[] players;
    private List<Component> components = new ArrayList<Component>;
    private List<Good> goods = new ArrayList<Good>();
    private List<Deck> piles = new ArrayList<Deck>();
    private Deck deck = new Deck;
    private Board board;

    public Game(GameLevel level, Player[] players, Board board) {
        this.level = level;
        this.players = players;
        this.board = board;
    }

    public boolean takeComponent(Player player, int index) {
        if(player.getHand() == null){
            player.setHand(components.get(index));
            return player.getHand() == components.get(index);
        }
        return false;
    }

    public void changePosition(Player player, int flightDays){
        if(flightDays != 0){
            if(flightDays > 0){
                this.encreasePosition(player, flightDays);
            }else{
                this.decreasePosition(player, flightDays);
            }
        }
    }

    //flightDays > 0
    private void encreasePosition(Player player, int flightDays){
        int tmpPosition = player.getPosition();
        int pathLength = this.board.getPath().length;
        for(int i = 0; i < flightDays; i++){
            if(tmpPosition + i + 1 >= pathLength){
                tmpPosition -= pathLength;
                if(this.board.getPath()[tmpPosition + i + 1].getOccupied()){
                    flightDays++;
                }
            }
        }
        this.board.getPath()[player.getPosition()].setOccupied(false);
        player.setPosition(player.getPosition() + flightDays);
        //player.position += flightDays;
        while(player.getPosition() >= pathLength){
            player.setPosition(player.getPosition() - pathLength);
            //player.position -= pathLength;
            player.setLap(player.getLap() + 1);
            //player.lap++;
        }
        this.board.getPath()[player.getPosition()].setOccupied(true);
    }

    //flightDays < 0
    private void decreasePosition(Player player, int flightDays){
        int tmpPosition = player.getPosition();
        int pathLength = this.board.getPath().length;
        for(int i = 0; i > flightDays; i--){
            if(tmpPosition + i - 1 < 0){
                tmpPosition += pathLength;
                if(this.board.getPath()[tmpPosition + i - 1].getOccupied()){
                    flightDays--;
                }
            }
        }
        this.board.getPath()[player.getPosition()].setOccupied(false);
        player.setPosition(player.getPosition() + flightDays);
        //player.position += flightDays;
        while(player.getPosition() < 0){
            player.setPosition(player.getPosition() - pathLength);
            //player.position += pathLength;
            player.setLap(player.getLap() - 1);
            //player.lap--;
        }
        this.board.getPath()[player.getPosition()].setOccupied(true);
    }

    public Player[] getPlayers() {
        return players;
    }

    public List<Component> getComponents() {
        return components;
    }

    public List<Good> getGoods() {
        return goods;
    }

    public List<Deck> getPiles() {
        return piles;
    }

    public void setPiles(List<Deck> piles) {
        this.piles = piles;
    }

}
