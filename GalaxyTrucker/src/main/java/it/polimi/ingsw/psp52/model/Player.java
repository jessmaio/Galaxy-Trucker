package it.polimi.ingsw.psp52.model;

import java.util.ArrayList;

public class Player {
    User user;
    PlayerColor color;
    int lap;
    int position;
    int credits;
    boolean landed;
    Spaceship spaceship;
    Component[] reservedComponents;
    ArrayList<Component> discardPile;
    ArrayList<Resource> GrantedResources;
    ArrayList<Resource> RevokedResources;

    public Player(User user, PlayerColor color, int position, boolean landed, int startingRow, int startingCol, int rows, int cols, String icon, int numRsvComps) {
        this.user = user;
        this.color = color;
        this.lap = 0;
        this.position = position;
        this.credits = 0;
        this.landed = landed;
        this.spaceship = new Spaceship(startingRow, startingCol, rows, cols, icon);
        this.reservedComponents = new Component[numRsvComps];
        this.discardPile = null;
        this.GrantedResources = null;
        this.RevokedResources = null;
    }

    public boolean addGrantedResource(Resource resource) {
        if(GrantedResources == null){
            this.GrantedResources = new ArrayList<Resource>();
        }
        return GrantedResources.add(resource);
    }

    public boolean addRevokedResource(Resource resource) {
        if(RevokedResources == null){
            this.RevokedResources = new ArrayList<Resource>();
        }
        return RevokedResources.add(resource);
    }

    public void changePosition(int flightDays){
        this.position += flightDays;
    }

    public int getPosition() {
        return this.position;
    }

    public void addCredit(int credits){
        this.credits += credits;
    }

    public int getCredits() {
        return this.credits;
    }

    public List<Resource> selectResource(){

    }

    public User getUser() {
        return this.user;
    }

    public PlayerColor getColor() {
        return this.color;
    }

    public Spaceship getSpaceship() {
        return this.spaceship;
    }

    public int getLap() {
        return this.lap;
    }

    public void setLanded(boolean landed) {
        this.landed = landed;
    }

    public boolean isLanded(){
        return this.landed;
    }

    public void addReservedComponent(Component component){
        if(this.reservedComponents[0] == null){
            this.reservedComponents[0] = component;
        }
        this.reservedComponents[1] = component;
    }

    public Component[] getReservedComponents() {
        return reservedComponents;
    }

    public boolean addToDiscardPile(Component component){
        if(this.discardPile == null){
            this.discardPile = new ArrayList<Component>();
        }
        return this.discardPile.add(component);
    }
}
