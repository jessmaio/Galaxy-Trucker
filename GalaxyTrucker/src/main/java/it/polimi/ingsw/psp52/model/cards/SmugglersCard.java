package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.controller.spaceshipvisitors.CannonVisitor;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.ComponentVisitor;
import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.model.GameLevel;
import it.polimi.ingsw.psp52.model.components.Cannon;
import it.polimi.ingsw.psp52.model.components.Component;
import it.polimi.ingsw.psp52.model.resources.*;
import it.polimi.ingsw.psp52.model.Player;
import it.polimi.ingsw.psp52.model.resources.transactions.ResourceTransaction;
import it.polimi.ingsw.psp52.view.server.VirtualView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SmugglersCard extends Card {
    private final int flightDays;
    private final int requiredFirepower;
    private final int goodsLost;
    private final List<Good> goods;

    private final List<Cannon> cannonsToActivate = new ArrayList<>();

    public SmugglersCard(String icon, GameLevel level, int flightDays, int requiredFirepower, int goodsLost, List<Good> goods) {
        super("Smugglers", icon, level);
        this.flightDays = flightDays;
        this.requiredFirepower = requiredFirepower;
        this.goodsLost = goodsLost;
        this.goods = goods;

        this.setCardActionBaseName("card/smugglers/");
    }

    private SmugglersCard(SmugglersCard card) {
        super(card);
        this.flightDays = card.flightDays;
        this.requiredFirepower = card.requiredFirepower;
        this.goodsLost = card.goodsLost;
        this.goods = new ArrayList<>();
        for (Good g : card.goods) {
            this.goods.add(g.copy());
        }

        this.setCardActionBaseName("card/smugglers/");
    }

    @Override
    public Card copy() {
        return new SmugglersCard(this);
    }

    public int getFlightDays() {
        return flightDays;
    }

    public int getRequiredFirepower() {
        return requiredFirepower;
    }

    public int getGoodsLost() {
        return goodsLost;
    }

    public List<Good> getGoods() {
        return goods;
    }

    @Override
    public void discover(Game game) {
        super.discover(game);
        newTurnStart();
    }

    private void newTurnStart() {
        cannonsToActivate.clear();
        if (getGame().getTurn().isEmpty()) {
            getGame().getController().nextGamePhase();
            return;
        }
        Player p = getGame().getTurn().getFirst();
        if (p.getController().getCannons().stream()
                .noneMatch((c) -> c.getRequiredCharge() > 0)) {
            // No double cannons present on the ship: no need to ask which to activate
            resourcesTransactionCannons(p.getUser().getVirtualView(), null);
        }
        else {
            registerAction(p, "activate-cannons", this::activateCannons);
        }
    }

    private boolean activateCannons(VirtualView virtualView, Object body) {
        Player p = virtualView.getUser().getPlayer();
        Integer[][] response;
        try {
            response = (Integer[][]) body;
        }
        catch (ClassCastException e) {
            response = new Integer[0][2];
        }
        if (response.length == 0) {
            // Nothing to activate, proceed directly to next function
            return resourcesTransactionCannons(virtualView, null);
        }
        for (Integer[] componentCoords : response) {
            if (componentCoords.length != 2) {
                return false;
            }
            if (componentCoords[0] < 0 || componentCoords[0] >= p.getSpaceship().getTiles().length
                    || componentCoords[1] < 0 || componentCoords[1] >= p.getSpaceship().getTiles()[componentCoords[0]].length) {
                return false;
            }
            Component component = p.getSpaceship().getTiles()[componentCoords[0]][componentCoords[1]].getComponent();
            if (component == null) {
                return false;
            }
            ComponentVisitor cv = new CannonVisitor();
            if (!cv.visit(component)) {
                return false;
            }
            Cannon cannon = (Cannon) component;
            cannonsToActivate.add(cannon);
            Battery battery = new Battery();
            battery.revoke(p, cannon.getRequiredCharge());
            registerAction(getGame().getTurn().getFirst(), "resources-transaction", this::resourcesTransactionCannons);
        }
        return true;
    }

    private boolean resourcesTransactionCannons(VirtualView virtualView, Object body) {
        Player p = virtualView.getUser().getPlayer();
        if (p == null) {
            return false;
        }
        List<ResourceTransaction> resourceTransaction;
        if (body == null) {
            resourceTransaction = new ArrayList<>();
        }
        else {
            try {
                resourceTransaction = Arrays.stream((ResourceTransaction[]) body).toList();
            }
            catch (ClassCastException e) {
                resourceTransaction = new ArrayList<>();
            }
        }
        if (!p.getController().storeResources(resourceTransaction)) {
            return false;
        }
        double totalFirepower = p.getController().getCannons().stream().mapToDouble(c -> {
            if (c.isAlwaysActive() ||
                    cannonsToActivate.stream().anyMatch((c2) -> c.getRow().equals(c2.getRow()) && c.getColumn().equals(c2.getColumn()))) {
                c.setActive(true);
                float firepower = c.getFirepower();
                c.setActive(false);
                return firepower;
            }
            return 0;
        }).sum();
        cannonsToActivate.clear();
        if (totalFirepower > 0) {
            Crew purpleAlien = new Crew(CrewType.PURPLE_ALIEN);
            totalFirepower += purpleAlien.count(p) * 2;
        }
        virtualView.getDispatcher().clear(getCardActionBaseName());
        if (totalFirepower > requiredFirepower) {
            getGame().changePosition(p, -flightDays);
            for (Good g : goods) {
                g.grant(p, 1);
            }
            registerAction(getGame().getTurn().getFirst(), "resources-transaction", this::resourcesTransactionGoods);
            return true;
        }
        else {
            if (totalFirepower < requiredFirepower) {
                Good good = new Good(GoodType.RED); // Type doesn't matter
                good.revoke(p, goodsLost);
                registerAction(getGame().getTurn().getFirst(), "resources-transaction", this::resourcesTransactionGoods);
                return false;
            }
            getGame().nextTurn();
            newTurnStart();
            return false;
        }
    }

    private boolean resourcesTransactionGoods(VirtualView virtualView, Object body) {
        Player p = virtualView.getUser().getPlayer();
        if (p == null) {
            return false;
        }
        List<ResourceTransaction> resourceTransaction;
        try {
            resourceTransaction = Arrays.stream((ResourceTransaction[]) body).toList();
        }
        catch (ClassCastException e) {
            return false;
        }
        if (!p.getController().storeResources(resourceTransaction)) {
            return false;
        }
        virtualView.getDispatcher().clear(getCardActionBaseName());
        getGame().nextTurn();
        newTurnStart();
        return true;
    }
}
