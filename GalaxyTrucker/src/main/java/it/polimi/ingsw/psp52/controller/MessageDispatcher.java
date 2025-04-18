package it.polimi.ingsw.psp52.controller;

import it.polimi.ingsw.psp52.view.server.VirtualView;
import it.polimi.ingsw.psp52.view.server.messages.Message;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;

public class MessageDispatcher {

    // BiFunction<VirtualView, RequestBody, ResponseBody>
    private final Map<String, BiFunction<VirtualView, Object, Object>> handlers = new HashMap<>();

    public void registerHandler(String type, BiFunction<VirtualView, Object, Object> handler) {
        handlers.put(type, handler);
    }

    public void registerAllHandlers(MessageDispatcher dispatcher) {
        handlers.putAll(dispatcher.handlers);
    }

    public void transferHandlers(MessageDispatcher dispatcher, String prefix) {
        for (String type : dispatcher.handlers.keySet()) {
            if (type.startsWith(prefix)) {
                handlers.put(type, dispatcher.handlers.get(type));
                dispatcher.handlers.remove(type);
            }
        }
    }

    public void transferAllHandlers(MessageDispatcher dispatcher) {
        for (String type : dispatcher.handlers.keySet()) {
            handlers.put(type, dispatcher.handlers.get(type));
            dispatcher.handlers.remove(type);
        }
    }

    public Object handle(VirtualView virtualView, Message message) {
        BiFunction<VirtualView, Object, Object> handler = handlers.get(message.type());

        if (handler != null) {
            return handler.apply(virtualView, message.data());
        }
        else {
            // handler not found, do nothing
            return null;
        }
    }

    public void clear(String type) {
        handlers.entrySet().removeIf(h -> h.getKey().startsWith(type));
    }

    public void clearAll() {
        handlers.clear();
    }
}
