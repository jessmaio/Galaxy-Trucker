package it.polimi.ingsw.psp52.model;

import it.polimi.ingsw.psp52.controller.server.PlayerController;
import it.polimi.ingsw.psp52.model.components.Component;
import it.polimi.ingsw.psp52.model.resources.Resource;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

public class Player {
    private final User user;
    private PlayerColor color;
    private boolean finishedBuilding = false;
    private boolean abandoned = false;
    private int lap = 0;
    private int position = -1;
    private int credits = 0;
    private boolean landed = false;
    private Spaceship spaceship;
    private Component hand = null;
    private final Component[] reservedComponents = new Component[2];
    private final List<Component> discardPile = new ArrayList<>();
    private final List<Resource> grantedResources = new ArrayList<>();
    private final List<Resource> revokedResources = new ArrayList<>();
    private boolean isBusy = false;

    private PlayerController controller;

    public Player(User user) {
        this.user = user;
        user.setPlayer(this);
    }

    public User getUser() {
        return this.user;
    }

    public PlayerColor getColor() {
        return this.color;
    }

    public void setColor(PlayerColor color) {
        this.color = color;
    }

    public boolean hasFinishedBuilding() {
        return this.finishedBuilding;
    }

    public void setFinishedBuilding(boolean finishedBuilding) {
        this.finishedBuilding = finishedBuilding;
    }

    public boolean hasAbandoned() {
        return this.abandoned;
    }

    public void abandonTrip() {
        this.abandoned = true;
    }

    public int getLap() {
        return lap;
    }

    public void setLap(int lap) {
        this.lap = lap;
    }

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
    }

    public int getCredits() {
        return credits;
    }

    public void creditsTransaction(int credits) {
        this.credits += credits;
    }

    public boolean isLanded(){
        return landed;
    }

    public void setLanded(boolean landed) {
        this.landed = landed;
    }

    public Spaceship getSpaceship() {
        return spaceship;
    }

    public void setSpaceship(Spaceship spaceship) {
        this.spaceship = spaceship;
    }

    public Component getHand() {
        return hand;
    }

    public void setHand(Component hand) {
        if (this.hand == null || hand == null) {
            this.hand = hand;
        }
    }

    public Component[] getReservedComponents() {
        return reservedComponents;
    }

    public boolean reserveComponent() {
        if (hand == null) {
            return false;
        }
        for (int i = 0; i < reservedComponents.length; i++) {
            if (reservedComponents[i] == null) {
                reservedComponents[i] = hand;
                hand = null;
                return true;
            }
        }
        return false;
    }

    public boolean takeReservedComponent(int index) {
        if (index < 0 || index >= reservedComponents.length) {
            return false;
        }
        if (reservedComponents[index] != null && hand == null) {
            hand = reservedComponents[index];
            reservedComponents[index] = null;
            return true;
        }
        return false;
    }

    public List<Component> getDiscardPile() {
        return discardPile;
    }

    public boolean discardComponent(int row, int column) {
        Component component = spaceship.getTiles()[row][column].removeComponent(spaceship.getTiles());
        if (component != null) {
            discardPile.add(component);
            return true;
        }
        return false;
    }

    public List<Resource> getGrantedResources() {
        return grantedResources;
    }

    public boolean addGrantedResource(Resource resource) {
        if (resource == null) {
            return false;
        }
        setBusy(true);
        return grantedResources.add(resource);
    }

    public List<Resource> getRevokedResources() {
        return revokedResources;
    }

    public boolean addRevokedResource(Resource resource) {
        if (resource == null) {
            return false;
        }
        setBusy(true);
        return revokedResources.add(resource);
    }

    public PlayerController getController() {
        return controller;
    }

    public void bindController(PlayerController controller) {
        if (this.controller == null) {
            this.controller = controller;
        }
    }

    public void selectSpaceshipPiece(boolean needsCrew) {
        List<Spaceship> spaceshipPieces = spaceship.getSpaceshipPieces(this, needsCrew);
        if (spaceshipPieces.size() == 1) {
            setSpaceship(spaceshipPieces.getFirst());
            return;
        }
        // TODO: implement player's choice
        int index = controller.chooseOne(IntStream.range(0, spaceshipPieces.size())
                .mapToObj(i -> String.format("Spaceship-%d", i))
                .toList().toArray(String[]::new));
        setSpaceship(spaceshipPieces.get(index));
    }

    public boolean isBusy() {
        return isBusy;
    }

    public void setBusy(boolean busy) {
        isBusy = busy;
    }

    public boolean addComponent(int row, int column) {
        if (row < 0 || column < 0 || row >= spaceship.getTiles().length || column >= spaceship.getTiles()[0].length) {
            return false;
        }
        if (hand != null && spaceship.getTiles()[row][column].addComponent(spaceship.getTiles(), hand, false)) {
            hand = null;
            return true;
        }
        return false;
    }
}
