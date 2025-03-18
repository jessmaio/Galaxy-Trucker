package it.polimi.ingsw.psp52.model;

import java.util.ArrayList;

public class Game {
    GameLevel level;
    Player[] players;
    List<Component> components;
    List<Good> goods;
    List<Card> piles;
    Deck deck;
    Board board;

    public Game(GameLevel level, Player[] players, Board board) {
        this.level = level;
        this.players = players;
        this.components = null;
        this.goods = null;
        this.piles = null;
        this.deck = null;
        this.board = board;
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

    public List<Card> getPiles() {
        return piles;
    }

    public void setPiles(List<Card> piles) {
        this.piles = piles;
    }
}
