package it.polimi.ingsw.psp52.model;

import it.polimi.ingsw.psp52.controller.server.PlayerController;
import it.polimi.ingsw.psp52.model.components.Component;
import it.polimi.ingsw.psp52.model.resources.Resource;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

public class Player implements Serializable {
    private final User user;
    private PlayerColor color;

    private boolean connected;

    private PlayerPhase playerPhase;

    private boolean finishedBuilding = false;
    private boolean abandoned = false;
    private int lap = 0;
    private int position = -1;
    private int credits = 0;
    private boolean landed = false;
    private final List<Spaceship> spaceships = new ArrayList<>();
    private Component hand = null;
    private final Component[] reservedComponents = new Component[2];
    private final List<Component> discardPile = new ArrayList<>();
    private final List<Resource> grantedResources = new ArrayList<>();
    private final List<Resource> revokedResources = new ArrayList<>();

    private transient PlayerController controller;

    public Player(User user) {
        this.user = user;
        this.user.setPlayer(this);
        this.connected = true;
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

    public boolean isConnected() {
        return connected;
    }

    public void setConnected(boolean connected) {
        this.connected = connected;
    }

    public PlayerPhase getPlayerPhase() {
        return this.playerPhase;
    }

    public void setPlayerPhase(PlayerPhase playerPhase) {
        this.playerPhase = playerPhase;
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

    /**
     * Gets the first spaceship of the player's {@code spaceships}.
     * @return          The player's first spaceship
     */
    public Spaceship getSpaceship() {
        try {
            return spaceships.getFirst();
        }
        catch (NoSuchElementException e) {
            return null;
        }
    }

    public List<Spaceship> getSpaceshipPieces() {
        return spaceships;
    }

    /**
     * Clears the player's {@code spaceships} and adds the one passed to the list.
     * @param spaceship         the spaceship to set
     */
    public void setSpaceship(Spaceship spaceship) {
        this.spaceships.clear();
        this.spaceships.add(spaceship);
    }

    /**
     * Clears all the player's {@code spaceships} and adds the ones in {@code spaceshipPieces}.
     * @param spaceshipPieces   the new spaceships
     */
    public void setSpaceshipPieces(List<Spaceship> spaceshipPieces) {
        this.spaceships.clear();
        this.spaceships.addAll(spaceshipPieces);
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

    /**
     * Reserves the component in the hand for the player if there's space. The component will be marked as 'reserved'.
     * @return                  true if the component has been reserved, false otherwise
     */
    public boolean reserveComponent() {
        if (hand == null) {
            return false;
        }
        for (int i = 0; i < reservedComponents.length; i++) {
            if (reservedComponents[i] == null) {
                hand.reserve();
                reservedComponents[i] = hand;
                hand = null;
                return true;
            }
        }
        return false;
    }

    /**
     * Takes a reserved component and puts it into the hand.
     * @param index             the index of the component to be taken
     * @return                  true if the operation was successful, false otherwise
     */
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

    /**
     * Removes a component from the spaceship and puts it in the {@code discardPile}.
     * @param row               the row of the tile that has inside the component to be removed
     * @param column            the column of the tile that has inside the component to be removed
     * @return                  true if the operation was successful, false otherwise
     */
    public boolean discardComponent(int row, int column) {
        if (row < 0 || column < 0 || row >= getSpaceship().getTiles().length || column >= getSpaceship().getTiles()[0].length) {
            return false;
        }
        Component component = getSpaceship().getTiles()[row][column].removeComponent(getSpaceship().getTiles());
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
        return grantedResources.add(resource);
    }

    public List<Resource> getRevokedResources() {
        return revokedResources;
    }

    public boolean addRevokedResource(Resource resource) {
        if (resource == null) {
            return false;
        }
        return revokedResources.add(resource);
    }

    public PlayerController getController() {
        return controller;
    }

    /**
     * If the player's {@code controller} is null, binds the parameter's {@code controller} to this player.
     * @param controller        the controller to bind
     */
    public void bindController(PlayerController controller) {
        if (this.controller == null) {
            this.controller = controller;
        }
    }

    /**
     * Adds a component to the spaceship from the hand.
     * @param row               the row of the tile where the component will be placed
     * @param column            the column of the tile where the component will be placed
     * @return                  true if the operation was successful, false otherwise
     */
    public boolean addComponent(int row, int column) {
        if (row < 0 || column < 0 || row >= getSpaceship().getTiles().length || column >= getSpaceship().getTiles()[0].length) {
            return false;
        }
        if (hand != null && getSpaceship().getTiles()[row][column].addComponent(getSpaceship().getTiles(), hand, false)) {
            hand = null;
            return true;
        }
        return false;
    }
}
