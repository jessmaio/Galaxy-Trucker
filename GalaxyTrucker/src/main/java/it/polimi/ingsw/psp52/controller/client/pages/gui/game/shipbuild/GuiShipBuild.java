package it.polimi.ingsw.psp52.controller.client.pages.gui.game.shipbuild;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.components.Component;
import it.polimi.ingsw.psp52.view.client.gui.drawers.GuiComponentDrawer;
import it.polimi.ingsw.psp52.view.client.gui.drawers.GuiComponentDrawerFactory;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.TilePane;

import java.util.Objects;

public class GuiShipBuild {
    private Game currentGame;
    private final TilePane componentsTilePane;
    private final ScrollPane componentsScrollPane;
    private final ImageView spaceshipIcon, boardIcon, rocketIcon;

    public GuiShipBuild(Game currentGame, TilePane componentsTilePane, ScrollPane componentsScrollPane,
                        ImageView spaceshipIcon, ImageView boardIcon, ImageView rocketIcon) {
        this.currentGame = currentGame;
        this.componentsTilePane = componentsTilePane;
        this.componentsScrollPane = componentsScrollPane;
        this.spaceshipIcon = spaceshipIcon;
        this.boardIcon = boardIcon;
        this.rocketIcon = rocketIcon;
    }

    public void updateGame(Game gameUpdate) {
        this.currentGame = gameUpdate;
    }

    public void loadIcons() {
        Player player = ClientController.getInstance().getUser().getPlayer();
        if (currentGame == null || player == null) return;

        GameLevel level = currentGame.getLevel();
        PlayerColor color = player.getColor();

        Image spaceship = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/cardboard/spaceship-" + level.name().toLowerCase() + ".jpg")));
        Image board = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/cardboard/cardboard-" + level.name().toLowerCase() + ".png")));
        Image rocket = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/rockets/" + color.name().toLowerCase() + "-rocket.png")));

        spaceshipIcon.setImage(spaceship);
        boardIcon.setImage(board);
        rocketIcon.setImage(rocket);
    }

    public void initializeComponentsTilePane() {
        componentsTilePane.setHgap(10);
        componentsTilePane.setVgap(10);
        componentsTilePane.setPadding(new Insets(20, 0, 20, 20));
        componentsTilePane.setOrientation(Orientation.HORIZONTAL);

        if (componentsScrollPane != null) {
            componentsScrollPane.widthProperty().addListener((_, _, newValue) -> {
                if (newValue != null && newValue.doubleValue() > 0) {
                    double availableWidth = newValue.doubleValue() - 40;
                    int numCol = (int) Math.floor(availableWidth / (100 + 10));
                    componentsTilePane.setPrefColumns(Math.max(1, numCol));
                }
            });
        }
    }

    public void loadComponents(Component[] availableComponents) {
        componentsTilePane.getChildren().clear();

        for (Component component : availableComponents) {
            GuiComponentDrawer drawer = GuiComponentDrawerFactory.factory(component);
            StackPane pane = new StackPane();
            drawer.drawComponent(component, pane, 100, 100);
            componentsTilePane.getChildren().add(pane);
        }
    }

}
