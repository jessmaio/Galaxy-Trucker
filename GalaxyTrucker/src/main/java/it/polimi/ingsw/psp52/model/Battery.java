package it.polimi.ingsw.psp52.model;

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
        int batteryNum = 0;
        for (BatteryUnit batteryUnit : player.spaceship.getBatteryUnits()) {
            batteryNum += batteryUnit.getBatteries().size();
        }
            return batteryNum;
    }

    @Override
    public void grant(Player player, int quantity) {
        //lasciato intenzionalmente vuoto
    }

    @Override
    public void revoke(Player player, int quantity) {
        // Implementazione "uguale" a quella di Crew
        int batteryNum = 0;
        for (BatteryUnit batteryUnit : player.spaceship.getBatteryUnits()) {
            batteryNum += batteryUnit.getBatteries().size();
        }


        int limit = Math.min(quantity, batteryNum);
        for (int i = 0; i < limit; i++) {
            if (!player.addRevokedResource(new Battery())) {
                System.err.println("Impossibile aggiungere la risorsa al buffer del player.");
                break; // Interrompo se non riesco ad aggiungere al buffer
            }
        }
    }



}

