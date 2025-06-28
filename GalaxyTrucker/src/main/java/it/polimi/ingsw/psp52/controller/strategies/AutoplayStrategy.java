package it.polimi.ingsw.psp52.controller.strategies;

public interface AutoplayStrategy<Req> {
    /**
     * Gets the default strategy's object to use as the message body for the corresponding handler.
     * @param param     optional parameter used by some strategies
     * @return          the object that can be used as the message body for the corresponding handler
     */
    Req getDefault(Object param);
}
