package it.polimi.ingsw.psp52.view.client.pages;

import it.polimi.ingsw.psp52.view.client.pages.tui.*;
import it.polimi.ingsw.psp52.view.client.pages.tui.game.BeforeStartPage;

import java.util.HashMap;
import java.util.Map;

public class PagesManager {
    private final boolean cli;

    private final Map<String, TUIPage> tuiPages = new HashMap<>();
    private final Map<String, Page> guiPages = new HashMap<>();

    private Page currentPage;

    public PagesManager(boolean cli) {
        this.cli = cli;

        tuiPages.put("connect", new ConnectPage());
        tuiPages.put("access", new AccessPage());
        tuiPages.put("play", new PlayPage());
        tuiPages.put("lobby", new LobbyPage());
        tuiPages.put("game/before_start", new BeforeStartPage());

        loadPage("connect", new HashMap<>());
    }

    public Page getCurrentPage() {
        return currentPage;
    }

    public void loadPage(String pageName, Map<String, Object> params) {
        if (cli) {
            TUIPage pageToLoad = tuiPages.get(pageName);
            if (pageToLoad != null) {
                if (currentPage != null) {
                    currentPage.stopControllerLoop();
                }
                currentPage = pageToLoad;
                pageToLoad.render(params);
            }
        }
        else {
            currentPage = guiPages.get(pageName);
        }
    }
}
