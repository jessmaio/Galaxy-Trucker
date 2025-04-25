package it.polimi.ingsw.psp52.controller;

import it.polimi.ingsw.psp52.view.server.VirtualView;
import it.polimi.ingsw.psp52.view.messages.Message;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;

public class MessageDispatcher {

    private record TypedHandler<Req, Res>(BiFunction<VirtualView, Req, Message<Res>> handler,
                                          Class<Req> requestType,
                                          Class<Res> responseType) {
    }

    private final Map<String, TypedHandler<?, ?>> handlers = new HashMap<>();

    // Register a handler with known request and response types
    public <Req, Res> void registerHandler(String type,
                                           BiFunction<VirtualView, Req, Message<Res>> handler,
                                           Class<Req> requestType,
                                           Class<Res> responseType) {
        handlers.put(type, new TypedHandler<>(handler, requestType, responseType));
    }

    // Main type-safe handle method (when you know the types)
    public <Req, Res> Message<Res> handle(VirtualView view,
                                          Message<?> message,
                                          Class<Req> expectedRequestType,
                                          Class<Res> expectedResponseType) {

        TypedHandler<?, ?> untypedHandler = handlers.get(message.getType());

        if (untypedHandler == null) {
            throw new IllegalArgumentException("No handler registered for: " + message.getType());
        }

        if (!untypedHandler.requestType.equals(expectedRequestType)) {
            throw new IllegalArgumentException("Expected request type: " + expectedRequestType.getName() +
                    ", but handler expects: " + untypedHandler.requestType.getName());
        }

        if (!untypedHandler.responseType.equals(expectedResponseType)) {
            throw new IllegalArgumentException("Expected response type: " + expectedResponseType.getName() +
                    ", but handler returns: " + untypedHandler.responseType.getName());
        }

        Object body = message.getBody();
        if (!expectedRequestType.isInstance(body)) {
            throw new ClassCastException("Invalid request body type: got " +
                    (body != null ? body.getClass().getName() : "null") +
                    ", expected: " + expectedRequestType.getName());
        }

        @SuppressWarnings("unchecked")
        TypedHandler<Req, Res> handler = (TypedHandler<Req, Res>) untypedHandler;

        return handler.handler.apply(view, expectedRequestType.cast(body));
    }

    // For receiving raw messages (e.g. from client) with no type knowledge
    public Message<?> handleIncoming(VirtualView view, Message<?> incoming) {
        TypedHandler<?, ?> handler = handlers.get(incoming.getType());

        if (handler == null) {
            // TODO: tell client that's not a valid action
            throw new IllegalArgumentException("Unknown message type: " + incoming.getType());
        }

        Object body = incoming.getBody();
        if (!handler.requestType.isInstance(body)) {
            // TODO: tell client there's been an error in the request
            throw new ClassCastException("Invalid request body type for '" + incoming.getType() +
                    "': expected " + handler.requestType.getName() +
                    ", but got " + (body != null ? body.getClass().getName() : "null"));
        }

        @SuppressWarnings("unchecked")
        TypedHandler<Object, ?> typed = (TypedHandler<Object, ?>) handler;

        return typed.handler.apply(view, body);
    }

    public Class<?> getExpectedRequestType(String type) {
        TypedHandler<?, ?> h = handlers.get(type);
        return h != null ? h.requestType : null;
    }

    public Class<?> getExpectedResponseType(String type) {
        TypedHandler<?, ?> h = handlers.get(type);
        return h != null ? h.responseType : null;
    }

    public void clear(String prefix) {
        handlers.keySet().removeIf(k -> k.startsWith(prefix));
    }

    public void clearAll() {
        handlers.clear();
    }

    public void registerAllHandlers(MessageDispatcher other) {
        handlers.putAll(other.handlers);
    }

    public void transferHandlers(MessageDispatcher from, String prefix) {
        for (Map.Entry<String, TypedHandler<?, ?>> entry : from.handlers.entrySet()) {
            if (entry.getKey().startsWith(prefix)) {
                handlers.put(entry.getKey(), entry.getValue());
            }
        }
        from.handlers.keySet().removeIf(k -> k.startsWith(prefix));
    }

    public void transferAllHandlers(MessageDispatcher from) {
        handlers.putAll(from.handlers);
        from.clearAll();
    }
}
