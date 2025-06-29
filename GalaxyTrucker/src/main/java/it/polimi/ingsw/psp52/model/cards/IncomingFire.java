package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.components.ConnectorType;

import java.io.Serializable;

public class IncomingFire implements Serializable {
    private final IncomingFireType incomingFireType;
    private final Direction direction;
    private Integer file;

    public IncomingFire(IncomingFireType incomingFireType, Direction direction) {
        this.incomingFireType = incomingFireType;
        this.direction = direction;
    }

    /* public IncomingFire copy() {
        return new IncomingFire(this.incomingFireType, this.direction);
    }*/ // modifica sotto

    public IncomingFire copy() {
        IncomingFire copy = new IncomingFire(this.incomingFireType, this.direction);
        copy.setFile(this.file); //serve per copiare anche il campo file
        return copy;
    }


    public IncomingFireType getIncomingFireType() {
        return incomingFireType;
    }

    public Direction getDirection() {
        return direction;
    }

    public Integer getFile() {
        return file;
    }

    public void setFile(Integer file) {
        this.file = file;
    }

    /**
     * Calculates the impact component and the player's spaceship protection (cannons, shields, ...), then applies the eventual damage.
     * @param player        The player who the shot is fired at
     * @param gameLevel     The level of the game
     */
    public void fire (Player player, GameLevel gameLevel) {
        if (file == null) {
            return;
        }
        Spaceship spaceship = player.getSpaceship();
        int normalizedFile = 0;
        if (direction == Direction.UP || direction == Direction.DOWN) {
            if (file < spaceship.getStartingCol() || file >= spaceship.getStartingCol() + spaceship.getTiles()[0].length) {
                return; // Colpo fuori bordo, non colpisce nulla
            }
            normalizedFile = file - spaceship.getStartingCol(); // Normalizza
        } else if (direction == Direction.LEFT || direction == Direction.RIGHT) {

            if (file < spaceship.getStartingRow() || file >= spaceship.getStartingRow() + spaceship.getTiles().length) {
                return; // Colpo fuori bordo, non colpisce nulla
            }
            normalizedFile = file - spaceship.getStartingRow(); // Normalizza
        }

        Tile[][] tiles = player.getSpaceship().getTiles();
        Tile impactTile = null;
        int r = 0;
        int c = 0;

        switch (direction) {
            case UP -> {
                for (int row = 0; row < tiles.length; row++) {
                    if (tiles[row][normalizedFile].getComponent() != null) {
                        impactTile = tiles[row][normalizedFile];
                        r = row;
                        c = normalizedFile;
                        break;
                    }
                }
            }
            case DOWN -> {
                for (int row = tiles.length - 1; row >= 0; row--) {
                    if (tiles[row][normalizedFile].getComponent() != null) {
                        impactTile = tiles[row][normalizedFile];
                        r = row;
                        c = normalizedFile;
                        break;
                    }
                }
            }
            case LEFT -> {
                for (int column = 0; column < tiles[normalizedFile].length; column++) {
                    if (tiles[normalizedFile][column].getComponent() != null) {
                        impactTile = tiles[normalizedFile][column];
                        r = normalizedFile;
                        c = column;
                        break;
                    }
                }
            }
            case RIGHT -> {
                for (int column = tiles[normalizedFile].length - 1; column >= 0; column--) {
                    if (tiles[normalizedFile][column].getComponent() != null) {
                        impactTile = tiles[normalizedFile][column];
                        r = normalizedFile;
                        c = column;
                        break;
                    }
                }
            }
        }

        if (impactTile == null) {
            return;
        }

        //ora facciamo il conto del danno
        switch (incomingFireType) { // non ha senso mettere il caso in cui non colpisce nulla giusto?
            case METEOR_SMALL -> {
                //se il meteorite è piccolo non rimuovi il componente se è un lato liscio
                //oppure se è non è un lato liscio ma decidi di attivare uno scudo correttamente orientato
                // (consumando una batteria)

                //se il componente ha un lato liscio nella direzione dell'impatto non succede nulla
                if (impactTile.getComponent() != null && impactTile.getComponent().getConnectors().get(direction).getType() == ConnectorType.NONE) {
                    break;
                }
                // se il componente ha un lato non liscio nella direzione dell'impatto
                // allora controllo se c'è uno scudo che lo puo proteggere

                // Se nessuno scudo protegge, il componente viene distrutto
                if (!hasShieldActive(player)) {
                    player.discardComponent(r, c);
                }
            }

            case METEOR_BIG -> {
                //se il meteorite è grande non rimuovi il componente solo nel caso in cui
                //c'è un cannone girato nella stessa direzione di impatto del meteorite

                // Se nessun cannone protegge, il componente viene distrutto
                if (!hasCannonActive(player, gameLevel)) {
                    player.discardComponent(r, c);
                }
            }

            case CANNON_LIGHT -> {
                // se il cannone è leggero non rimuovi il componente solo se attivi uno scudo correttamente orientato
                // (consumando una batteria)

                //il componente si salva solo se uno scudo lo protegge

                // Se nessuno scudo protegge, il componente viene distrutto
                if (!hasShieldActive(player)) {
                    player.discardComponent(r, c);
                }
            }

            case CANNON_HEAVY -> {
                // se il cannone è pesante rimuovi il componente sempre
                player.discardComponent(r, c);
            }
        }
    }

    /**
     * Checks if the player's spaceship has a shield that protects the direction from where the shot is coming.
     * @param player        the player to check
     * @return              true if an active and well-oriented shield is found, false otherwise
     */
    private boolean hasShieldActive(Player player) {
        return player.getSpaceship().getShields().stream().anyMatch((s) -> s.isShielded(direction));
    }

    /**
     * Checks if the player's spaceship has a cannon that protects the row/column from where the shot is coming.
     * @param player        the player to check
     * @param gameLevel     the level of the game
     * @return              true if an active and well-oriented cannon is found, false otherwise
     */
    private boolean hasCannonActive(Player player, GameLevel gameLevel) {
        return switch (gameLevel) {
            case FIRST_FLIGHT, ONE -> direction == Direction.UP &&
                    player.getSpaceship().getCannons().stream().anyMatch((c) ->
                            c.isActive() &&
                                    c.getOrientation() == direction &&
                                    c.getColumn() == file - player.getSpaceship().getStartingCol()
                    );
            case TWO ->
                    switch (direction) {
                        case UP -> player.getSpaceship().getCannons().stream().anyMatch((c) ->
                                c.isActive() &&
                                        c.getOrientation() == direction &&
                                        c.getColumn() == file - player.getSpaceship().getStartingCol()
                        );
                        case LEFT, RIGHT -> player.getSpaceship().getCannons().stream().anyMatch((c) ->
                                c.isActive() &&
                                        c.getOrientation() == direction &&
                                        c.getRow() >= file - player.getSpaceship().getStartingRow() - 1 &&
                                        c.getRow() <= file - player.getSpaceship().getStartingRow() + 1
                        );
                        default -> false;
                    };
        };
    }
}

