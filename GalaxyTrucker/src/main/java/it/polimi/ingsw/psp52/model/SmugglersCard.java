package it.polimi.ingsw.psp52.model;

public class SmugglersCard extends Card {
    private final int flightDays;
    private final int requiredFirepower;
    private final int goodLoss;
    private final List<Good> goods;

    public SmugglersCard(String name, String icon, int level, int flightDays, int requiredFirepower, int goodLoss, List<Good> goods) {
        super(name, icon, level);
        this.flightDays = flightDays;
        this.requiredFirepower = requiredFirepower;
        this.goodLoss = goodLoss;
        this.goods = goods;
    }

    private void victory(Player p, Game game){
        System.out.println("Hai sconfitto i Contrabbandieri !");
        game.changePosition(p, flightDays);
        for(Good g : goods){
            g.grant(p, 1);
        }
    }

    private void defeat(Player p, Game game){
        System.out.println("Hai perso la battaglia !");
        Good g = new Good(goodType.ANY);
        g.revoke(p, goodLoss);
    }

    @Override
    public void discover(Game game){
        for (Player p : game.getPlayers()){
            if (p.getFirepower() >= requiredFirepower){
                victory(p, game);
                break;
            }
            else{
                defeat(p, game);
            }
        }
    }
}
