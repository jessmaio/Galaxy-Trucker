package it.polimi.ingsw.psp52.model;

public class MeteorsCard extends Card {
    private final List<IncomingFire> meteors;

    public MeteorsCard(String name, String icon, int level, List<IncomingFire> meteors) {
        super(name, icon, level);
        this.meteors = meteors;
    }

    @Override
    public void discover(Game game){
        for (IncomingFire meteor : meteors) {
            //Il Leader lancia i dadi (prendo la somma)
            //una volta x ogni meteorite
            //Potrei settare solo il dado in game, e incoming fire legge in game
            int fireLine = game.rollDice(game.getPlayers()[0]);
            for (Player p : game.getPlayers()){
                meteor.fire(fireLine, p);
            }
        }
    }
}
