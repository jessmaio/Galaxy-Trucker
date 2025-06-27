package it.polimi.ingsw.psp52.controller.client.pages.gui.game.discover;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.controller.client.pages.gui.game.GuiGamePageController;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.cards.Card;
import it.polimi.ingsw.psp52.model.resources.Resource;
import it.polimi.ingsw.psp52.view.client.gui.cards.*;
import it.polimi.ingsw.psp52.view.client.gui.drawers.*;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import it.polimi.ingsw.psp52.view.messages.dto.ComponentChoice;
import it.polimi.ingsw.psp52.view.messages.dto.GameResults;
import it.polimi.ingsw.psp52.view.messages.dto.ResourceTransaction;
import javafx.animation.RotateTransition;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.transform.Rotate;
import javafx.util.Duration;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class CardDiscoveredController extends GuiGamePageController {
    @FXML private Label status_label;
    @FXML private Label diceResult;

    @FXML private ImageView boardIcon;
    @FXML private ImageView spaceshipIcon;
    @FXML private ImageView rocketIcon;
    @FXML private ImageView trashBinIcon;

    @FXML private GridPane spaceshipGridPane;
    @FXML private AnchorPane rocketsContainerPane;
    @FXML private TabPane otherPlayersTabPane;
    @FXML private StackPane cardDisplayed;

    @FXML private Button play_button;
    @FXML private Button play_IIbutton;

    @FXML private VBox buffersVBox;
    @FXML private HBox planetsHBox;
    private final ToggleGroup planetsToggleGroup = new ToggleGroup();

    private final CardDiscovered discovered = new CardDiscovered();

    private GuiBoardDrawer boardDrawer;
    private GuiComponentDrawer specificDrawer;
    private final GuiCardDrawer cardDrawer = new GuiCardDrawer();

    private int tempComponentTransactionSlotIndex = -1;
    private final int cardSize = 300;

    private int componentTransactionRow = -1;
    private int componentTransactionCol = -1;
    private int actualComponentTransactionSlotIndex = -1;
    private Resource selectedBufferResource = null;
    @FXML private TilePane grantedResourcesTilePane;
    @FXML private TilePane revokedResourcesTilePane;

    private ComponentChoice[] componentToActivate = null;
    private ResourceTransaction[] resourceTransactions = null;
    private int selectedPlanet = -1;

    @FXML
    public void initialize() {
        super.setContentRoot(this.contentRoot);
        setVisibility(play_button,false);
        setVisibility(play_IIbutton,false);
        setVisibility(trashBinIcon,false);
        setVisibility(buffersVBox,false);
        setVisibility(planetsHBox,false);

        planetSelection();
    }

    @Override
    public void loadWithParams(Map<String, Object> params) {
        discovered.setCurrentGameSerial(-1);
        if (params.containsKey("game")) {
            Game currentGame;
            try {
                currentGame = (Game) params.get("game");
            }
            catch (ClassCastException e) {
                return;
            }
            if (currentGame == null) {
                return;
            }
            discovered.setGame(currentGame);
            initializeGame();
            drawAll();
            playCard(discovered.getGame().getDiscoveredCard());
            Platform.runLater(() -> {
                if (discovered.getPlayer() != discovered.getGame().getTurn().getFirst()) {
                    status_label.setText("Wait for your Turn");
                } else {
                    status_label.setText("It's your Turn !");
                }
            });

        }
    }

    private void initializeGame() {
        initializeBoard(discovered.getGame().getLevel(), boardIcon);
        initializeSpaceship(discovered.getPlayer(), spaceshipIcon, spaceshipGridPane);
        initializeDeck(cardDisplayed);
        addSpaceshipClickListener(spaceshipGridPane);
        boardDrawer = new GuiBoardDrawer(discovered.getGame().getBoard().getPath(), discovered.getGame().getLevel(), rocketsContainerPane);
        addOtherPlayersSpaceships(discovered.getGame().getPlayers(), discovered.getPlayer(), otherPlayersTabPane);
        boardDrawer.drawPlayerRocket(rocketIcon, discovered.getPlayer().getColor());
        addTrashBinClickListener(trashBinIcon);
    }

    @Override
    protected void drawAll() {
        drawSpaceship(discovered.getPlayer().getSpaceship().getTiles(), spaceshipGridPane, 100, 100, true);
        drawOtherSpaceships();
        drawRocketsOnBoard(boardDrawer, discovered.getGame().getPlayers());
        if (discovered.getGame().getDiceValues()[0] != null) {
            diceResult.setText("Dice Result: " + Arrays.stream(discovered.getGame().getDiceValues()).toList());
        } else {
            diceResult.setText("");
        }
        drawResourcesBufferTilePane(grantedResourcesTilePane, discovered.getPlayer().getGrantedResources(), true);
        drawResourcesBufferTilePane(revokedResourcesTilePane, discovered.getPlayer().getRevokedResources(), false);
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

    @Override
    protected void addSpaceshipPaneClickListener(StackPane cellPane, int col, int row) {
        if (cellPane != null) {
            AtomicInteger clickCount = new AtomicInteger();
            cellPane.setOnMouseClicked(_ -> {
                if (discovered.getPlayer().getSpaceship().getTiles()[row][col] != null &&
                        discovered.getPlayer().getSpaceship().getTiles()[row][col].getComponent() != null) {
                    if(tempComponentTransactionSlotIndex != -1 &&
                            discovered.getPlayer().getPlayerPhase() == PlayerPhase.LOADING){
                        if(selectedBufferResource != null) {
                            status_label.setText("load granted " + discovered.getPlayer().getGrantedResources().indexOf(selectedBufferResource)
                                    + " to " + row + " " + col + " " + tempComponentTransactionSlotIndex);
                            discovered.loadResource(discovered.getPlayer().getGrantedResources().indexOf(selectedBufferResource), row, col, tempComponentTransactionSlotIndex);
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
                                status_label.setText("Selected Row: " + componentTransactionRow + " Col: " + componentTransactionCol + " Index: " + actualComponentTransactionSlotIndex);
                                trashBinIcon.setVisible(true);
                            }
                            else{
                                if(componentTransactionRow == row && componentTransactionCol == col
                                        && actualComponentTransactionSlotIndex == tempComponentTransactionSlotIndex){
                                    resourcePane.setStyle("");
                                    status_label.setText("De-selected Row: " + row + " Col: " + col);
                                    resetComponentSlotSelection();
                                    trashBinIcon.setVisible(false);
                                }
                                else if(resourcePane.getChildren().isEmpty()){
                                    StackPane movedFromResourcePane = (StackPane) cellPane.getChildren().get(actualComponentTransactionSlotIndex + 1);
                                    movedFromResourcePane.setStyle("");
                                    status_label.setText("move " + componentTransactionRow + " " + componentTransactionCol + " " + actualComponentTransactionSlotIndex
                                            + " to " + row + " " + col + " " + tempComponentTransactionSlotIndex);
                                    discovered.moveResource(componentTransactionRow, componentTransactionCol, actualComponentTransactionSlotIndex,
                                            row, col, tempComponentTransactionSlotIndex);
                                    resetComponentSlotSelection();
                                    trashBinIcon.setVisible(false);
                                    drawAll();
                                }
                            }
                        }
                        tempComponentTransactionSlotIndex = -1;
                    }else if(discovered.getPlayer().getPlayerPhase() == PlayerPhase.ACTIVATING){
                        clickCount.getAndIncrement();
                        if(clickCount.get() % 2 != 0){
                            discovered.activateComponent(row, col);
                        }else{
                            discovered.deactivateComponent(row, col);
                        }
                        drawAll();
                    }
                }
            });
        }
    }

    private void resetComponentSlotSelection(){
        componentTransactionRow = -1;
        componentTransactionCol = -1;
        actualComponentTransactionSlotIndex = -1;
    }

    private void addResourcePaneClickListener(StackPane cellPane, int index) {
        if (cellPane != null) {
            cellPane.setOnMouseClicked(_ -> {
                if(componentTransactionRow == -1 && componentTransactionCol == -1 && discovered.getPlayer().getPlayerPhase().equals(PlayerPhase.LOADING)){
                    if(selectedBufferResource == null) {
                        selectedBufferResource = discovered.getPlayer().getGrantedResources().get(index);
                        cellPane.setStyle("-fx-effect: dropshadow(gaussian, rgb(250, 0, 0), 5, 0.8, 0, 0)");
                        status_label.setText("Selected on granted, index: " + index);
                    }
                    else if(selectedBufferResource == discovered.getPlayer().getGrantedResources().get(index)){
                        selectedBufferResource = null;
                        cellPane.setStyle("");
                        status_label.setText("De-selected granted, index: " + index);
                    }
                }
            });
        }
    }

    private void addTrashBinClickListener(ImageView trashBinIcon){
        trashBinIcon.setOnMouseClicked(_ -> {
            status_label.setText("unload " + componentTransactionRow + " " + componentTransactionCol + " " + actualComponentTransactionSlotIndex
                    + " to revoked");
            discovered.revokeResource(componentTransactionRow, componentTransactionCol, actualComponentTransactionSlotIndex);
            resetAfterUnloadTransaction();
            drawAll();
        });
    }

    private void resetAfterUnloadTransaction(){
        StackPane resourceSlotPane = (StackPane) getGridPaneCell(spaceshipGridPane, componentTransactionRow, componentTransactionCol)
                .getChildren().get(actualComponentTransactionSlotIndex + 1);
        resourceSlotPane.setStyle("");
        resetComponentSlotSelection();
        tempComponentTransactionSlotIndex = -1;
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

    private void setSlotClickListener(StackPane resource, int index){
        resource.setOnMouseClicked(_ -> {
            tempComponentTransactionSlotIndex = index;
        });
    }

    private void drawOtherSpaceships() {
        for (Player player : discovered.getGame().getPlayers()) {
            GridPane spaceshipGridPane = getSpaceshipGridPaneFromTabPane(player, otherPlayersTabPane);
            if (spaceshipGridPane != null) {
                drawSpaceship(player.getSpaceship().getTiles(), spaceshipGridPane, 40, 40, false);
            }
        }
    }

    private void initializeDeck(StackPane pane) {
        pane.getChildren().clear();
        Card card = discovered.getGame().getDiscoveredCard();
        cardDrawer.drawCard(card, pane, cardSize, true);
    }

    private void drawDeck(Game game){
        if (discovered.getGame().getPiles().getFirst().getCards().getLast() == null){
            status_label.setText("No more cards in the deck");
            return;
        }
        Card card = discovered.getGame().getPiles().getFirst().getCards().getLast();

        // Rotation animation
        RotateTransition flipOut = new RotateTransition(Duration.millis(200), cardDisplayed);
        flipOut.setFromAngle(180);
        flipOut.setToAngle(90);
        flipOut.setAxis(Rotate.Y_AXIS);
        flipOut.setOnFinished(event -> {
            cardDisplayed.getChildren().clear();
            cardDrawer.drawCard(card, cardDisplayed, cardSize, false);
            RotateTransition flipIn = new RotateTransition(Duration.millis(200), cardDisplayed);
            flipIn.setFromAngle(90);
            flipIn.setToAngle(0);
            flipIn.setAxis(Rotate.Y_AXIS);
            flipIn.setOnFinished(e -> discovered.setGame(game));
            flipIn.play();
        });
        flipOut.play();
    }

    private void planetSelection(){
        int[] index = {0};
        planetsHBox.getChildren().stream()
                .filter(node -> node instanceof RadioButton)
                .map(node -> (RadioButton) node)
                .forEach(radioButton -> {
                    radioButton.setToggleGroup(planetsToggleGroup);
                    radioButton.setUserData(index[0]);
                    index[0]++;
                });

        planetsToggleGroup.selectedToggleProperty().addListener((observable, oldVal, newVal) -> {
            if (newVal != null) {
                selectedPlanet = (int) newVal.getUserData();
                status_label.setText("Selected Planet: " + (selectedPlanet + 1));
            } else {
                selectedPlanet = -1;
            }
        });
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
            if (game == null) return;
            if (discovered.needsUpdate(game.getSerial())) {
                if (game.getPhase() == GamePhase.ADVENTURE_IDLE) drawDeck(game);
                else {
                    discovered.setGame(game);
                    Platform.runLater(this::drawAll);
                }
            }
            Platform.runLater(() -> {
                if (discovered.getPlayer() != discovered.getGame().getTurn().getFirst()) {
                    status_label.setText("Wait for your Turn");
                    //setVisibility(play_button, false);
                    //setVisibility(play_IIbutton, false);
                } else {
                    status_label.setText("It's your Turn !");
                    playCard(discovered.getGame().getDiscoveredCard());
                }

            });
        }

        if (message.getType().equals(ServerMessageType.GAME_RESULTS.name())) {
            GameResults[] gameResults;
            try {
                gameResults = (GameResults[]) message.getBody();
                Map<String, Object> params = new HashMap<>();
                params.put("game_results", gameResults);
                ClientController.getInstance().getPagesManager().loadPage("game/" + GamePhase.END_OF_GAME.name().toLowerCase(), params);
            } catch (ClassCastException e) {
                System.out.println("Error set Game: " + e.getMessage());
            }
        }
    }

    private void playCard(Card card){
        CardAction action = CardActionFactory.factory(discovered.getPlayer().getPlayerPhase(), card);
        Platform.runLater(() -> {
            updateButton(play_button, action.getButtonLabel());
            updateButton(play_IIbutton, action.getIIButtonLabel());

            if (action instanceof LandingAction) {
                setVisibility(planetsHBox, true);
            } else if (action instanceof LoadingAction) {
                setVisibility(buffersVBox, true);
            } else {
                setVisibility(planetsHBox, false);
                planetsToggleGroup.selectToggle(null);
                selectedPlanet = -1;
            }
        });
    }

    private void updateButton(Button button, String label){
        boolean show = label != null && !label.isEmpty();
        setVisibility(button, show);
        if (show) {
            button.setText(label);
        }
    }

    @FXML
    private void playCardAction(ActionEvent event){
        Card card = discovered.getGame().getDiscoveredCard();
        PlayerPhase phase = discovered.getPlayer().getPlayerPhase();

        CardAction action = CardActionFactory.factory(phase, card);
        switch (action) {
            case ActivatingAction activatingAction when componentToActivate != null ->
                    activatingAction.setComponentToActivate(componentToActivate);
            case LoadingAction loadingAction when resourceTransactions != null ->
                    loadingAction.setResourceTransactions(resourceTransactions);
            case LandingAction landingAction when selectedPlanet != -1 ->
                    landingAction.setSelectedPlanet(selectedPlanet);
            default -> {}
        }

        Button playButton = (Button) event.getSource();
        if (playButton == play_button) {
            if(phase == PlayerPhase.LOADING){
                resourceTransactions = discovered.getTransactions().toArray(ResourceTransaction[]::new);
                ((LoadingAction)action).setResourceTransactions(resourceTransactions);
            }else if(phase == PlayerPhase.ACTIVATING){
                componentToActivate = discovered.getComponentChoices().toArray(ComponentChoice[]::new);
                ((ActivatingAction)action).setComponentToActivate(componentToActivate);
            }
            action.execute();
            playCard(discovered.getGame().getDiscoveredCard());
        } else if (playButton == play_IIbutton) {
            if(phase == PlayerPhase.LOADING){
                discovered.unloadResourceToGranted(componentTransactionRow, componentTransactionCol, actualComponentTransactionSlotIndex);
                resetAfterUnloadTransaction();
                drawAll();
            }else{
                action.executeII();
            }
            playCard(discovered.getGame().getDiscoveredCard());
        }
    }
}
