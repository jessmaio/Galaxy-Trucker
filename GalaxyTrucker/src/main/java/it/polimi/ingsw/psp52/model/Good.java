package it.polimi.ingsw.psp52.model;

import java.util.List;
import java.util.ArrayList;
import java.util.Comparator;

public class Good extends Resource {
    private GoodType goodType;

    public Good(GoodType goodType) {
        super("good", "");
        this.goodType = goodType;
    }

    /*private Good(Good other) {
        super(other.getType(), other.getIcon());
        this.goodType = other.goodType;
    }
    @Override
    public Good clone() {
        return new Good(this);
    }*/

    @Override
    public int count(Player player) {
        //ottiene il numero di merci presenti nella nave
        // lo fa sommando il numero di merci presenti in ogni CargoHold

        int GoodNum = 0;
        for (CargoHold cargoHold : player.spaceship.getCargoHolds()) {
            GoodNum += cargoHold.getGoods().size();
        }
        return GoodNum;
    }

    @Override
    public void grant(Player player, int quantity) {
        // viene invocato il metodo grant di resource in questo modo Good.grant(player, quantity)
        // poi quella specifica merce viene aggiuna ad un buffer legato al player tramite
        // il metodo public boolean addGrantedResource(Resource resource);
        // per il numero di volte indicato da quantity
        for (int i = 0; i < quantity; i++) {
            if (!player.addGrantedResource(this)) {
                System.err.println("Impossibile aggiungere la risorsa al buffer del player.");
                break; // Se il metodo fallisce, interrompo il ciclo.
            }
        }
    }

    @Override
    public void revoke(Player player, int quantity) {
        //il metodo revoke ottiene le lista di cargoHold di player.spaceship
        //poi crea una nuoca lista di goods
        //poi scorre la lista di cargoHold e aggiunge le merci di ogni cargoHold alla lista goods
        //poi ordina la lista goods per importanza
        // infine aggiunge le goods al buffer del player per il numero di volte indicato da quantity
        //attraverso il metodo addRevokedResource (ovviamente le merci vengono aggiunte in oridine di importanza)
        // se quantity è maggiore del numero di merci presenti nella nave
        // allora lancia il metodo battery.revoke(player, quantity- goods.size())


        List<CargoHold> cargoHolds = player.spaceship.getCargoHolds();
        List<Good> goods = new ArrayList<>();

        // Recupera tutte le merci dai CargoHold
        for (CargoHold cargoHold : cargoHolds) {
            goods.addAll(cargoHold.getGoods()); //aaggiunge le merci di ogni cargoHold alla lista goods
        }

        // Ordina globalmente tutte le Good per priorità di GoodType
        goods.sort(Comparator.comparingInt(g -> g.getGoodType().getPriority()));


        int limit = Math.min(quantity, goods.size());
        for (int i = 0; i < limit; i++) {;
            if (!player.addRevokedResource(goods.get(i))) {
                System.err.println("Impossibile aggiungere la risorsa al buffer del player.");
                break; // Interrompo se non riesco ad aggiungere al buffer
            }
        }
        if(quantity > goods.size()){// lancia il metodo battery.revoke(player, quantity)
            Battery battery = new Battery();
            battery.revoke(player, quantity - goods.size());

        }
    }

    public GoodType getGoodType() {
        return goodType;
    }


}

