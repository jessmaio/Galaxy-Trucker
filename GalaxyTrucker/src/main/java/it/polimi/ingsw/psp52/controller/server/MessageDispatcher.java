package it.polimi.ingsw.psp52.controller.server;

import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import it.polimi.ingsw.psp52.view.server.VirtualView;
import it.polimi.ingsw.psp52.view.messages.Message;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;

public class MessageDispatcher {

    private final Map<String, TypedHandler<?, ?>> handlers = new HashMap<>();

    /**
     * Adds a handler to the {@code handlers} map.
     * @param type                      the handler's action type
     * @param handler                   the function to call on the action type
     * @param requestType               the class of the action's parameter
     * @param responseType              the class of the response parameter
     * @param <Req>                     the request parameter type
     * @param <Res>                     the response parameter type
     */
    public <Req, Res> void registerHandler(String type,
                                           BiFunction<VirtualView, Req, Message<Res>> handler,
                                           Class<Req> requestType,
                                           Class<Res> responseType) {
        handlers.put(type, new TypedHandler<>(handler, requestType, responseType));
    }

    /**
     * Fetches the correct handler for the message and if it finds it,
     * applies the handler's function passing the message's body as parameter.
     * @param view                      the virtual view of the caller
     * @param message                   the message sent by the caller
     * @param expectedRequestType       the expected message body's type for the corresponding handler
     * @param expectedResponseType      the expected response message body's type for the corresponding handler
     * @return                          a message produced by the handler if it has been found
     * @param <Req>                     the request parameter type
     * @param <Res>                     the response parameter type
     */
    public <Req, Res> Message<Res> handle(VirtualView view,
                                          Message<?> message,
                                          Class<Req> expectedRequestType,
                                          Class<Res> expectedResponseType) {

        TypedHandler<?, ?> untypedHandler = handlers.get(message.getType());

        if (untypedHandler == null) {
            throw new IllegalArgumentException("No handler registered for: " + message.getType());
        }

        if (!untypedHandler.requestType().equals(expectedRequestType)) {
            throw new IllegalArgumentException("Expected request type: " + expectedRequestType.getName() +
                    ", but handler expects: " + untypedHandler.requestType().getName());
        }

        if (!untypedHandler.responseType().equals(expectedResponseType)) {
            throw new IllegalArgumentException("Expected response type: " + expectedResponseType.getName() +
                    ", but handler returns: " + untypedHandler.responseType().getName());
        }

        Object body = message.getBody();
        if (body != null && !expectedRequestType.isInstance(body)) {
            throw new ClassCastException("Invalid request body type: got " +
                    body.getClass().getName() +
                    ", expected: " + expectedRequestType.getName());
        }

        @SuppressWarnings("unchecked")
        TypedHandler<Req, Res> handler = (TypedHandler<Req, Res>) untypedHandler;

        return handler.handler().apply(view, expectedRequestType.cast(body));
    }

    /**
     * Fetches the correct handler for the message and if it finds it,
     * applies the handler's function passing the message's body as parameter.
     * @param view                      the virtual view of the caller
     * @param incoming                  the message sent by the caller
     * @return                          a message produced by the handler if it has been found
     */
    public Message<?> handleIncoming(VirtualView view, Message<?> incoming) {
        TypedHandler<?, ?> handler = handlers.get(incoming.getType());

        if (handler == null) {
            return new Message<>(ServerMessageType.ERROR, "Invalid action", null);
        }

        Object body = incoming.getBody();
        if (body != null && !handler.requestType().isInstance(body)) {
            return new Message<>(ServerMessageType.ERROR, "Invalid request body type for this action", null);
        }

        @SuppressWarnings("unchecked")
        TypedHandler<Object, ?> typed = (TypedHandler<Object, ?>) handler;

        return typed.handler().apply(view, body);
    }

    public Class<?> getExpectedRequestType(String type) {
        TypedHandler<?, ?> h = handlers.get(type);
        return h != null ? h.requestType() : null;
    }

    public Class<?> getExpectedResponseType(String type) {
        TypedHandler<?, ?> h = handlers.get(type);
        return h != null ? h.responseType() : null;
    }

    /**
     * Clears all handlers starting with {@code prefix}.
     * @param prefix                    the prefix to use to filter handlers
     */
    public void clear(String prefix) {
        handlers.keySet().removeIf(k -> k.startsWith(prefix));
    }

    /**
     * Clears all the dispatcher's handlers.
     */
    public void clearAll() {
        handlers.clear();
    }

    /**
     * Inserts all handlers of {@code other} into this dispatcher's {@code handlers}.
     * @param other                     the other dispatcher to copy the handlers from
     */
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
