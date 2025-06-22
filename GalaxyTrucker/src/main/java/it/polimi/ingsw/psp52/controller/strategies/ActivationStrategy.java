package it.polimi.ingsw.psp52.controller.strategies;

import it.polimi.ingsw.psp52.view.messages.dto.ComponentChoice;

public class ActivationStrategy implements AutoplayStrategy<ComponentChoice[]> {
    @Override
    public ComponentChoice[] getDefault(Object param) {
        return new ComponentChoice[0];
    }
}
