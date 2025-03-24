package it.polimi.ingsw.psp52.model;

import java.util.List;

public class Planet {
    private final int id;
    private final String icon;
    private final List<Good> goods;
    private boolean occupied=false;

    public Planet(int id, String icon, List<Good> goods) {
        this.id = id; //Potrei usare codici alfanumerici (A01 per la 1 carta, B01 per la 2 carta, ecc.)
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
    //Manage planet already occupied by a Player
    public void setOccupied(boolean occupied) {
        this.occupied = occupied;
    }
    public boolean isOccupied() {
        return occupied;
    }
}
