package it.polimi.ingsw.psp52.model;

public class IncomingFire {
    private IncomingFireType incomingFireType;
    private Direction direction;
    private Integer file;

    public IncomingFire(IncomingFireType incomingFireType, Direction direction, int file) {
        this.incomingFireType = incomingFireType;
        this.direction = direction;
        this.file = file;
    }



    public void fire (Player player){
        //Tile tile = player.calculateImpactPosition(direction, file);//faccio io
        Tile[][] tiles = player.spaceship.getTiles();
        Tile impactTile = null;
        int r = 0;
        int c = 0;

        switch (direction) {
            case UP:
                for (int row = 0; row < tiles.length; row++) {
                    if (tiles[row][file] != null) {
                        impactTile = tiles[row][file];
                        r=row;
                        c = file;
                        break;
                    }
                }
                break;
            case DOWN:
                for (int row = tiles.length - 1; row >= 0; row--) {
                    if (tiles[row][file] != null) {
                        impactTile = tiles[row][file];
                        r=row;
                        c = file;
                        break;
                    }
                }
                break;
            case LEFT:
                for (int column = 0; column < tiles[0].length; column++) {
                    if (tiles[file][column] != null) {
                        impactTile = tiles[file][column];
                        r = file;
                        c = column;
                        break;
                    }
                }
                break;
            case RIGHT:
                for (int column = tiles[0].length - 1; column >= 0; column--) {
                    if (tiles[file][column] != null) {
                        impactTile = tiles[file][column];
                        r = file;
                        c = column;
                        break;
                    }
                }
                break;
        }



        //ora facciamo il conto del danno
        boolean shielded = false;
        switch (incomingFireType) { // non ha senso mettere il caso in cui non colpisce nulla giusto?
            case METEOR_SMALL:
                //se il meteorite è piccolo non rimuovi il componente se è un lato liscio
                //oppure se è non è un lato liscio ma decidi di attivare uno scudo corretamnete orientato
                // (consumando una batteria)

                //se il componente ha un lato liscio nella direzzione dell'impatto non succede nulla
                if(impactTile.getComponent().getConnectors().get(direction).getType() == ConnectorType.NONE) {
                    break;
                }
                // se il componente ha un lato non liscio nella direzione dell'impatto
                // allora controllo se c'è uno scudo che lo puo proteggere
                shielded = false;
                for (Component shield : player.getSpaceship().getShields()) {
                    if (shield.shield(player, direction)) {
                        shielded = true;
                        break;
                    }
                }

                // Se nessuno scudo protegge, il componente viene distrutto
                if (!shielded) {
                    player.discardComponents(r, c);
                }
                break;


            case METEOR_BIG:
                //se il meteorite è grande non rimuovi il componenete solo nel caso in cui
                //c'è un cannone girato nella stessa direzione di impatto del meteorite

                //il componente si salva solo se c'è un cannone è correttamente orientato attivo
                boolean protectedByCannon = false;
                for (Component cannon : player.getSpaceship().getCannons()) {
                    if (cannon.cannon(player, direction)) {
                        protectedByCannon = true;
                        break;
                    }
                }

                // Se nessun cannone protegge, il componente viene distrutto
                if (!protectedByCannon) {
                    player.discardComponents(r, c);
                }
                break;

            case CANNON_LIGHT:
                // se il cannone è leggero non rimuovi il componente solo se attivi uno scudo correttamente orientato
                // (consumando una batteria)

                //il componente si salva solo se uno scudo lo protegge
                shielded = false;
                for (Component shield : player.getSpaceship().getShields()) {
                    if (shield.shield(player, direction)) {
                        shielded = true;
                        break;
                    }
                }

                // Se nessuno scudo protegge, il componente viene distrutto
                if (!shielded) {
                    player.discardComponents(r, c);
                }
                break;

            case CANNON_HEAVY:
                // se il cannone è pesante rimuovi il componente sempre
                player.discardComponents(r, c);

                break;
        }


    }



}

