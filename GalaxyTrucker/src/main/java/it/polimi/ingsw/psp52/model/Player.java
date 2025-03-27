package it.polimi.ingsw.psp52.model;

import it.polimi.ingsw.psp52.controller.PlayerController;
import it.polimi.ingsw.psp52.model.components.Component;
import it.polimi.ingsw.psp52.model.resources.Resource;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

public class Player {
    private final User user;
    private final PlayerColor color;
    private boolean abandoned = false;
    private int lap = 0;
    private int position;
    private int credits = 0;
    private boolean landed = false;
    private Spaceship spaceship;
    private final Component[] reservedComponents = new Component[2];
    private final List<Component> discardPile = new ArrayList<>();
    private final List<Resource> grantedResources = new ArrayList<>();
    private final List<Resource> revokedResources = new ArrayList<>();
    private Component hand = null;

    private PlayerController controller;

    public Player(User user, PlayerColor color, int position, int startingRow, int startingCol, int rows, int cols, String icon) {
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

    public boolean discardComponent(int row, int column) {
        Component component = spaceship.getTiles()[row][column].removeComponent(spaceship.getTiles());
        if (component != null) {
            discardPile.add(component);
            return true;
        }
        return false;
    }

    public boolean reserveComponent() {
        for (int i = 0; i < reservedComponents.length; i++) {
            if (hand != null && reservedComponents[i] == null) {
                reservedComponents[i] = hand;
                hand = null;
                return true;
            }
        }
        return false;
    }

    public boolean takeReservedComponent(int index) {
        if (reservedComponents[index] != null && hand == null) {
            hand = reservedComponents[index];
            reservedComponents[index] = null;
            return true;
        }
        return false;
    }

    public boolean addComponent(int row, int column) {
        if (hand != null && spaceship.getTiles()[row][column].addComponent(spaceship.getTiles(), hand, false)) {
            hand = null;
            return true;
        }
        return false;
    }

    public void abandonTrip() {
        this.abandoned = true;
    }

    public void setPosition(int position) {
        this.position = position;
    }

    public int getPosition() {
        return this.position;
    }

    public int getCredits() {
        return this.credits;
    }

    public void creditsTransaction(int credits) {
        this.credits += credits;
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

    public void setSpaceship(Spaceship spaceship) {
        this.spaceship = spaceship;
    }

    public boolean hasAbandoned() {
        return this.abandoned;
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

    public List<Component> getDiscardPile() {
        return discardPile;
    }

    public List<Resource> getGrantedResources() {
        return grantedResources;
    }

    public List<Resource> getRevokedResources() {
        return revokedResources;
    }

    public PlayerController getController() {
        return controller;
    }

    public void bindController(PlayerController controller) {
        if (this.controller == null) {
            this.controller = controller;
        }
    }

    public void selectSpaceshipPiece() {
        List<Spaceship> spaceshipPieces = spaceship.getSpaceshipPieces(this);
        if (spaceshipPieces.size() == 1) {
            setSpaceship(spaceshipPieces.getFirst());
        }
        // TODO: implement player's choice
        int index = controller.chooseOne(IntStream.range(0, spaceshipPieces.size())
                .mapToObj(i -> String.format("Spaceship-%d", i))
                .toList().toArray(String[]::new));
        setSpaceship(spaceshipPieces.get(index));
    }
}
