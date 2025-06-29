package it.polimi.ingsw.psp52.controller.strategies;

public class LandingStrategy implements AutoplayStrategy<Integer> {
    /**
     * Generates the planet id to automatically choose where to land.
     * @param param     unused in this case
     * @return          always -1
     */
    @Override
    public Integer getDefault(Object param) {
        return -1;
    }
}
