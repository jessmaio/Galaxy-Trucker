package it.polimi.ingsw.psp52.controller.client.pages.gui.game.shipbuild;

import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.view.client.gui.drawers.GuiBoardDrawer;
import it.polimi.ingsw.psp52.view.client.gui.drawers.GuiComponentDrawer;
import it.polimi.ingsw.psp52.view.client.gui.drawers.GuiComponentDrawerFactory;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class GuiShipFixPageController extends GuiGamePageController {
    private final GuiShipFixPage shipFix = new GuiShipFixPage();

    @FXML private BorderPane contentRoot;
    @FXML private TabPane generalTabPane;
    @FXML private Label result;

    @FXML private ImageView boardIcon;
    @FXML private ImageView rocketIcon;

    @FXML private AnchorPane rocketsContainerPane;

    @FXML private Button choose_button;

    private final List<GridPane> spaceshipsGridPanes = new ArrayList<>();
    private GridPane mainSpaceshipsGridPane = null;

    private int selectedSpaceshipIndex = 0;

    private int oldSpaceshipPiecesSize;

    private GuiComponentDrawer specificDrawer;
    private GuiBoardDrawer boardDrawer;

    @Override
    public void loadWithParams(Map<String, Object> params) {
        shipFix.setCurrentGameSerial(-1);
        if (params.containsKey("game")) {
            Game game;
            try {
                game = (Game) params.get("game");
            }
            catch (ClassCastException e) {
                return;
            }
            if (game == null) {
                return;
            }
            shipFix.setGame(game);

            if(shipFix.getPlayer().getSpaceshipPieces().size() > 1){
                addSpaceshipPiecesTabs(shipFix.getPlayer().getSpaceshipPieces());
            }
            else{
                addMainSpaceshipTab();
                generalTabPane.getSelectionModel().select(1);
                choose_button.setDisable(true);
                addSpaceshipClickListener(mainSpaceshipsGridPane);
            }

            initializeBoard(shipFix.getGame().getLevel(), boardIcon);
            boardDrawer = new GuiBoardDrawer(shipFix.getGame().getBoard().getPath(), shipFix.getGame().getLevel(), rocketsContainerPane);

            boardDrawer.drawPlayerRocket(rocketIcon, shipFix.getPlayer().getColor());
            addRocketClickListener(rocketIcon);
            addTabsListeners();
            drawAll();
            if(shipFix.getPlayer().getPosition() != -1){
                rocketIcon.setVisible(false);
            }
            generalTabPane.getSelectionModel().select(1);
            oldSpaceshipPiecesSize = shipFix.getPlayer().getSpaceshipPieces().size();
        }
    }

    @Override
    public void forwardMessage(Message<?> message) {
        if (message.getType().equals(ServerMessageType.GAME_MODEL.name())) {
            Game game;
            try {
                game = (Game) message.getBody();
            }
            catch (ClassCastException e) {
                return;
            }
            if (game != null && shipFix.needsUpdate(game.getSerial())) {
                shipFix.setGame(game);
                //reload shipFixPage
                if(shipFix.getPlayer().getSpaceshipPieces().size() > oldSpaceshipPiecesSize){
                    shipFix.setForcedGame(game);
                }
                Platform.runLater(this::drawAll);
            }
        }
    }

    @FXML
    public void initialize() {
        super.setContentRoot(this.contentRoot);
    }

    private void initializeSpecificSpaceship(Spaceship spaceship, ImageView spaceshipIcon, GridPane spaceshipGridPane) {
        spaceshipIcon.setImage(new Image(Objects.requireNonNull(getClass()
                .getResourceAsStream("/images/" + spaceship.getIcon()))));
        for (int i = 0; i < spaceship.getTiles().length; i++) {
            for (int j = 0; j < spaceship.getTiles()[0].length; j++) {
                if (spaceship.getTiles()[i][j] instanceof BuildingTile) {
                    StackPane stackPane = new StackPane();
                    spaceshipGridPane.add(stackPane, j, i);
                }
            }
        }
    }

    private ScrollPane createScrollPaneSpaceships(Spaceship spaceship, GridPane gridPane) {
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
        gridPane.setPrefHeight(500);
        gridPane.setPrefWidth(700);

        AnchorPane anchorPane = new AnchorPane();

        ImageView imageView = new ImageView();
        imageView.setFitHeight(550);
        imageView.setFitWidth(833);
        imageView.setPreserveRatio(true);
        imageView.setPickOnBounds(true);
        imageView.setLayoutX(82);
        imageView.setLayoutY(71);
        initializeSpecificSpaceship(spaceship, imageView, gridPane);

        anchorPane.getChildren().add(imageView);

        anchorPane.getChildren().add(gridPane);

        AnchorPane.setLeftAnchor(gridPane, 112.0);
        AnchorPane.setTopAnchor(gridPane, 95.0);

        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setContent(anchorPane);
        return scrollPane;
    }
/*
    protected void initializeBoard(GameLevel gameLevel, ImageView boardIcon) {
        if (gameLevel.equals(GameLevel.TWO)) {
            boardIcon.setImage(new Image(Objects.requireNonNull(getClass()
                    .getResourceAsStream("/images/cardboard/cardboard-two.png"))));
        }
        else {
            boardIcon.setImage(new Image(Objects.requireNonNull(getClass()
                    .getResourceAsStream("/images/cardboard/cardboard-first_flight.png"))));
        }
    }
 */
/*
    private StackPane getGridPaneCell(GridPane gridPane, int row, int column) {
        for (Node node : gridPane.getChildren()) {
            if (GridPane.getRowIndex(node) != null && GridPane.getColumnIndex(node) != null &&
                    GridPane.getRowIndex(node) == row && GridPane.getColumnIndex(node) == column) {
                return (StackPane) node;
            }
        }
        return null;
    }
*/
    private void drawSpaceship(Tile[][] spaceshipTiles, GridPane spaceshipGridPane) {
        if(spaceshipGridPane != null && spaceshipTiles != null) {
            for(int i = 0; i < spaceshipTiles.length; i++){
                for(int j = 0; j < spaceshipTiles[i].length; j++){
                    StackPane gridPaneCell = getGridPaneCell(spaceshipGridPane, i, j);
                    if(gridPaneCell != null){
                        specificDrawer = GuiComponentDrawerFactory.factory(spaceshipTiles[i][j].getComponent());
                        specificDrawer.drawComponent(spaceshipTiles[i][j].getComponent(), gridPaneCell, 100, 100, spaceshipTiles[i][j].isValid());
                    }
                }
            }
        }
    }

    private void addSpaceshipPiecesTabs(List<Spaceship> spaceships) {
        for (int i = 0; i < spaceships.size(); i++) {
            Tab tab = new Tab();
            tab.setText("Spaceship " + (i + 1));
            GridPane spaceshipGridPane = new GridPane();
            tab.setContent(createScrollPaneSpaceships(spaceships.get(i), spaceshipGridPane));
            spaceshipsGridPanes.add(spaceshipGridPane);
            generalTabPane.getTabs().add(tab);
        }
    }

    private void drawSpaceshipPieces(List<Spaceship> spaceships) {
        if(!spaceshipsGridPanes.isEmpty() && spaceships != null) {
            for (int i = 0; i < spaceships.size(); i++) {
                drawSpaceship(spaceships.get(i).getTiles(), spaceshipsGridPanes.get(i));
            }
        }
    }

    private void clearSpaceshipPiecesTabs() {
        for(int i = 0; i < shipFix.getPlayer().getSpaceshipPieces().size(); i++){
            generalTabPane.getTabs().removeLast();
        }
    }

    private void addMainSpaceshipTab(){
        Tab tab = new Tab();
        tab.setText("Spaceship");
        GridPane spaceshipGridPane = new GridPane();
        tab.setContent(createScrollPaneSpaceships(shipFix.getPlayer().getSpaceship(), spaceshipGridPane));
        mainSpaceshipsGridPane = spaceshipGridPane;
        spaceshipsGridPanes.clear();
        generalTabPane.getTabs().add(tab);
    }

    private void drawMainSpaceship(){
        drawSpaceship(shipFix.getPlayer().getSpaceship().getTiles(), mainSpaceshipsGridPane);
    }
/*
    private void drawRocketsOnBoard() {
        boardDrawer.drawAllRockets(shipFix.getGame().getPlayers());
    }
*/
    @Override
    protected void drawAll() {
        drawSpaceshipPieces(shipFix.getPlayer().getSpaceshipPieces());
        drawMainSpaceship();
        drawRocketsOnBoard(boardDrawer, shipFix.getGame().getPlayers());
    }

    private void addRocketClickListener(ImageView rocket) {
        rocket.setOnMouseClicked(_ -> {
            if (shipFix.getPlayer().getPosition() == -1) {
                shipFix.placeRocket();
                if(shipFix.getPlayer().getPosition() != -1){
                    rocketIcon.setVisible(false);
                }
            }
        });
    }

    @Override
    protected void addSpaceshipPaneClickListener(StackPane cellPane, int col, int row) {
        if (cellPane != null) {
            cellPane.setOnMouseClicked(_ -> {
                if (shipFix.getPlayer().getPosition() == -1) {
                    if (shipFix.getPlayer().getSpaceship().getTiles()[row][col] != null &&
                            shipFix.getPlayer().getSpaceship().getTiles()[row][col].getComponent() != null) {
                        //result.setText("Row: " + row + " Col: " + col);
                        //result.setText("Row: " + row + " Col: " + col + " Index: " + componentSlotIndex);
                        shipFix.discardComponent(row, col);
                    }
                }
            });
        }
    }

    private void addTabsListeners(){
        generalTabPane.getSelectionModel().selectedIndexProperty().addListener((_, _, newValue) -> {
            selectedSpaceshipIndex = newValue.intValue();
        });
    }

    public void chooseSpaceship() {
        if(selectedSpaceshipIndex > 0) {
            int selectedIndex = selectedSpaceshipIndex - 1;
            clearSpaceshipPiecesTabs();
            shipFix.chooseSpaceship(selectedIndex);
            addMainSpaceshipTab();
            generalTabPane.getSelectionModel().select(1);
            choose_button.setDisable(true);
            addSpaceshipClickListener(mainSpaceshipsGridPane);
            oldSpaceshipPiecesSize = 1;
        }
    }
}
