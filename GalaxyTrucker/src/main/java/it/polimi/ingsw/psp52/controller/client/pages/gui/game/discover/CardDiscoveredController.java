package it.polimi.ingsw.psp52.controller.client.pages.gui.game.discover;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.controller.client.pages.gui.game.GuiGamePageController;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.CannonVisitor;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.EngineVisitor;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.ShieldVisitor;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.cards.Card;
import it.polimi.ingsw.psp52.model.cards.PlanetsCard;
import it.polimi.ingsw.psp52.model.components.Cannon;
import it.polimi.ingsw.psp52.model.components.Component;
import it.polimi.ingsw.psp52.model.components.Engine;
import it.polimi.ingsw.psp52.model.components.Shield;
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
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.transform.Rotate;
import javafx.util.Duration;

import java.util.*;

public class CardDiscoveredController extends GuiGamePageController {
    @FXML private Label status_label;

    @FXML private StackPane dice1Pane;
    @FXML private StackPane dice2Pane;
    @FXML private GridPane statsGridPane;
    @FXML private Label playerName;
    @FXML private TabPane generalTabPane;
    @FXML private Button autoload_button;
    private final Tab fixTab = new Tab("Fix");

    //shipFix
    private final List<GridPane> spaceshipsGridPanes = new ArrayList<>();
    private int selectedSpaceshipIndex = 0;
    private boolean notAdded = true;

    @FXML private ImageView boardIcon;
    @FXML private ImageView spaceshipIcon;
    @FXML private ImageView trashBinIcon;

    @FXML private GridPane spaceshipGridPane;
    @FXML private AnchorPane rocketsContainerPane;
    @FXML private TabPane otherPlayersTabPane;
    @FXML private StackPane cardDisplayed;

    @FXML private Button play_button;
    @FXML private Button play_IIbutton;

    @FXML private HBox buffersHBox;
    @FXML private HBox diceHBox;
    @FXML private HBox planetsHBox;
    private final ToggleGroup planetsToggleGroup = new ToggleGroup();

    @FXML private AnchorPane creditsAnchorPane;

    private final CardDiscovered discovered = new CardDiscovered();

    private GuiBoardDrawer boardDrawer;
    private final GuiCardDrawer cardDrawer = new GuiCardDrawer();

    private int tempComponentTransactionSlotIndex = -1;
    private final int cardSize = 270;

    private int componentTransactionRow = -1;
    private int componentTransactionCol = -1;
    private int actualComponentTransactionSlotIndex = -1;
    private Resource selectedBufferResource = null;
    @FXML private TilePane grantedResourcesTilePane;
    @FXML private TilePane revokedResourcesTilePane;
    @FXML private ScrollPane grantedScrollPane;
    @FXML private ScrollPane revokedScrollPane;

    private int selectedPlanet = -1;
    private int planetCount = 0;

    @FXML
    public void initialize() {
        super.setContentRoot(this.contentRoot);
        setVisibility(play_button,false);
        setVisibility(play_IIbutton,false);
        autoload_button.setVisible(false);
        trashBinIcon.setVisible(false);
        setVisibility(buffersHBox,false);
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
            for(Node node : planetsHBox.getChildren()){
                setVisibility(node, true);
            }
            drawAll();
            if (!discovered.getPlayer().hasAbandoned()) playCard(discovered.getGame().getDiscoveredCard());

            Platform.runLater(() -> {
                if (discovered.getPlayer().getPlayerPhase() == PlayerPhase.WAITING) {
                    status_label.setText("Wait for your Turn");
                    status_label.setTextFill(Color.RED);
                } else if (discovered.getPlayer().hasAbandoned()) {
                    status_label.setText("You've abandoned the trip: wait until it's finished");
                    status_label.setTextFill(Color.RED);
                }else {
                    status_label.setText("It's your Turn !");
                    status_label.setTextFill(Color.GREEN);
                }
            });

        }
    }

    private void drawSpaceshipPieces(List<Spaceship> spaceships) {
        if(!spaceshipsGridPanes.isEmpty() && spaceships != null) {
            for (int i = 0; i < spaceships.size(); i++) {
                drawSpaceship(spaceships.get(i).getTiles(), spaceshipsGridPanes.get(i), 100, 100, true);
            }
        }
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

    private void addSpaceshipPiecesTabs(List<Spaceship> spaceships, TabPane tabPane) {
        for (int i = 0; i < spaceships.size(); i++) {
            Tab tab = new Tab();
            tab.setClosable(false);
            tab.setText("Ship " + (i + 1));
            GridPane spaceshipGridPane = new GridPane();
            tab.setContent(createScrollPaneSpaceships(spaceships.get(i), spaceshipGridPane));
            spaceshipsGridPanes.add(spaceshipGridPane);
            tabPane.getTabs().add(tab);
        }
    }

    private void addShipFixTabPane(){
        TabPane tabPane = new TabPane();
        addSpaceshipPiecesTabs(discovered.getPlayer().getSpaceshipPieces(), tabPane);
        tabPane.getSelectionModel().selectedIndexProperty().addListener((_, _, newValue) -> {
            selectedSpaceshipIndex = newValue.intValue();
        });
        fixTab.setContent(tabPane);
        generalTabPane.getTabs().add(fixTab);
    }

    private void updatePlanetsSelection(){
        if(discovered.getPlayer().getPlayerPhase() == PlayerPhase.LANDING){
            try{
                PlanetsCard planetsCard = (PlanetsCard) discovered.getGame().getDiscoveredCard();
                int planetsNumber = planetsCard.getPlanets().size();
                for(int i = 3; i > planetsNumber - 1; i--){
                    setVisibility(planetsHBox.getChildren().get(i), false);
                }
            }catch (ClassCastException e){
                //do nothing
            }
        }
    }

    private void initializeGame() {
        initializeBoard(discovered.getGame().getLevel(), boardIcon);
        initializeSpaceship(discovered.getPlayer(), spaceshipIcon, spaceshipGridPane);
        initializeDeck(cardDisplayed);
        addSpaceshipClickListener(spaceshipGridPane);
        boardDrawer = new GuiBoardDrawer(discovered.getGame().getBoard().getPath(), discovered.getGame().getLevel(), rocketsContainerPane);
        addOtherPlayersSpaceships(discovered.getGame().getPlayers(), discovered.getPlayer(), otherPlayersTabPane);
        playerName.setText(discovered.getPlayer().getUser().getDisplayUsername(10));
        Color color = Color.valueOf(discovered.getPlayer().getColor().toString().toLowerCase());
        if(color == Color.YELLOW){
            color = Color.DARKGOLDENROD;
        }
        playerName.setTextFill(color);
        addTrashBinClickListener(trashBinIcon);
    }

    @Override
    protected void drawAll() {
        drawSpaceship(discovered.getPlayer().getSpaceship().getTiles(), spaceshipGridPane, 100, 100, true);
        drawOtherSpaceships();
        drawRocketsOnBoard(boardDrawer, discovered.getGame().getPlayers());
        DiceDrawer.drawDices(dice1Pane, dice2Pane, discovered.getGame().getDiceValues());
        drawResourcesBufferTilePane(grantedResourcesTilePane, discovered.getPlayer().getGrantedResources(), true);
        drawResourcesBufferTilePane(revokedResourcesTilePane, discovered.getPlayer().getRevokedResources(), false);
        CreditDrawer.drawCredits(creditsAnchorPane, discovered.getPlayer().getCredits());
        GuiStatsDrawer.drawStats(statsGridPane, discovered.getGame().getActivePlayers());
        if(discovered.getPlayer().getPlayerPhase() == PlayerPhase.WAITING || discovered.getPlayer().hasAbandoned()){
            play_button.setDisable(true);
            play_IIbutton.setDisable(true);
        }else if(discovered.getPlayer().getPlayerPhase() == PlayerPhase.ACTIVATING){
            if (!discovered.getComponentChoices().isEmpty()) {
                play_button.setDisable(false);
            }else{
                play_button.setDisable(true);
            }
            play_IIbutton.setDisable(false);
        }else{
            play_button.setDisable(false);
            play_IIbutton.setDisable(false);
        }
    }

    private void drawSpaceship(Tile[][] spaceshipTiles, GridPane spaceshipGridPane, double hComponent, double wComponent, boolean slotClickable) {
        if(spaceshipTiles != null && spaceshipGridPane != null) {
            for (int i = 0; i < spaceshipTiles.length; i++) {
                for (int j = 0; j < spaceshipTiles[i].length; j++) {
                    StackPane gridPaneCell = getGridPaneCell(spaceshipGridPane, i, j);
                    if(gridPaneCell != null){
                        GuiComponentDrawer specificDrawer = GuiComponentDrawerFactory.factory(spaceshipTiles[i][j].getComponent());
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
            cellPane.setOnMouseClicked(_ -> {
                if (discovered.getPlayer().getSpaceship().getTiles()[row][col] != null &&
                        discovered.getPlayer().getSpaceship().getTiles()[row][col].getComponent() != null) {
                    if(tempComponentTransactionSlotIndex != -1 &&
                            discovered.getPlayer().getPlayerPhase() == PlayerPhase.LOADING){
                        if(selectedBufferResource != null) {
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
                                trashBinIcon.setVisible(true);
                            }
                            else{
                                if(componentTransactionRow == row && componentTransactionCol == col
                                        && actualComponentTransactionSlotIndex == tempComponentTransactionSlotIndex){
                                    resourcePane.setStyle("");
                                    resetComponentSlotSelection();
                                    trashBinIcon.setVisible(false);
                                }
                                else if(resourcePane.getChildren().isEmpty()){
                                    StackPane movedFromResourcePane = (StackPane) cellPane.getChildren().get(actualComponentTransactionSlotIndex + 1);
                                    movedFromResourcePane.setStyle("");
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
                        Component component = discovered.getPlayer().getSpaceship()
                                .getTiles()[row][col].getComponent();
                        boolean isActive = false;
                        boolean validActivation = false;
                        if (new CannonVisitor().visit(component)) {
                            isActive = ((Cannon) component).isActive();
                            validActivation = true;
                        }
                        else if (new EngineVisitor().visit(component)) {
                            isActive = ((Engine) component).isActive();
                            validActivation = true;
                        }
                        else if (new ShieldVisitor().visit(component)) {
                            isActive = ((Shield) component).isActive();
                            validActivation = true;
                        }
                        if(validActivation){
                            if(!isActive){
                                discovered.activateComponent(row, col);
                            }else{
                                discovered.deactivateComponent(row, col);
                            }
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
                    }
                    else if(selectedBufferResource == discovered.getPlayer().getGrantedResources().get(index)){
                        selectedBufferResource = null;
                        cellPane.setStyle("");
                    }
                }
            });
        }
    }

    private void addTrashBinClickListener(ImageView trashBinIcon){
        trashBinIcon.setOnMouseClicked(_ -> {
            discovered.revokeResource(componentTransactionRow, componentTransactionCol, actualComponentTransactionSlotIndex);
            resetAfterUnloadTransaction();
            trashBinIcon.setVisible(false);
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
            status_label.setTextFill(Color.BLACK);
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
                    Platform.runLater(() -> {
                        discovered.setGame(game);
                        drawAll();
                    });
                }
            }
            Platform.runLater(() -> {
                autoload_button.setVisible(discovered.getPlayer().getPlayerPhase() == PlayerPhase.LOADING);

                if(discovered.getPlayer().getPlayerPhase() == PlayerPhase.SPACESHIP){
                    if(notAdded){
                        notAdded = false;
                        splitSpaceship();
                        playCard(discovered.getGame().getDiscoveredCard());
                    }
                }else{
                    notAdded = true;
                    spaceshipFixed();
                    if (discovered.getPlayer().getPlayerPhase() == PlayerPhase.WAITING) {
                        status_label.setText("Wait for your Turn");
                        status_label.setTextFill(Color.RED);
                    } else if (discovered.getPlayer().hasAbandoned()) {
                        status_label.setText("You've abandoned the trip: wait until it's finished");
                        status_label.setTextFill(Color.RED);
                    } else {
                        status_label.setText("It's your Turn !");
                        status_label.setTextFill(Color.GREEN);
                        playCard(discovered.getGame().getDiscoveredCard());
                    }
                }
            });
        }

        if (message.getType().equals(ServerMessageType.GAME_RESULTS.name())) {
            GameResults[] gameResults;
            try {
                gameResults = (GameResults[]) message.getBody();
                Map<String, Object> params = new HashMap<>();
                params.put("game_results", gameResults);
                Platform.runLater(() -> {
                    ClientController.getInstance().getPagesManager().loadPage("game/" + GamePhase.END_OF_GAME.name().toLowerCase(), params);
                });
            } catch (ClassCastException e) {
                System.out.println("Error set Game: " + e.getMessage());
            }
        }
    }

    private void splitSpaceship(){
        addShipFixTabPane();
        drawSpaceshipPieces(discovered.getPlayer().getSpaceshipPieces());
        status_label.setText("Choose your spaceship");
        status_label.setTextFill(Color.RED);
        spaceshipGridPane.setVisible(false);
        spaceshipIcon.setVisible(false);
        generalTabPane.getSelectionModel().selectLast();
    }

    private void spaceshipFixed(){
        spaceshipGridPane.setVisible(true);
        spaceshipIcon.setVisible(true);
        generalTabPane.getTabs().remove(fixTab);
    }

    private void playCard(Card card){
        CardAction action = CardActionFactory.factory(discovered.getPlayer().getPlayerPhase(), card);
        Platform.runLater(() -> updateUI(action));
    }

    private void updateUI(CardAction action) {
        updateButton(play_button, action.getButtonLabel());
        updateButton(play_IIbutton, action.getIIButtonLabel());
        setVisibility(planetsHBox, false);
        setVisibility(trashBinIcon, false);
        setVisibility(buffersHBox, false);
        planetsToggleGroup.selectToggle(null);
        selectedPlanet = -1;

        switch (action) {
            case LoadingAction _ -> {
                boolean hasGranted = !discovered.getPlayer().getGrantedResources().isEmpty();
                boolean hasRevoked = !discovered.getPlayer().getRevokedResources().isEmpty();
                setVisibility(buffersHBox, hasGranted || hasRevoked);
                setVisibility(grantedScrollPane, hasGranted);
                setVisibility(revokedScrollPane, hasRevoked);
                setVisibility(trashBinIcon, hasRevoked);
            }
            case LandingAction landingAction -> {
                planetCount = landingAction.getPlanetCount();
                planetsHBox.getChildren().clear();
                for (int i = 0; i < planetCount; i++) {
                    RadioButton radioButton = new RadioButton("Planet " + (i + 1));
                    radioButton.setUserData(i);
                    planetsHBox.getChildren().add(radioButton);
                }
                planetSelection();
                setVisibility(planetsHBox, true);
            }
            case ThrowingAction _ -> {
                setVisibility(diceHBox, true);
            }
            default -> {}
        }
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
        Button playButton = (Button) event.getSource();

        ComponentChoice[] componentToActivate = discovered.getComponentChoices().toArray(ComponentChoice[]::new);
        ResourceTransaction[] resourceTransactions = discovered.getTransactions().toArray(ResourceTransaction[]::new);

        if (playButton == play_button) {
            switch (action){
                case ActivatingAction activatingAction -> {
                    if (componentToActivate.length == 0) {
                        status_label.setText("No components to activate");
                        return;
                    }
                    activatingAction.setComponentToActivate(componentToActivate);
                    discovered.clearComponentChoices();
                }
                case LoadingAction loadingAction -> {
                    if (resourceTransactions.length == 0) {
                        status_label.setText("No resources to load");
                        return;
                    }
                    loadingAction.setResourceTransactions(resourceTransactions);
                    discovered.clearTransactions();
                }
                case LandingAction landingAction -> {
                    if (selectedPlanet == -1) {
                        status_label.setText("Select a planet to land on");
                        return;
                    }
                    landingAction.setSelectedPlanet(selectedPlanet);
                }
                default -> {}
            }
            if(phase != PlayerPhase.SPACESHIP){
                action.execute();
            } else {
            discovered.chooseSpaceship(selectedSpaceshipIndex, card);
            selectedSpaceshipIndex = 0;
            }
            playCard(discovered.getGame().getDiscoveredCard());
        } else if (playButton == play_IIbutton) {
            if (phase == PlayerPhase.LOADING) {
                discovered.unloadResourceToGranted(componentTransactionRow, componentTransactionCol, actualComponentTransactionSlotIndex);
                resetAfterUnloadTransaction();
                trashBinIcon.setVisible(false);
                drawAll();
            }
            else if(phase == PlayerPhase.ACTIVATING){
                discovered.clearComponentChoices();
                action.executeII();
            }
            else{
                action.executeII();
            }
            playCard(discovered.getGame().getDiscoveredCard());
        }
    }

    @FXML
    public void autoLoad() {
        discovered.autoloadResources();
        drawAll();
    }
}
