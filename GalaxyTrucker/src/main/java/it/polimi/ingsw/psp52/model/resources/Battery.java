package it.polimi.ingsw.psp52.model.resources;

import it.polimi.ingsw.psp52.model.Player;

public class Battery extends Resource {

    public Battery() {
        super("Battery", "");
    }

    /*private Battery(Battery other) {
        super(other.getType(), other.getIcon());
    }
    @Override
    public Battery clone()  {
        return new Battery(this);
    }*/

    @Override
    public int count(Player player) {
        //ottiene il numero di batterie presenti nella nave
        // lo fa sommando il numero di batterie presenti in ogni BatteryUnit
        return player.getController().getBatteryUnits().stream()
                .map(bu -> bu.getBatteries().size()).toList().size();
    }

    @Override
    public void grant(Player player, int quantity) {
        // uguale a good(possiamo pensare di togliere quantity)
        // viene invocato all'inizio per aggiungere le batterie alla nave
        for (int i = 0; i < quantity; i++) {
            if (!player.addGrantedResource(this)) {
                System.err.println("Impossibile aggiungere la risorsa al buffer del player.");
                break;
            }
        }
    }

    @Override
    public void revoke(Player player, int quantity) {
        // Implementazione "uguale" a quella di Crew
        int batteryNum = count(player);


        int limit = Math.min(quantity, batteryNum);
        for (int i = 0; i < limit; i++) {
            if (!player.addRevokedResource(new Battery())) {
                System.err.println("Impossibile aggiungere la risorsa al buffer del player.");
                break; // Interrompo se non riesco ad aggiungere al buffer
            }
        }
    }
}

