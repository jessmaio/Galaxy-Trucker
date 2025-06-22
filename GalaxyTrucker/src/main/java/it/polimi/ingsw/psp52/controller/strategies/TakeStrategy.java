package it.polimi.ingsw.psp52.controller.strategies;

public class TakeStrategy implements AutoplayStrategy<Boolean> {
    @Override
    public Boolean getDefault(Object param) {
        return false;
    }
}
