package it.polimi.ingsw.psp52.view.messages;

import java.io.Serializable;

public class Message<T> implements Serializable {
    private final MessageMode mode;
    private final String type;
    private final String description;
    private final T body;

    public Message(MessageMode mode, String type, String description, T body) {
        this.mode = mode;
        this.type = type;
        this.description = description;
        this.body = body;
    }

    public Message(MessageMode mode, ServerMessageType type, String description, T body) {
        this(mode, type.name(), description, body);
    }

    public Message(String type, String description, T body) {
        this(MessageMode.SYNCHRONOUS, type, description, body);
    }

    public Message(ServerMessageType type, String description, T body) {
        this(type.name(), description, body);
    }

    public Message(String type, T body) {
        this(type, "", body);
    }

    public Message(ServerMessageType type, T body) {
        this(type.name(), body);
    }

    public MessageMode getMode() {
        return mode;
    }

    public String getType() {
        return type;
    }

    public String getDescription() {
        return description;
    }

    public T getBody() {
        return body;
    }

    @Override
    public String toString() {
        return String.format("Message{mode=%s, type=%s, description=%s, body=%s}", mode, type, description, body == null ? "null" : body.toString());
    }
}
