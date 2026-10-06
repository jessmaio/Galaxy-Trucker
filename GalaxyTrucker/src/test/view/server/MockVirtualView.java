package view.server;

import view.messages.Message;

import java.util.ArrayList;
import java.util.List;

public class MockVirtualView extends VirtualView {

    private final List<Message<?>> receivedMessages = new ArrayList<>();

    @Override
    public long getLastPingTime() {
        return System.currentTimeMillis();
    }

    @Override
    public boolean sendMessage(Message<?> message) {
        receivedMessages.add(message);
        return true;
    }

    public List<Message<?>> getReceivedMessages() {
        return receivedMessages;
    }

    @Override
    public void reset() {

    }
}
