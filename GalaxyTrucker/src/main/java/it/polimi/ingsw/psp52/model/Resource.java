package it.polimi.ingsw.psp52.model;

public abstract class Resource {
    private String type;
    private String icon;


    public Resource(String type, String icon) {
        this.type = type;
        this.icon = icon;
    }

    public abstract int count(Player player);

    public void grant(Player player, int quantity){
        // Implementazione generica per tutte le risorse
    };

    public void revoke(Player player, int quantity){
        // Implementazione generica per tutte le risorse
    };

    /*public abstract Resource clone();*/

    public String getType() {
        return type;
    }

    public String getIcon() {
        return icon;
    }
}
