package it.polimi.ingsw.psp52.controller.strategies;

import it.polimi.ingsw.psp52.view.messages.dto.ComponentChoice;

public class ActivationStrategy implements AutoplayStrategy<ComponentChoice[]> {
    /**
     * Generates the component activation choices to automatically activate the spaceship's components.
     * @param param     unused in this case
     * @return          always a {@link ComponentChoice} array of length 0
     */
    @Override
    public ComponentChoice[] getDefault(Object param) {
        return new ComponentChoice[0];
    }
}
