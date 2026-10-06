package controller.server;

import view.messages.Message;
import view.server.VirtualView;

import java.util.function.BiFunction;

public record TypedHandler<Req, Res>(BiFunction<VirtualView, Req, Message<Res>> handler,
                                     Class<Req> requestType,
                                     Class<Res> responseType) {
}
