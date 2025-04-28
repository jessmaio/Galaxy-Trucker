package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.controller.spaceshipvisitors.CannonVisitor;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.ComponentVisitor;
import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.model.GameLevel;
import it.polimi.ingsw.psp52.model.components.Cannon;
import it.polimi.ingsw.psp52.model.components.Component;
import it.polimi.ingsw.psp52.model.resources.*;
import it.polimi.ingsw.psp52.model.Player;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import it.polimi.ingsw.psp52.view.messages.dto.ComponentChoice;
import it.polimi.ingsw.psp52.view.messages.dto.ResourceTransaction;
import it.polimi.ingsw.psp52.view.server.VirtualView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SmugglersCard extends Card {
    private final int flightDays;
    private final int requiredFirepower;
    private final int goodsLost;
    private final List<Good> goods;

    private transient final List<Cannon> cannonsToActivate = new ArrayList<>();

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
        registerAction(p, "activate-cannons", this::activateCannons, ComponentChoice[].class, String.class);

    }

    /*private void newTurnStart() {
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
            registerAction(p, "activate-cannons", this::activateCannons, ComponentChoice[].class, String.class);
        }
    }*/

    private Message<String> activateCannons(VirtualView virtualView, ComponentChoice[] cannonsChosen) {
        Player p = virtualView.getUser().getPlayer();
        if (cannonsChosen == null) {
            cannonsChosen = new ComponentChoice[0];
        }
        int totalCharge = 0;
        for (ComponentChoice choice : cannonsChosen) {
            if (choice.row() < 0 || choice.row() >= p.getSpaceship().getTiles().length
                    || choice.col() < 0 || choice.col() >= p.getSpaceship().getTiles()[choice.row()].length) {
                return new Message<>(ServerMessageType.ERROR, "Positions out of bounds");
            }
            Component component = p.getSpaceship().getTiles()[choice.row()][choice.col()].getComponent();
            if (component == null) {
                return new Message<>(ServerMessageType.ERROR, "Component not found");
            }
            ComponentVisitor cv = new CannonVisitor();
            if (!cv.visit(component)) {
                return new Message<>(ServerMessageType.ERROR, "Component is not a cannon");
            }
            Cannon cannon = (Cannon) component;
            cannonsToActivate.add(cannon);
            totalCharge += cannon.getRequiredCharge();
        }
        Battery battery = new Battery();
        if (totalCharge > battery.count(p)) {
            return new Message<>(ServerMessageType.ERROR, "Not enough batteries");
        }
        battery.revoke(p, totalCharge);
        if (p.getRevokedResources().isEmpty()) {
            // Nothing to activate, proceed directly to next function
            return resourcesTransactionCannons(virtualView, null);
        }
        registerAction(getGame().getTurn().getFirst(),
                "resources-transaction",
                this::resourcesTransactionCannons,
                ResourceTransaction[].class,
                String.class);
        return new Message<>(ServerMessageType.ACK, "");
    }

    private Message<String> resourcesTransactionCannons(VirtualView virtualView, ResourceTransaction[] resourceTransactions) {
        Player p = virtualView.getUser().getPlayer();
        if (resourceTransactions == null) {
            resourceTransactions = new ResourceTransaction[0];
        }
        if (!p.getController().storeResources(Arrays.stream(resourceTransactions).toList())) {
            return new Message<>(ServerMessageType.ERROR, "Storing resources failed");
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
            registerAction(getGame().getTurn().getFirst(),
                    "resources-transaction",
                    this::resourcesTransactionGoods,
                    ResourceTransaction[].class,
                    String.class);
            return new Message<>(ServerMessageType.ACK, "");
        }
        else {
            if (totalFirepower < requiredFirepower) {
                Good good = new Good(GoodType.RED); // Type doesn't matter
                good.revoke(p, goodsLost);
                registerAction(getGame().getTurn().getFirst(),
                        "resources-transaction",
                        this::resourcesTransactionGoods,
                        ResourceTransaction[].class,
                        String.class);
                return new Message<>(ServerMessageType.ACK, "");
            }
            getGame().nextTurn();
            newTurnStart();
            return new Message<>(ServerMessageType.ACK, "");
        }
    }

    private Message<String> resourcesTransactionGoods(VirtualView virtualView, ResourceTransaction[] resourceTransactions) {
        Player p = virtualView.getUser().getPlayer();
        if (resourceTransactions == null) {
            resourceTransactions = new ResourceTransaction[0];
        }
        if (!p.getController().storeResources(Arrays.stream(resourceTransactions).toList())) {
            return new Message<>(ServerMessageType.ERROR, "Storing resources failed");
        }
        virtualView.getDispatcher().clear(getCardActionBaseName());
        getGame().nextTurn();
        newTurnStart();
        return new Message<>(ServerMessageType.ACK, "");
    }
}
