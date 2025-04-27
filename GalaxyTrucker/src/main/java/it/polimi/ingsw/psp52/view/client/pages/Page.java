package it.polimi.ingsw.psp52.view.client.pages;

import it.polimi.ingsw.psp52.view.messages.Message;

public interface Page {
    void stopControllerLoop();

    void forwardMessage(Message<?> message);
}
