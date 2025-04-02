package it.polimi.ingsw.psp52.model.cards;

import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.model.GameLevel;
import it.polimi.ingsw.psp52.model.resources.Crew;
import it.polimi.ingsw.psp52.model.resources.CrewType;
import it.polimi.ingsw.psp52.model.resources.Good;
import it.polimi.ingsw.psp52.model.Player;
import it.polimi.ingsw.psp52.model.resources.GoodType;

import java.util.ArrayList;
import java.util.List;

public class SmugglersCard extends Card {
    private final int flightDays;
    private final int requiredFirepower;
    private final int goodLoss;
    private final List<Good> goods;

    public SmugglersCard(String name, String icon, GameLevel level, int flightDays, int requiredFirepower, int goodLoss, List<Good> goods) {
        super(name, icon, level);
        this.flightDays = flightDays;
        this.requiredFirepower = requiredFirepower;
        this.goodLoss = goodLoss;
        this.goods = goods;
    }

    private SmugglersCard(SmugglersCard card) {
        super(card);
        this.flightDays = card.flightDays;
        this.requiredFirepower = card.requiredFirepower;
        this.goodLoss = card.goodLoss;
        this.goods = new ArrayList<>();
        for (Good g : card.goods) {
            this.goods.add(g.copy());
        }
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

    public int getGoodLoss() {
        return goodLoss;
    }

    public List<Good> getGoods() {
        return goods;
    }

    @Override
    public void discover(Game game){
        for (Player p : game.getPlayers()){
            double firepower = p.getController().getCannons().stream().mapToDouble(c -> c.getFirepower(p)).sum();
            if (firepower > 0) {
                Crew purpleAlien = new Crew(CrewType.PURPLE_ALIEN, 2);
                firepower += purpleAlien.count(p);
            }
            if (firepower > requiredFirepower) {
                game.changePosition(p, -flightDays);
                for(Good g : goods){
                    g.grant(p, 1);
                }
                break;
            }
            else if (firepower < requiredFirepower) {
                Good g = new Good(GoodType.BLUE); // Good type is just a placeholder
                g.revoke(p, goodLoss);
            }
            else {
                // Nothing happens
            }
        }
    }
}
