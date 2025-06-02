package it.polimi.ingsw.psp52.view.client.pages;

import it.polimi.ingsw.psp52.view.client.pages.tui.*;
import it.polimi.ingsw.psp52.view.client.pages.tui.game.*;

import java.util.HashMap;
import java.util.Map;

public class PagesManager {
    private final boolean cli;

    private final Map<String, TUIPage> tuiPages = new HashMap<>();
    private final Map<String, Page> guiPages = new HashMap<>();

    private final ContainerPage containerPage;

    public PagesManager(boolean cli) {
        this.cli = cli;
        if (cli) {
            containerPage = new ContainerPage();
        }
        else {
            containerPage = null;
        }

        tuiPages.put("connect", new ConnectPage());
        tuiPages.put("access", new AccessPage());
        tuiPages.put("play", new PlayPage());
        tuiPages.put("lobby", new LobbyPage());
        tuiPages.put("game/before_start", new BeforeStartPage());
        tuiPages.put("game/ship_build", new ShipBuildPage());
        tuiPages.put("game/ship_fix", new ShipFixPage());
        tuiPages.put("game/ship_load", new ShipLoadPage());
        tuiPages.put("game/adventure_idle", new AdventureIdlePage());
        tuiPages.put("game/card_discovered", new CardDiscoveredPage());
        tuiPages.put("game/end_of_game", new EndOfGamePage());

        loadPage("connect", new HashMap<>());
    }

    public Page getCurrentPage() {
        if (cli) {
            return containerPage.getCurrentPage();
        }
        else {
            return null;
        }
    }

    public void loadPage(String pageName, Map<String, Object> params) {
        if (cli) {
            TUIPage pageToLoad = tuiPages.get(pageName);
            if (pageToLoad != null) {
                containerPage.setCurrentPage(pageToLoad);
                containerPage.setCommands(pageToLoad.getCommands());
                containerPage.getCurrentPage().render(params);
            }
        }
        else {
            // currentPage = guiPages.get(pageName);
        }
    }
}
