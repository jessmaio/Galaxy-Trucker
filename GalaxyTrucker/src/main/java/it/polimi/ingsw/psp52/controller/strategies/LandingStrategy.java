package it.polimi.ingsw.psp52.controller.strategies;

public class LandingStrategy implements AutoplayStrategy<Integer> {
    @Override
    public Integer getDefault(Object param) {
        return -1;
    }
}
