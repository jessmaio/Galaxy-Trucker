package it.polimi.ingsw.psp52.controller.client.pages.gui.game;

import it.polimi.ingsw.psp52.controller.client.pages.gui.GuiPageController;
import it.polimi.ingsw.psp52.model.BuildingTile;
import it.polimi.ingsw.psp52.model.GameLevel;
import it.polimi.ingsw.psp52.model.Player;
import it.polimi.ingsw.psp52.view.client.gui.drawers.GuiBoardDrawer;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

import java.util.List;
import java.util.Objects;

public abstract class GuiGamePageController extends GuiPageController {

    private ScrollPane createScrollPaneSpaceship(Player player, GridPane gridPane) {
        for(int i = 0; i < 5; i++){
            RowConstraints rowConstraints = new RowConstraints();
            rowConstraints.setPrefHeight(100);
            rowConstraints.setVgrow(Priority.SOMETIMES);
            gridPane.getRowConstraints().add(rowConstraints);
        }
        for(int i = 0; i < 7; i++){
            ColumnConstraints colConstraints = new ColumnConstraints();
            colConstraints.setPrefWidth(100);
            colConstraints.setHgrow(Priority.SOMETIMES);
            gridPane.getColumnConstraints().add(colConstraints);
        }
        gridPane.setPrefHeight(200);
        gridPane.setPrefWidth(280);

        AnchorPane anchorPane = new AnchorPane();

        ImageView imageView = new ImageView();
        imageView.setFitHeight(224);
        imageView.setFitWidth(304);
        imageView.setPreserveRatio(true);
        imageView.setPickOnBounds(true);
        imageView.setLayoutX(28);
        imageView.setLayoutY(10);
        initializeSpaceship(player, imageView, gridPane);

        anchorPane.getChildren().add(imageView);

        anchorPane.getChildren().add(gridPane);

        AnchorPane.setLeftAnchor(gridPane, 40.0);
        AnchorPane.setRightAnchor(gridPane, 40.0);
        AnchorPane.setTopAnchor(gridPane, 20.0);
        AnchorPane.setBottomAnchor(gridPane, 20.0);

        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setContent(anchorPane);
        return scrollPane;
    }

    protected void addOtherPlayersSpaceships(List<Player> allPlayers, Player currentPlayer, TabPane otherPlayersTabPane){
        for (Player player : allPlayers) {
            if (!player.equals(currentPlayer)) {
                Tab tab = new Tab();
                tab.setClosable(false);
                Label username = new Label(player.getUser().getDisplayUsername(10));
                Color color = Color.valueOf(player.getColor().toString().toLowerCase());
                if(color == Color.YELLOW){
                    color = Color.DARKGOLDENROD;
                }
                username.setTextFill(color);
                tab.setGraphic(username);
                tab.setContent(createScrollPaneSpaceship(player, new GridPane()));
                otherPlayersTabPane.getTabs().add(tab);
            }
        }
    }

    protected void initializeSpaceship(Player player, ImageView spaceshipIcon, GridPane spaceshipGridPane) {
        spaceshipIcon.setImage(new Image(Objects.requireNonNull(getClass()
                .getResourceAsStream("/images/" + player.getSpaceship().getIcon()))));
        spaceshipIcon.setSmooth(true);
        for (int i = 0; i < player.getSpaceship().getTiles().length; i++) {
            for (int j = 0; j < player.getSpaceship().getTiles()[0].length; j++) {
                if (player.getSpaceship().getTiles()[i][j] instanceof BuildingTile) {
                    StackPane stackPane = new StackPane();
                    spaceshipGridPane.add(stackPane, j, i);
                }
            }
        }
    }

    protected void initializeBoard(GameLevel gameLevel, ImageView boardIcon) {
        if (gameLevel.equals(GameLevel.TWO)) {
            boardIcon.setImage(new Image(Objects.requireNonNull(getClass()
                    .getResourceAsStream("/images/cardboard/cardboard-two.png"))));
        }
        else {
            boardIcon.setImage(new Image(Objects.requireNonNull(getClass()
                    .getResourceAsStream("/images/cardboard/cardboard-first_flight.png"))));
        }
        boardIcon.setSmooth(true);
    }

    protected StackPane getGridPaneCell(GridPane gridPane, int row, int column) {
        for (Node node : gridPane.getChildren()) {
            if (GridPane.getRowIndex(node) != null && GridPane.getColumnIndex(node) != null &&
                    GridPane.getRowIndex(node) == row && GridPane.getColumnIndex(node) == column) {
                return (StackPane) node;
            }
        }
        return null;
    }

    protected Tab findTabByName(TabPane tabPane, String tabName) {
        if (tabPane == null || tabName == null) {
            return null;
        }
        for (Tab tab : tabPane.getTabs()) {
            Label tabText = (Label) tab.getGraphic();
            if (tabName.equalsIgnoreCase(tabText.getText())) {
                return tab;
            }
        }
        return null;
    }

    protected GridPane getSpaceshipGridPaneFromTabPane(Player player, TabPane otherPlayersTabPane) {
        Tab tab = findTabByName(otherPlayersTabPane, player.getUser().getDisplayUsername(10));
        if (tab != null) {
            ScrollPane scrollPane = (ScrollPane) tab.getContent();
            AnchorPane anchorPane = (AnchorPane) scrollPane.getContent();
            return (GridPane) anchorPane.getChildren().get(1);
        }
        return null;
    }

    protected void addSpaceshipClickListener(GridPane spaceshipGridPane) {
        for (int row = 0; row < spaceshipGridPane.getRowCount(); row++) {
            for (int col = 0; col < spaceshipGridPane.getColumnCount(); col++) {
                StackPane cell = getGridPaneCell(spaceshipGridPane, row, col);
                if (cell != null) {
                    addSpaceshipPaneClickListener(cell, col, row);
                }
            }
        }
    }

    protected void drawRocketsOnBoard(GuiBoardDrawer boardDrawer, List<Player> players) {
        boardDrawer.drawAllRockets(players);
    }

    protected void addSpaceshipPaneClickListener(StackPane cellPane, int col, int row) {

    }

    protected void drawAll(){

    }

    protected void setVisibility(Node node, Boolean show){
        Platform.runLater(() -> {
            node.setVisible(show);
            node.setManaged(show);
        });
    }

}
