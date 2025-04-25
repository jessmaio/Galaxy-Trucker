package it.polimi.ingsw.psp52.model.resources;

import it.polimi.ingsw.psp52.model.Player;
import it.polimi.ingsw.psp52.model.components.Component;

import java.io.Serializable;

public abstract class Resource implements Serializable {
    private final String type;
    private final String icon;

    public Resource(String type, String icon) {
        this.type = type;
        this.icon = icon;
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Resource r)) {
            return false;
        }
        return type.equals(r.getType());
    }

    public abstract int count(Player player);

    public abstract void grant(Player player, int quantity);

    public abstract void revoke(Player player, int quantity);

    public abstract boolean store(Component component, int slot);

    public abstract Resource take(Component component, int slot);

    public abstract Resource copy();

    public String getType() {
        return type;
    }

    public String getIcon() {
        return icon;
    }
}
