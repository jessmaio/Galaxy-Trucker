package it.polimi.ingsw.psp52.model.resources;

import it.polimi.ingsw.psp52.model.Player;
import it.polimi.ingsw.psp52.model.components.Cabin;
import it.polimi.ingsw.psp52.model.components.Component;

public class Crew extends Resource {
    private final CrewType crewType;
    private final int housingSpace;

    public Crew(CrewType crewType) {
        super("Crew", "crew/" + crewType.name().toLowerCase() + ".png");
        this.crewType = crewType;
        switch (this.crewType) {
            case ANY -> this.housingSpace = 0;
            case HUMAN -> this.housingSpace = 1;
            default -> this.housingSpace = 2;
        }
    }

    private Crew(Crew other) {
        super(other.getType(), other.getIcon());
        this.crewType = other.crewType;
        this.housingSpace = other.housingSpace;
    }

    public CrewType getCrewType() {
        return crewType;
    }

    public int getHousingSpace() {
        return housingSpace;
    }

    @Override
    public boolean equals(Object obj) {
        if (!(super.equals(obj) && obj instanceof Crew c)) {
            return false;
        }
        return crewType == CrewType.ANY || c.getCrewType() == CrewType.ANY || c.getCrewType() == crewType;
    }

    @Override
    public Crew copy() {
        return new Crew(this);
    }

    @Override
    public int count(Player player) {
        // Ottiene il numero di membri dell'equipaggio presenti nella nave
        // Lo fa sommando il numero di membri presenti in ogni Cabin

        return player.getSpaceship().getCabins().stream()
                .flatMap(c -> c.getCrew().stream()).
                filter(c -> crewType == CrewType.ANY || c.getCrewType() == crewType).mapToInt(_ -> 1).sum();
    }


    @Override
    public void grant(Player player, int quantity) {
        // uguale a good(possiamo pensare di togliere quantity)
        //viene invocato all'inizio per aggiungere l'equpiaggio alla nave
        for (int i = 0; i < quantity; i++) {
            if (!player.addGrantedResource(this.copy())) {
                System.err.println("Impossibile aggiungere la risorsa al buffer del player.");
                break;
            }
        }
    }

    /**
     * Works like {@link Resource#revoke(Player, int)}, but the revoked crew type is {@link CrewType#ANY}.
     * @param player            the target player
     * @param quantity          the quantity of the resource to grant
     * @see Resource#revoke(Player, int)
     */
    @Override
    public void revoke(Player player, int quantity) {
        // Il metodo revoke conta il numero di membri dell'equipaggio presenti nella nave
        //lo fa sommando il numero di membri presenti in ogni Cabin
        //poi se quantity è maggiore del numero di membri presenti nella nave elimina il giocatore direttamnete
        //altrimenti aggiunge crew al buffer per quantity volte

        int crewNum = Math.min(count(player), quantity);

        for (int i = 0; i < crewNum; i++) {
            if (!player.addRevokedResource(new Crew(CrewType.ANY))) {
                System.err.println("Impossibile aggiungere la risorsa al buffer del player.");
                break; // Interrompo se non riesco ad aggiungere al buffer
            }
        }
    }

    @Override
    public boolean store(Component component, int slot) {
        try {
            Cabin cabin = (Cabin) component;
            return cabin.addCrew(this, slot);
        }
        catch (ClassCastException e) {
            return false;
        }
    }

    @Override
    public Crew take(Component component, int slot) {
        try {
            Cabin cabin = (Cabin) component;
            return cabin.removeCrew(slot);
        }
        catch (ClassCastException e) {
            return null;
        }
    }
}

