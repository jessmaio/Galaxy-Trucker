package it.polimi.ingsw.psp52.view.client.pages.tui;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.util.console.ConsoleUtils;
import it.polimi.ingsw.psp52.view.messages.Message;

import java.util.HashMap;
import java.util.Map;

public class PlayPage extends TUIPage {
    public PlayPage() {
        super();
        commands.put("play", this::play);
        commands.put("rules", this::rules);
    }

    @Override
    public void renderSpecific(Map<String, Object> params) {
        ConsoleUtils.printTo("""
                GALAXY TRUCKER
                
                Play
                """, 1, 1);
    }

    @Override
    public void forwardMessage(Message<?> message) {

    }

    private boolean play(String[] args) {
        ClientController.getInstance().getClientView().sendMessage(new Message<>("play", null));
        ClientController.getInstance().getPagesManager().loadPage("lobby", new HashMap<>());
        return true;
    }

    private boolean rules(String[] args) {
        return false;
    }
}
