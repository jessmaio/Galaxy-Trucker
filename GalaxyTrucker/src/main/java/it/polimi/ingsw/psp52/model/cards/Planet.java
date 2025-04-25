package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.model.resources.Good;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Planet implements Serializable {
    private int id;
    private final String icon;
    private final List<Good> goods;
    private boolean occupied = false;

    public Planet(String icon, List<Good> goods) {
        this.id = -1;
        this.icon = icon;
        this.goods = goods;
    }

    private Planet(Planet planet) {
        this.id = planet.id;
        this.icon = planet.icon;
        this.goods = new ArrayList<>();
        for (Good g : planet.goods) {
            this.goods.add(g.copy());
        }
        this.occupied = false;
    }

    public Planet copy() {
        return new Planet(this);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            this.id = id;
        }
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
