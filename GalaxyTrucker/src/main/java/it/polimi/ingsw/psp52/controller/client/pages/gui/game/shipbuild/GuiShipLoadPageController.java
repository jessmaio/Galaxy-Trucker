package it.polimi.ingsw.psp52.controller.client.pages.gui.game.shipbuild;

import it.polimi.ingsw.psp52.controller.client.pages.gui.game.GuiGamePageController;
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
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;

import java.util.List;
import java.util.Map;
import java.util.Objects;

public class GuiShipLoadPageController extends GuiGamePageController {
    private final GuiShipLoadPage shipLoad = new GuiShipLoadPage();

    @FXML private Label result;
    @FXML private BorderPane contentRoot;
    @FXML private TabPane generalTabPane;
    @FXML private VBox buffersVBox;
    @FXML private Button unload_button;
    @FXML private Button commit_button;
    @FXML private ImageView trashBinIcon;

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

            toDoTransactions = shipLoad.getPlayer().getPlayerPhase().equals(PlayerPhase.LOADING);
            if(toDoTransactions){
                initializeResourcesBufferTilePane(grantedResourcesTilePane, shipLoad.getPlayer().getGrantedResources(), 0);
                initializeResourcesBufferTilePane(revokedResourcesTilePane, shipLoad.getPlayer().getRevokedResources(), 1);
                drawTrashBin();
                addTrashBinClickListener(trashBinIcon);
            }
            else{
                for(int i = 0; i < 2; i++){
                    buffersVBox.getChildren().removeFirst();
                }
                commit_button.setDisable(true);
            }
            trashBinIcon.setVisible(false);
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
                Platform.runLater(() -> {
                    shipLoad.setGame(game);
                    drawAll();
                });
            }
        }
    }

    @FXML
    public void initialize() {
        super.setContentRoot(this.contentRoot);
    }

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

    private void drawOtherSpaceships() {
        for (Player player : shipLoad.getGame().getPlayers()) {
            GridPane spaceshipGridPane = getSpaceshipGridPaneFromTabPane(player, otherPlayersTabPane);
            if (spaceshipGridPane != null) {
                drawSpaceship(player.getSpaceship().getTiles(), spaceshipGridPane, 40, 40, false);
            }
        }
    }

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
            resourcesTilePane.setPrefColumns(resources.size());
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

    private void drawTrashBin(){
        trashBinIcon.setImage(new Image(Objects.requireNonNull(getClass()
                .getResourceAsStream("/images/assets/trash-bin.png"))));
    }

    private void resetComponentSlotSelection(){
        componentTransactionRow = -1;
        componentTransactionCol = -1;
        actualComponentTransactionSlotIndex = -1;
    }

    private void resetAfterUnloadTransaction(){
        StackPane resourceSlotPane = (StackPane) getGridPaneCell(spaceshipGridPane, componentTransactionRow, componentTransactionCol)
                .getChildren().get(actualComponentTransactionSlotIndex + 1);
        resourceSlotPane.setStyle("");
        resetComponentSlotSelection();
        tempComponentTransactionSlotIndex = -1;
        trashBinIcon.setVisible(false);
        unload_button.setDisable(true);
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
                if(componentTransactionRow == -1 && componentTransactionCol == -1 && toDoTransactions){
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
                        shipLoad.loadResource(shipLoad.getPlayer().getGrantedResources().indexOf(selectedBufferResource), row, col, tempComponentTransactionSlotIndex);
                        selectedBufferResource = null;
                        drawAll();
                    }
                    else{
                        StackPane resourcePane = (StackPane) cellPane.getChildren().get(tempComponentTransactionSlotIndex + 1);
                        if(componentTransactionRow == -1 && componentTransactionCol == -1 && !resourcePane.getChildren().isEmpty()) {
                            componentTransactionRow = row;
                            componentTransactionCol = col;
                            actualComponentTransactionSlotIndex = tempComponentTransactionSlotIndex;
                            resourcePane.setStyle("-fx-effect: dropshadow(gaussian, rgb(250, 0, 0), 5, 0.8, 0, 0)");
                            result.setText("Selected Row: " + componentTransactionRow + " Col: " + componentTransactionCol + " Index: " + actualComponentTransactionSlotIndex);
                            trashBinIcon.setVisible(true);
                            unload_button.setDisable(false);
                        }
                        else{
                            if(componentTransactionRow == row && componentTransactionCol == col
                                    && actualComponentTransactionSlotIndex == tempComponentTransactionSlotIndex){
                                resourcePane.setStyle("");
                                result.setText("De-selected Row: " + row + " Col: " + col);
                                resetComponentSlotSelection();
                                trashBinIcon.setVisible(false);
                                unload_button.setDisable(true);
                            }
                            else if(resourcePane.getChildren().isEmpty()){
                                StackPane movedFromResourcePane = (StackPane) cellPane.getChildren().get(actualComponentTransactionSlotIndex + 1);
                                movedFromResourcePane.setStyle("");
                                result.setText("move " + componentTransactionRow + " " + componentTransactionCol + " " + actualComponentTransactionSlotIndex
                                        + " to " + row + " " + col + " " + tempComponentTransactionSlotIndex);
                                shipLoad.moveResource(componentTransactionRow, componentTransactionCol, actualComponentTransactionSlotIndex,
                                        row, col, tempComponentTransactionSlotIndex);
                                resetComponentSlotSelection();
                                trashBinIcon.setVisible(false);
                                unload_button.setDisable(true);
                                drawAll();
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

    private void addTrashBinClickListener(ImageView trashBinIcon){
        trashBinIcon.setOnMouseClicked(_ -> {
            result.setText("unload " + componentTransactionRow + " " + componentTransactionCol + " " + actualComponentTransactionSlotIndex
                    + " to revoked");
            shipLoad.revokeResource(componentTransactionRow, componentTransactionCol, actualComponentTransactionSlotIndex);
            resetAfterUnloadTransaction();
            drawAll();
        });
    }

    @FXML
    public void unload() {
        result.setText("unload " + componentTransactionRow + " " + componentTransactionCol + " " + actualComponentTransactionSlotIndex
                + " to granted");
        shipLoad.unloadResourceToGranted(componentTransactionRow, componentTransactionCol, actualComponentTransactionSlotIndex);
        resetAfterUnloadTransaction();
        drawAll();
    }

    @FXML
    public void commit() {
        result.setText("commit");
        shipLoad.commit();
        toDoTransactions = false;
        if(grantedResourcesTilePane != null){
            grantedResourcesTilePane.setPrefColumns(1);
        }
        if(revokedResourcesTilePane != null){
            revokedResourcesTilePane.setPrefColumns(1);
        }
        commit_button.setDisable(true);
    }

    @FXML
    public void autoLoad() {
        shipLoad.autoloadResources();
    }
}
