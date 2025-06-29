package it.polimi.ingsw.psp52.view.client.pages;

import it.polimi.ingsw.psp52.controller.client.pages.gui.GuiPageController;
import it.polimi.ingsw.psp52.view.client.pages.tui.*;
import it.polimi.ingsw.psp52.view.client.pages.tui.game.*;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.text.Font;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class PagesManager {
    private final boolean cli;

    private ContainerPage containerPage;

    private Scene scene;

    private final Map<String, TUIPage> tuiPages = new HashMap<>();

    private Page currentPage;

    public PagesManager(boolean cli) {
        this.cli = cli;
        if (cli) {
            containerPage = new ContainerPage();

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
        }

        loadPage("connect", new HashMap<>());
    }

    public Scene getScene() {
        return scene;
    }

    public Page getCurrentPage() {
        return cli ? containerPage : currentPage;
    }

    public void setCurrentPage(Page p) {
        this.currentPage = p;
    }

    public void loadPage(String pageName, Map<String, Object> params) {
        if (params == null) {
            params = new HashMap<>();
        }
        if (cli) {
            TUIPage pageToLoad = tuiPages.get(pageName);
            if (pageToLoad != null) {
                containerPage.setCurrentPage(pageToLoad);
                containerPage.setCommands(pageToLoad.getCommands());
                pageToLoad.render(params);
            }
        }
        else {
            Map<String, Object> finalParams = params;
            if (scene == null) {
                try {
                    FXMLLoader loader = new FXMLLoader(
                            Objects.requireNonNull(getClass().getResource(
                                    "/it/polimi/ingsw/psp52/" + pageName + ".fxml"))
                    );
                    Parent newPage = loader.load();
                    Object ctrl = loader.getController();
                    if (ctrl instanceof GuiPageController guiPageController) {
                        this.currentPage = guiPageController;
                        guiPageController.loadWithParams(finalParams);
                        scene = new Scene(newPage);
                        Font.loadFont(Objects.requireNonNull(getClass().getResource("/style/fonts/OrgovanBrush.otf")).toExternalForm(), 12);
                        scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/style/style.css")).toExternalForm());
                        scene.setRoot(newPage);
                        guiPageController.updateBackgroundForScene(pageName);
                    }
                }
                catch (Exception e) {
                    System.out.println("Error loading page: " + pageName + " - " + e.getMessage());
                }
            }
            Platform.runLater(() -> {
                try {
                    FXMLLoader loader = new FXMLLoader(
                            Objects.requireNonNull(getClass().getResource(
                                    "/it/polimi/ingsw/psp52/" + pageName + ".fxml"))
                    );
                    Parent newPage = loader.load();
                    Object ctrl = loader.getController();
                    if (ctrl instanceof GuiPageController guiPageController) {
                        this.currentPage = guiPageController;
                        guiPageController.loadWithParams(finalParams);
                        scene.setRoot(newPage);
                        guiPageController.updateBackgroundForScene(pageName);
                    }
                }
                catch (Exception e) {
                    System.out.println("Error loading page: " + pageName + " - " + e.getMessage());
                }
            });
        }
    }
}
