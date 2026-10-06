package view.client.pages;

import view.messages.Message;

import java.util.Map;

public interface Page {
    void loadWithParams(Map<String, Object> params);

    void forwardMessage(Message<?> message);
}
