package it.polimi.ingsw.psp52.controller.strategies;

public class TakeStrategy implements AutoplayStrategy<Boolean> {
    /**
     * Generates the taking choice to automatically choose the option.
     * @param param     unused in this case
     * @return          always false
     */
    @Override
    public Boolean getDefault(Object param) {
        return false;
    }
}
