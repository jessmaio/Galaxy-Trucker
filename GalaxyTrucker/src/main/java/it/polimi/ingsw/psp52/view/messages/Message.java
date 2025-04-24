package it.polimi.ingsw.psp52.view.messages;

public class Message<T> {
    private final String type;
    private final T body;

    public Message(String type, T body) {
        this.type = type;
        this.body = body;
    }

    public Message(ServerMessageType type, T body) {
        this.type = type.name();
        this.body = body;
    }

    public String getType() {
        return type;
    }

    public T getBody() {
        return body;
    }
}
