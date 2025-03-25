package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.model.resources.Good;

import java.util.List;

public class Planet {
    private final int id;
    private final String icon;
    private final List<Good> goods;
    private boolean occupied=false;

    public Planet(int id, String icon, List<Good> goods) {
        this.id = id;
        this.icon = icon;
        this.goods = goods;
    }

    public int getId() {
        return id;
    }
    public String getIcon() {
        return icon;
    }
    public  List<Good> getGoods() {
        return goods;
    }

    public boolean isOccupied() {
        return occupied;
    }

    //Manage planet already occupied by a Player
    public void setOccupied(boolean occupied) {
        this.occupied = occupied;
    }
}
