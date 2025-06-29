package it.polimi.ingsw.psp52.controller.strategies;

public class SpaceshipChoiceStrategy implements AutoplayStrategy<Integer> {
    /**
     * Generates the spaceship choice id to automatically choose a spaceship.
     * @param param     unused in this case
     * @return          always 0
     */
    @Override
    public Integer getDefault(Object param) {
        return 0;
    }
}
