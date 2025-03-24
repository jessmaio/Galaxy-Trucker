package it.polimi.ingsw.psp52.model;

//TODO: BRANCH PRIMA DI COMMITTARE !!!!
public abstract class Card {
    private final String name; //Potrei sostituire con ID
    private final String icon; //eventual. aggiungere type
    private final int level;   //SOLO x chiarezza

    //Level: 0 (volo di prova), 1, 2
    public Card(String name, String icon, int level) {
        this.name = name;
        this.icon = icon;
        this.level = level;
    }

    public String getName() {
        return name;
    }

    public String getIcon() {
        return icon;
    }

    public int getLevel() {
        return level;
    }

    //Gioco la carta, in base alla carta so quale Player
    public abstract void discover(Game game);

}
