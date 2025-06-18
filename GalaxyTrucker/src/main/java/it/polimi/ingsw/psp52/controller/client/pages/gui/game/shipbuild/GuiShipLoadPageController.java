package it.polimi.ingsw.psp52.controller.client.pages.gui.game.shipbuild;

import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.components.Component;
import it.polimi.ingsw.psp52.model.resources.Resource;
import it.polimi.ingsw.psp52.view.client.gui.drawers.GuiBoardDrawer;
import it.polimi.ingsw.psp52.view.client.gui.drawers.GuiComponentDrawer;
import it.polimi.ingsw.psp52.view.client.gui.drawers.GuiComponentDrawerFactory;
import it.polimi.ingsw.psp52.view.client.gui.drawers.GuiResourceDrawer;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;

import java.util.List;
import java.util.Map;

public class GuiShipLoadPageController extends GuiGamePageController {
    private final GuiShipLoadPage shipLoad = new GuiShipLoadPage();

    @FXML private Label result;
    @FXML private BorderPane contentRoot;
    @FXML private TabPane generalTabPane;
    @FXML private VBox buffersVBox;
    @FXML private Button unload_button;
    @FXML private Button commit_button;

    @FXML private ImageView spaceshipIcon;
    @FXML private GridPane spaceshipGridPane;
    private Component selectedComponent = null;
    private int componentTransactionRow = -1;
    private int componentTransactionCol = -1;
    private int tempComponentTransactionSlotIndex = -1;
    private int actualComponentTransactionSlotIndex = -1;

    @FXML private TabPane otherPlayersTabPane;

    @FXML private ImageView boardIcon;
    @FXML private AnchorPane rocketsContainerPane;

    //buffers
    @FXML private TilePane grantedResourcesTilePane;
    @FXML private TilePane revokedResourcesTilePane;
    private Resource selectedBufferResource = null;

    //drawers
    private GuiComponentDrawer specificDrawer;
    private GuiBoardDrawer boardDrawer;

    private boolean toDoTransactions;

    @Override
    public void loadWithParams(Map<String, Object> params) {
        shipLoad.setCurrentGameSerial(-1);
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
            shipLoad.setGame(game);

            initializeBoard(shipLoad.getGame().getLevel(), boardIcon);
            initializeSpaceship(shipLoad.getPlayer(), spaceshipIcon, spaceshipGridPane);
            addSpaceshipClickListener(spaceshipGridPane);
            boardDrawer = new GuiBoardDrawer(shipLoad.getGame().getBoard().getPath(), shipLoad.getGame().getLevel(), rocketsContainerPane);
            addOtherPlayersSpaceships(shipLoad.getGame().getPlayers(), shipLoad.getPlayer(),otherPlayersTabPane);

            //toDoTransactions = !shipLoad.getPlayer().getGrantedResources().isEmpty() || !shipLoad.getPlayer().getRevokedResources().isEmpty();
            toDoTransactions = shipLoad.getPlayer().getPlayerPhase().equals(PlayerPhase.LOADING);
            if(toDoTransactions){
                initializeResourcesBufferTilePane(grantedResourcesTilePane, shipLoad.getPlayer().getGrantedResources(), 0);
                initializeResourcesBufferTilePane(revokedResourcesTilePane, shipLoad.getPlayer().getRevokedResources(), 1);
            }
            else{
                for(int i = 0; i < 2; i++){
                    buffersVBox.getChildren().removeFirst();
                }
                commit_button.setDisable(true);
            }
            unload_button.setDisable(true);
            drawAll();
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
            if (game != null && shipLoad.needsUpdate(game.getSerial())) {
                shipLoad.setGame(game);
                Platform.runLater(this::drawAll);
            }
        }
    }

    @FXML
    public void initialize() {
        super.setContentRoot(this.contentRoot);
    }
/*
    private ScrollPane createScrollPaneOtherPlayersSpaceships(){
        GridPane gridPane = new GridPane();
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
        initializeSpaceship(shipLoad.getPlayer(), imageView, gridPane);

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


    private void addOtherPlayersSpaceships(){
        for (Player player : shipLoad.getGame().getPlayers()) {
            if (!player.equals(shipLoad.getPlayer())) {
                Tab tab = new Tab();

                Label username = new Label(player.getUser().getDisplayUsername(10));
                username.setTextFill(Color.valueOf(player.getColor().toString().toLowerCase()));
                tab.setGraphic(username);

                tab.setContent(createScrollPaneOtherPlayersSpaceships());
                otherPlayersTabPane.getTabs().add(tab);
            }
        }
    }
 */
/*
    protected void initializeSpaceship(Player player, ImageView spaceshipIcon, GridPane spaceshipGridPane) {
        spaceshipIcon.setImage(new Image(Objects.requireNonNull(getClass()
                .getResourceAsStream("/images/" + player.getSpaceship().getIcon()))));
        for (int i = 0; i < player.getSpaceship().getTiles().length; i++) {
            for (int j = 0; j < player.getSpaceship().getTiles()[0].length; j++) {
                if (player.getSpaceship().getTiles()[i][j] instanceof BuildingTile) {
                    StackPane stackPane = new StackPane();
                    spaceshipGridPane.add(stackPane, j, i);
                }
            }
        }
    }
 */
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
    protected StackPane getGridPaneCell(GridPane gridPane, int row, int column) {
        for (Node node : gridPane.getChildren()) {
            if (GridPane.getRowIndex(node) != null && GridPane.getColumnIndex(node) != null &&
                    GridPane.getRowIndex(node) == row && GridPane.getColumnIndex(node) == column) {
                return (StackPane) node;
            }
        }
        return null;
    }
 */
    private void drawSpaceship(Tile[][] spaceshipTiles, GridPane spaceshipGridPane, double hComponent, double wComponent, boolean slotClickable) {
        if(spaceshipTiles != null && spaceshipGridPane != null) {
            for (int i = 0; i < spaceshipTiles.length; i++) {
                for (int j = 0; j < spaceshipTiles[i].length; j++) {
                    StackPane gridPaneCell = getGridPaneCell(spaceshipGridPane, i, j);
                    if(gridPaneCell != null){
                        specificDrawer = GuiComponentDrawerFactory.factory(spaceshipTiles[i][j].getComponent());
                        specificDrawer.drawComponent(spaceshipTiles[i][j].getComponent(), gridPaneCell, hComponent, wComponent, true);
                        if(slotClickable) {
                            //setting Resources Slots Click Listeners
                            if (gridPaneCell.getChildren().size() > 1) {
                                for (int index = 1; index < gridPaneCell.getChildren().size(); index++) {
                                    StackPane slot = (StackPane) gridPaneCell.getChildren().get(index);
                                    setSlotClickListener(slot, index - 1);
                                }
                            }
                        }
                    }
                }
            }
        }
    }
/*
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
 */
/*
    protected GridPane getSpaceshipGridPaneFromTabPane(Player player) {
        Tab tab = findTabByName(otherPlayersTabPane, player.getUser().getDisplayUsername(10));
        if (tab != null) {
            ScrollPane scrollPane = (ScrollPane) tab.getContent();
            AnchorPane anchorPane = (AnchorPane) scrollPane.getContent();
            return (GridPane) anchorPane.getChildren().get(1);
        }
        return null;
    }
     */
    private void drawOtherSpaceships() {
        for (Player player : shipLoad.getGame().getPlayers()) {
            GridPane spaceshipGridPane = getSpaceshipGridPaneFromTabPane(player, otherPlayersTabPane);
            if (spaceshipGridPane != null) {
                drawSpaceship(player.getSpaceship().getTiles(), spaceshipGridPane, 40, 40, false);
            }
        }
    }
/*
    private void drawRocketsOnBoard() {
        boardDrawer.drawAllRockets(shipLoad.getGame().getPlayers());
    }
*/
    private void initializeResourcesBufferTilePane(TilePane resourcesTilePane, List<Resource> resources, int paneToRemoveIndex){
        if(resourcesTilePane != null) {
            resourcesTilePane.setHgap(5);
            resourcesTilePane.setVgap(5);
            resourcesTilePane.setPadding(new Insets(5, 0, 5, 5));
            if(resources.isEmpty()){
                buffersVBox.getChildren().remove(paneToRemoveIndex);
            }
        }
    }

    private void drawResourcesBufferTilePane(TilePane resourcesTilePane, List<Resource> resources, boolean clickable) {
        if(resourcesTilePane != null && resources != null) {
            resourcesTilePane.getChildren().clear();
            for (int i = 0; i < resources.size(); i++) {
                StackPane stackPane = new StackPane();
                resourcesTilePane.getChildren().add(stackPane);
                GuiResourceDrawer.drawResource(resources.get(i), stackPane, 25, 25, false);
                if(clickable) {
                    addResourcePaneClickListener(stackPane, i);
                }
            }
        }
    }

    @Override
    protected void drawAll() {
        drawSpaceship(shipLoad.getPlayer().getSpaceship().getTiles(), spaceshipGridPane, 100, 100, true);
        drawResourcesBufferTilePane(grantedResourcesTilePane, shipLoad.getPlayer().getGrantedResources(), true);
        drawResourcesBufferTilePane(revokedResourcesTilePane, shipLoad.getPlayer().getRevokedResources(), false);
        drawOtherSpaceships();
        drawRocketsOnBoard(boardDrawer, shipLoad.getGame().getPlayers());
    }

    private void addResourcePaneClickListener(StackPane cellPane, int index) {
        if (cellPane != null) {
            cellPane.setOnMouseClicked(_ -> {
                if(selectedComponent == null){
                    if(selectedBufferResource == null) {
                        selectedBufferResource = shipLoad.getPlayer().getGrantedResources().get(index);
                        cellPane.setStyle("-fx-effect: dropshadow(gaussian, rgb(250, 0, 0), 5, 0.8, 0, 0)");
                        result.setText("Selected on granted, index: " + index);
                    }
                    else if(selectedBufferResource == shipLoad.getPlayer().getGrantedResources().get(index)){
                        selectedBufferResource = null;
                        cellPane.setStyle("");
                        result.setText("De-selected granted, index: " + index);
                    }
                }
            });
        }
    }

    @Override
    protected void addSpaceshipPaneClickListener(StackPane cellPane, int col, int row) {
        if (cellPane != null) {
            cellPane.setOnMouseClicked(_ -> {
                if (shipLoad.getPlayer().getSpaceship().getTiles()[row][col] != null &&
                        shipLoad.getPlayer().getSpaceship().getTiles()[row][col].getComponent() != null &&
                        tempComponentTransactionSlotIndex != -1 &&
                        toDoTransactions) {
                    if(selectedBufferResource != null) {
                        result.setText("load granted " + shipLoad.getPlayer().getGrantedResources().indexOf(selectedBufferResource)
                                + " to " + row + " " + col + " " + tempComponentTransactionSlotIndex);
                        //shipLoad.getPlayer().getGrantedResources().remove(selectedBufferResource);
                        selectedBufferResource = null;
                        drawAll();
                    }
                    else{
                        StackPane resourcePane = (StackPane) cellPane.getChildren().get(tempComponentTransactionSlotIndex + 1);
                        if(selectedComponent == null && !resourcePane.getChildren().isEmpty()) {
                            selectedComponent = shipLoad.getPlayer().getSpaceship().getTiles()[row][col].getComponent();
                            actualComponentTransactionSlotIndex = tempComponentTransactionSlotIndex;
                            resourcePane.setStyle("-fx-effect: dropshadow(gaussian, rgb(250, 0, 0), 5, 0.8, 0, 0)");
                            result.setText("Selected Row: " + row + " Col: " + col + " Index: " + actualComponentTransactionSlotIndex);
                            componentTransactionRow = row;
                            componentTransactionCol = col;
                            if(!shipLoad.getPlayer().getRevokedResources().isEmpty()) {
                                unload_button.setDisable(false);
                            }
                        }
                        else{
                            if(selectedComponent == shipLoad.getPlayer().getSpaceship().getTiles()[row][col].getComponent()
                                    && actualComponentTransactionSlotIndex == tempComponentTransactionSlotIndex){
                                cellPane.getChildren().get(actualComponentTransactionSlotIndex + 1).setStyle("");
                                selectedComponent = null;
                                componentTransactionRow = -1;
                                componentTransactionCol = -1;
                                actualComponentTransactionSlotIndex = -1;
                                result.setText("De-selected Row: " + row + " Col: " + col);
                            }
                            /*
                            else{
                                result.setText("move " + componentTransactionRow + " " + componentTransactionCol + " " + actualComponentTransactionSlotIndex
                                        + " to " + row + " " + col + " " + tempComponentTransactionSlotIndex);
                                selectedBufferResource = null;
                            }
                            */
                            if(!shipLoad.getPlayer().getRevokedResources().isEmpty()) {
                                unload_button.setDisable(true);
                            }
                        }
                    }
                    tempComponentTransactionSlotIndex = -1;
                }
            });
        }
    }

    private void setSlotClickListener(StackPane resource, int index){
        resource.setOnMouseClicked(_ -> {
            tempComponentTransactionSlotIndex = index;
        });
    }

    @FXML
    public void unload() {
        selectedComponent = null;
        componentTransactionRow = -1;
        componentTransactionCol = -1;
        actualComponentTransactionSlotIndex = -1;
        tempComponentTransactionSlotIndex = -1;
        result.setText("unload " + componentTransactionRow + " " + componentTransactionCol + " " + actualComponentTransactionSlotIndex
                + " to revoked");
    }

    @FXML
    public void commit() {
        result.setText("commit");
    }
}
