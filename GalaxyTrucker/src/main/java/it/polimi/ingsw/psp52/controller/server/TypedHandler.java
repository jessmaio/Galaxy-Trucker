package it.polimi.ingsw.psp52.controller.server;

import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.server.VirtualView;

import java.util.function.BiFunction;

public record TypedHandler<Req, Res>(BiFunction<VirtualView, Req, Message<Res>> handler,
                                     Class<Req> requestType,
                                     Class<Res> responseType) {
}
