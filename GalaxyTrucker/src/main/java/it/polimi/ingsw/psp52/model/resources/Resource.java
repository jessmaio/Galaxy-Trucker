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

    /**
     * Counts the amount of this resource the player has on the spaceship.
     * @param player            the player that will be inspected
     * @return                  the resource's quantity
     */
    public abstract int count(Player player);

    /**
     * Grants {@code quantity} resource to the player, adding it to the {@link Player#grantedResources}.
     * @param player            the target player
     * @param quantity          the quantity of the resource to grant
     */
    public abstract void grant(Player player, int quantity);

    /**
     * Revokes {@code quantity} resource to the player, adding it to the {@link Player#revokedResources}.
     * @param player            the target player
     * @param quantity          the quantity of the resource to grant
     */
    public abstract void revoke(Player player, int quantity);

    /**
     * If the component can hold it, stores the resource in the specific slot.
     * @param component         the target component
     * @param slot              the selected slot
     * @return                  true if the resource has been successfully stored in the component, false otherwise
     */
    public abstract boolean store(Component component, int slot);

    /**
     * Removes the resource from the component's slot if any is present.
     * @param component         the target component
     * @param slot              the selected slot
     * @return                  the resource removed from the component's slot. If there was none, returns null
     */
    public abstract Resource take(Component component, int slot);

    /**
     * Copies the current resource.
     * @return                  the copied resource
     */
    public abstract Resource copy();

    public String getType() {
        return type;
    }

    public String getIcon() {
        return icon;
    }
}
