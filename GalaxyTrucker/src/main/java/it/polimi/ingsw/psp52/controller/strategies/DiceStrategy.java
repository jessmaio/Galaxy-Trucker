package it.polimi.ingsw.psp52.controller.strategies;

public class DiceStrategy implements AutoplayStrategy<Void> {
    /**
     * Generates the throw dice body to automatically throw dice.
     * @param param     unused in this case
     * @return          always null
     */
    @Override
    public Void getDefault(Object param) {
        return null;
    }
}
