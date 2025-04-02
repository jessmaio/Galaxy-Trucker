package it.polimi.ingsw.psp52.model.resources;


import it.polimi.ingsw.psp52.model.Player;

public class Crew extends Resource {
    private final CrewType crewType;
    private final int housingSpace;

    public Crew(CrewType crewType, int housingSpace) {
        super("Crew", "");
        this.crewType = crewType;
        this.housingSpace = housingSpace;
    }

    /*private Crew(Crew other) {
        super(other.getType(), other.getIcon());
        this.crewType = other.crewType;
        this.housingSpace = other.housingSpace;
    }
    @Override
    public Crew clone() {
        return new Crew(this);
    }*/



    @Override
    public int count(Player player) {
        // Ottiene il numero di membri dell'equipaggio presenti nella nave
        // Lo fa sommando il numero di membri presenti in ogni Cabin

        return player.getController().getCabins().stream()
                .mapToInt(c -> c.getCrew().size()).sum();
    }

    public int countSpecificType(Player player) {
        // Ottiene il numero di membri dell'equipaggio presenti nella nave
        // Lo fa sommando il numero di membri presenti in ogni Cabin

        return player.getController().getCabins().stream()
                .flatMap(c -> c.getCrew().stream()).filter(c -> c.getCrewType() == crewType).mapToInt(_ -> 1).sum();
    }

    @Override
    public void grant(Player player, int quantity) {
        // uguale a good(possiamo pensare di togliere quantity)
        //viene invocato all'inizio per aggiungere l'equpiaggio alla nave
        for (int i = 0; i < quantity; i++) {
            if (!player.addGrantedResource(this)) {
                System.err.println("Impossibile aggiungere la risorsa al buffer del player.");
                break;
            }
        }
    }

    @Override
    public void revoke(Player player, int quantity) {
        // Il metodo revoke conta il numero di membri dell'equipaggio presenti nella nave
        //lo fa sommando il numero di membri presenti in ogni Cabin
        //poi se quantity è maggiore del numero di membri presenti nella nave elimina il giocatore direttamnete
        //altrimenti aggiunge crew al buffer per quantity volte


        int crewNum = count(player);

        if(quantity >= crewNum) {
            player.abandonTrip();
            return;
        }
        for (int i = 0; i < quantity; i++) {
            if (!player.addRevokedResource(new Crew(CrewType.ANY, 0))) {
                System.err.println("Impossibile aggiungere la risorsa al buffer del player.");
                break; // Interrompo se non riesco ad aggiungere al buffer
            }
        }
    }

    public CrewType getCrewType() {
        return crewType;
    }

    public int getHousingSpace() {
        return housingSpace;
    }
}

