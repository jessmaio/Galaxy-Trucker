package it.polimi.ingsw.psp52.model.resources;

import it.polimi.ingsw.psp52.model.Player;

public abstract class Resource {
    private final String type;
    private final String icon;


    public Resource(String type, String icon) {
        this.type = type;
        this.icon = icon;
    }

    public abstract int count(Player player);

    public abstract void grant(Player player, int quantity);

    public abstract void revoke(Player player, int quantity);

    /*public abstract Resource clone();*/

    public String getType() {
        return type;
    }

    public String getIcon() {
        return icon;
    }
}
