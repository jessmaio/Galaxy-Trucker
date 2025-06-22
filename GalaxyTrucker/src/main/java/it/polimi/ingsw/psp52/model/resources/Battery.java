package it.polimi.ingsw.psp52.model.resources;

import it.polimi.ingsw.psp52.model.Player;
import it.polimi.ingsw.psp52.model.components.BatteryUnit;
import it.polimi.ingsw.psp52.model.components.Component;

public class Battery extends Resource {

    public Battery() {
        super("Battery", "batteries/battery.png");
    }

    private Battery(Battery other) {
        super(other.getType(), other.getIcon());
    }

    @Override
    public boolean equals(Object obj) {
        return super.equals(obj) && obj instanceof Battery;
    }

    @Override
    public Battery copy()  {
        return new Battery(this);
    }

    @Override
    public int count(Player player) {
        // ottiene il numero di batterie presenti nella nave
        // lo fa sommando il numero di batterie presenti in ogni BatteryUnit
        return player.getController().getBatteryUnits().stream()
                .mapToInt(bu -> bu.getBatteries().size()).sum();
    }

    @Override
    public void grant(Player player, int quantity) {
        // viene invocato all'inizio per aggiungere le batterie alla nave
        for (int i = 0; i < quantity; i++) {
            player.addGrantedResource(this);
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

    @Override
    public boolean store(Component component, int slot) {
        try {
            BatteryUnit batteryUnit = (BatteryUnit) component;
            return batteryUnit.addBattery(this, slot);
        }
        catch (ClassCastException e) {
            return false;
        }
    }

    @Override
    public Battery take(Component component, int slot) {
        try {
            BatteryUnit batteryUnit = (BatteryUnit) component;
            return batteryUnit.removeBattery(slot);
        }
        catch (ClassCastException e) {
            return null;
        }
    }
}

