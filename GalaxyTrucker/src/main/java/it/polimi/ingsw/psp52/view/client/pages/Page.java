package it.polimi.ingsw.psp52.view.client.pages;

import it.polimi.ingsw.psp52.view.messages.Message;

import java.util.Map;

public interface Page {
    void loadWithParams(Map<String, Object> params);

    void forwardMessage(Message<?> message);
}
