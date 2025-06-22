package it.polimi.ingsw.psp52.controller.server;

import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.model.GameLevel;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import it.polimi.ingsw.psp52.view.messages.dto.GameInfo;
import it.polimi.ingsw.psp52.view.server.VirtualView;
import it.polimi.ingsw.psp52.view.messages.Message;

public class HomeController {
    private final static HomeController instance = new HomeController();

    private final MessageDispatcher homeDispatcher = new MessageDispatcher();

    private HomeController() {
        homeDispatcher.registerHandler("play", this::play, Void.class, GameInfo[].class);
        homeDispatcher.registerHandler("info/rules", this::getRules, Void.class, String.class);
    }

    public static HomeController getInstance() {
        return instance;
    }

    public MessageDispatcher getDispatcher() {
        return homeDispatcher;
    }

    @SuppressWarnings("unchecked")
    public <T> Message<T> play(VirtualView virtualView, Void body) {
        if (virtualView.getUser() == null) {
            return null;
        }
        virtualView.getDispatcher().clearAll();
        virtualView.getDispatcher().registerAllHandlers(LobbiesController.getInstance().getDispatcher());

        Game game = LobbiesController.getInstance().isInGame(virtualView);
        if (game != null) {
            return (Message<T>) new Message<>(ServerMessageType.GAME_MODEL, game);
        }
        Message<GameInfo[]> games = virtualView.getDispatcher().handle(virtualView, new Message<>("games/list", null), GameLevel.class, GameInfo[].class);
        return (Message<T>) games;
    }

    public Message<String> getRules(VirtualView virtualView, Void body) {
        return new Message<>("rules", "THESE ARE THE RULES OF THE DUEL");
    }
}
