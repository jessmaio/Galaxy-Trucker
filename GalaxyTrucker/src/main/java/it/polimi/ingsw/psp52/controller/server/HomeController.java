package it.polimi.ingsw.psp52.controller.server;

import it.polimi.ingsw.psp52.controller.MessageDispatcher;
import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.view.server.VirtualView;
import it.polimi.ingsw.psp52.view.server.messages.Message;

import java.util.Arrays;
import java.util.List;

public class HomeController {
    private final static HomeController instance = new HomeController();

    private final MessageDispatcher homeDispatcher = new MessageDispatcher();

    private HomeController() {
        homeDispatcher.registerHandler("play", this::play);
        homeDispatcher.registerHandler("info/rules", this::getRules);
    }

    public static HomeController getInstance() {
        return instance;
    }

    public MessageDispatcher getDispatcher() {
        return homeDispatcher;
    }

    public List<Game> play(VirtualView virtualView, Object body) {
        if (virtualView.getUser() == null) {
            return null;
        }
        virtualView.getDispatcher().clearAll();
        virtualView.getDispatcher().registerAllHandlers(LobbiesController.getInstance().getDispatcher());
        return Arrays.stream(((Game[]) virtualView.getDispatcher().handle(virtualView, new Message("games/list", null)))).toList();
    }

    public Object getRules(VirtualView virtualView, Object body) {
        return null;
    }
}
