package it.polimi.ingsw.psp52.model;

import java.util.ArrayList;
import java.util.List;

public class Player {
    private User user;
    private PlayerColor color;
    private boolean abandoned = false;
    private int lap = 0;
    private int position;
    private int credits = 0;
    private boolean landed = false;
    private Spaceship spaceship;
    private Component[] reservedComponents = new Component[2];
    private List<Component> discardPile = new ArrayList<Component>();
    private List<Resource> grantedResources = new ArrayList<Resource>();
    private List<Resource> revokedResources = new ArrayList<Resource>();
    private Component hand = null;

    public Player(User user, PlayerColor color, int position, boolean landed, int startingRow, int startingCol, int rows, int cols, String icon) {
        this.user = user;
        this.color = color;
        this.position = position;
        this.spaceship = new Spaceship(startingRow, startingCol, rows, cols, icon);
    }

    public boolean addGrantedResource(Resource resource) {
        return grantedResources.add(resource);
    }

    public boolean addRevokedResource(Resource resource) {
        return revokedResources.add(resource);
    }

    public boolean discardComponent(int row, int column){
        Component component = this.spaceship.tiles[row][column].removeComponent(this.spaceship.tiles);
        if(component != null){
            this.discardPile.add(component);
            return true;
        }
        return false;
    }

    public boolean reserveComponent(){
        for(int i = 0; i < this.reservedComponents.length; i++){
            if(this.hand != null && this.reservedComponents[i] == null){
                this.reservedComponents[i] = this.hand;
                this.hand = null;
                return true;
            }
        }
        return false;
    }

    public boolean takeReservedComponent(int index){
        if(this.reservedComponents[index] != null && this.hand == null){
            this.hand = this.reservedComponents[index];
            this.reservedComponents[index] = null;
            return true;
        }
        return false;
    }

    public boolean addComponent(int row, int column){
        if(this.hand != null && this.spaceship.tiles[row][column].addComponent(this.spaceship.tiles, this.hand)){
            this.hand = null;
            return true;
        }
        return false;
    }

    public void abandonTrip(){
        this.abandoned = true;
    }

    public void setPosition(int position) {
        this.position = position;
    }

    public int getPosition() {
        return this.position;
    }

    public void setCredit(int credits){
        this.credits = credits;
    }

    public int getCredits() {
        return this.credits;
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

    public void setLap(int lap) {
        this.lap = lap;
    }

    public void setLanded(boolean landed) {
        this.landed = landed;
    }

    public boolean isLanded(){
        return this.landed;
    }

    public Component getHand() {
        return hand;
    }

    public void setHand(Component hand) {
        this.hand = hand;
    }

    public Component[] getReservedComponents() {
        return reservedComponents;
    }

}
