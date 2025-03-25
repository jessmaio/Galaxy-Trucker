package it.polimi.ingsw.psp52.controller;

import it.polimi.ingsw.psp52.model.Player;
import it.polimi.ingsw.psp52.model.cards.Card;
import it.polimi.ingsw.psp52.model.components.Component;
import it.polimi.ingsw.psp52.model.resources.Resource;

import java.util.Random;

public class PlayerController {
    private final Player player;

    private final Random rand = new Random();

    public PlayerController(Player player) {
        this.player = player;
        player.bindController(this);
    }

    public Player getPlayer() {
        return player;
    }

    public int throwDice() {
        return rand.nextInt(6) + rand.nextInt(6) + 2;
    }

    public boolean chooseToUse(Card card) {
        return true; // TODO: implement view request
    }

    public boolean askActivationCost(Component component, Resource resource, int quantity) {
        // TODO: implement view request
        boolean viewResponse = true;
        if (viewResponse) {
            resource.revoke(player, quantity);
            // TODO: controller method to remove resource from buffer
        }
        return viewResponse;
    }

    public int chooseOne(String[] options) {
        // TODO: implement view request
        int viewResponse = rand.nextInt(options.length);
        if (viewResponse > 0 && viewResponse < options.length) {
            return viewResponse;
        }
        return -1;
    }
}
