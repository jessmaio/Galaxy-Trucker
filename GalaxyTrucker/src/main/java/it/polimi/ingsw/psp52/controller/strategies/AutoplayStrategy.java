package it.polimi.ingsw.psp52.controller.strategies;

public interface AutoplayStrategy<Req> {
    Req getDefault(Object param);
}
