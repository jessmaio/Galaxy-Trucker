package it.polimi.ingsw.psp52.model.resources;

import it.polimi.ingsw.psp52.model.Player;
import it.polimi.ingsw.psp52.model.components.CargoHold;
import it.polimi.ingsw.psp52.model.components.Component;

import java.util.List;

public class Good extends Resource {
    private final GoodType goodType;

    public Good(GoodType goodType) {
        super("Good", "cargo/" + goodType.name().toLowerCase() + "-good.JPG");
        this.goodType = goodType;
    }

    private Good(Good other) {
        super(other.getType(), other.getIcon());
        this.goodType = other.goodType;
    }

    public GoodType getGoodType() {
        return goodType;
    }

    @Override
    public boolean equals(Object obj) {
        if (!(super.equals(obj) && obj instanceof Good g)) {
            return false;
        }
        return g.getGoodType() == goodType;
    }

    @Override
    public Good copy() {
        return new Good(this);
    }

    @Override
    public int count(Player player) {
        //ottiene il numero di merci presenti nella nave
        // lo fa sommando il numero di merci presenti in ogni CargoHold

        return player.getSpaceship().getCargoHolds().stream().flatMap((ch) -> ch.getGoods().stream()).toList().size();
    }

    @Override
    public void grant(Player player, int quantity) {
        // viene invocato il metodo grant di resource in questo modo Good.grant(player, quantity)
        // poi quella specifica merce viene aggiuna ad un buffer legato al player tramite
        // il metodo public boolean addGrantedResource(Resource resource);
        // per il numero di volte indicato da quantity
        for (int i = 0; i < quantity; i++) {
            if (!player.addGrantedResource(this.copy())) {
                System.err.println("Impossibile aggiungere la risorsa al buffer del player.");
                break; // Se il metodo fallisce, interrompo il ciclo.
            }
        }
    }

    /**
     * Works like {@link Resource#revoke(Player, int)}, but the goods revoked are in order of value as defined in {@link GoodType}.
     * If the player doesn't have enough goods, resources of type {@link Battery} are revoked to reach the quantity.
     * @param player            the target player
     * @param quantity          the quantity of the resource to grant
     * @see Resource#revoke(Player, int)
     */
    @Override
    public void revoke(Player player, int quantity) {
        //il metodo revoke ottiene le lista di cargoHold di player.spaceship
        //poi crea una nuova lista di goods
        //poi scorre la lista di cargoHold e aggiunge le merci di ogni cargoHold alla lista goods
        //poi ordina la lista goods per importanza
        // infine aggiunge le goods al buffer del player per il numero di volte indicato da quantity
        //attraverso il metodo addRevokedResource (ovviamente le merci vengono aggiunte in oridine di importanza)
        // se quantity è maggiore del numero di merci presenti nella nave
        // allora lancia il metodo battery.revoke(player, quantity- goods.size())


        List<Good> goods = player.getSpaceship().getCargoHolds().stream()
                .flatMap(ch -> ch.getGoods().stream())
                .sorted((g1, g2) -> Integer.compare(g2.getGoodType().getValue(), g1.getGoodType().getValue()))
                .toList();

        int limit = Math.min(quantity, goods.size());
        for (int i = 0; i < limit; i++) {
            if (!player.addRevokedResource(goods.get(i).copy())) {
                System.err.println("Impossibile aggiungere la risorsa al buffer del player.");
                break; // Interrompo se non riesco ad aggiungere al buffer
            }
        }
        if(quantity > goods.size()) {// lancia il metodo battery.revoke(player, quantity)
            Battery battery = new Battery();
            battery.revoke(player, quantity - goods.size());
        }
    }

    @Override
    public boolean store(Component component, int slot) {
        try {
            CargoHold cargoHold = (CargoHold) component;
            return cargoHold.addGood(this, slot);
        }
        catch (ClassCastException e) {
            return false;
        }
    }

    @Override
    public Good take(Component component, int slot) {
        try {
            CargoHold cargoHold = (CargoHold) component;
            return cargoHold.removeGood(slot);
        }
        catch (ClassCastException e) {
            return null;
        }
    }
}

