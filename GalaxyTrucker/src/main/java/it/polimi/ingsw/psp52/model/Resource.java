package it.polimi.ingsw.psp52.model;

public abstract class Resource {
    protected String type;
    protected String icon;

    public Resource(String type, String icon) {
        this.type = type;
        this.icon = icon;
    }

    public abstract float count(Player player);

    public void grant(Player player, int quantity){
        // Implementazione generica per tutte le risorse
    };

    public Resource revoke(Player player){
        return null;
    };

    public abstract Resource clone();

    public String getType() {
        return type;
    }

    public String getIcon() {
        return icon;
    }
}
