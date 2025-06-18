package it.polimi.ingsw.psp52.controller.client.pages.gui.game.shipbuild;

import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.util.generators.ComponentsGenerator;
import it.polimi.ingsw.psp52.view.client.gui.drawers.GuiBoardDrawer;
import it.polimi.ingsw.psp52.view.client.gui.drawers.GuiCardDrawer;
import it.polimi.ingsw.psp52.view.client.gui.drawers.GuiComponentDrawer;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import javafx.animation.KeyFrame;
import javafx.animation.RotateTransition;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

import java.util.*;
import java.util.List;

public class GuiShipBuildPageController extends GuiGamePageController {
    private final GuiShipBuildPage shipBuild = new GuiShipBuildPage();

    @FXML private Label result;
    @FXML private BorderPane contentRoot;
    @FXML private TabPane generalTabPane;

    @FXML private ImageView spaceshipIcon;
    @FXML private GridPane spaceshipGridPane;
    @FXML private GridPane reservedGridPane;

    @FXML private TabPane otherPlayersTabPane;

    @FXML private ScrollPane componentsScrollPane;
    @FXML private TilePane componentsTilePane;
    private final int numComponents = ComponentsGenerator.generateComponents().size();
    private StackPane[] componentPanes;

    @FXML private StackPane handPane;
    @FXML private Button rotate_left_button;
    @FXML private Button rotate_right_button;

    @FXML private ImageView boardIcon;
    @FXML private ImageView rocketIcon;
    @FXML private AnchorPane rocketsContainerPane;
    @FXML private AnchorPane hourglassSlotsPane;

    @FXML private HBox deck1HBox;
    @FXML private HBox deck2HBox;
    @FXML private HBox deck3HBox;

    @FXML
    private VBox rightSideVBox;

    @FXML private VBox hourglassVBox;
    @FXML private Label timerLabel;
    @FXML private ProgressBar progressBarTimer;

    //drawers
    private final GuiComponentDrawer genericDrawer = new GuiComponentDrawer();
    private GuiComponentDrawer specificDrawer;
    private final GuiCardDrawer cardDrawer = new GuiCardDrawer();
    private GuiBoardDrawer boardDrawer;

    private Timeline timeline;
    private int secondsRemaining;
    private int totalTime = 0;

    private int hourglassTurn = -1;

    @Override
    public void loadWithParams(Map<String, Object> params) {
        shipBuild.setCurrentGameSerial(-1);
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
            shipBuild.setGame(game);

            initializeBoard(shipBuild.getGame().getLevel(), boardIcon);

            initializeSpaceship(shipBuild.getPlayer(), spaceshipIcon, spaceshipGridPane);

            addSpaceshipClickListener(spaceshipGridPane);

            //adding hand click listener
            addHandClickListener(handPane);

            //adding reserved click listeners
            initializeReserved();
            for (int i = 0; i < reservedGridPane.getColumnCount(); i++) {
                addReservedPaneClickListener(getGridPaneCell(reservedGridPane, 0, i), i);
            }

            initializeComponentsTilePane();
            for (int index = 0; index < componentPanes.length; index++) {
                addComponentsPaneClickListener(componentPanes[index], index);
            }

            boardDrawer = new GuiBoardDrawer(shipBuild.getGame().getBoard().getPath(), shipBuild.getGame().getLevel(), rocketsContainerPane);

            boardDrawer.drawPlayerRocket(rocketIcon, shipBuild.getPlayer().getColor());
            addRocketClickListener(rocketIcon);

            //adding clickable Hourglass Circles
            if (shipBuild.getGame().getLevel().equals(GameLevel.TWO)) {
                boardDrawer.createClickableHourglassCircles(33, hourglassSlotsPane);
                for(int i = 0; i < hourglassSlotsPane.getChildren().size() - 3; i++){
                    Circle circle = (Circle) hourglassSlotsPane.getChildren().get(i + 3);
                    addCircleClickListener(circle, i);
                }
            }

            initializeDecks(shipBuild.getGame().getLevel());

            addOtherPlayersSpaceships(shipBuild.getGame().getPlayers(), shipBuild.getPlayer(), otherPlayersTabPane);

            String color = shipBuild.getPlayer().getColor().toString().toLowerCase();
            progressBarTimer.setStyle("-fx-accent: " + "light" + color);
            timerLabel.setVisible(false);
            if (!game.getLevel().equals(GameLevel.TWO)) {
                rightSideVBox.getChildren().remove(hourglassVBox);
            }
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
            if (game != null && shipBuild.needsUpdate(game.getSerial())) {
                shipBuild.setGame(game);
                Platform.runLater(this::drawAll);
            }
        }
        else if (message.getType().equals(ServerMessageType.HOURGLASS.name())) {
            Integer duration;
            try {
                duration = (Integer) message.getBody();
            }
            catch (ClassCastException e) {
                return;
            }
            if (duration != null) {
                // Start hourglass
                Platform.runLater(() -> startHourglass(duration));
            }
        }
    }

    @FXML
    public void initialize() {
        super.setContentRoot(this.contentRoot);
    }
/*
    private ScrollPane createScrollPaneOtherPlayersSpaceships(Player player){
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
*/
/*
    private void addOtherPlayersSpaceships(){
        for (Player player : shipBuild.getGame().getPlayers()) {
            if (!player.equals(shipBuild.getPlayer())) {
                Tab tab = new Tab();

                Label username = new Label(player.getUser().getDisplayUsername(10));
                username.setTextFill(Color.valueOf(player.getColor().toString().toLowerCase()));
                tab.setGraphic(username);

                //tab.setText(player.getUser().getUsername());
                tab.setContent(createScrollPaneOtherPlayersSpaceships(player));
                otherPlayersTabPane.getTabs().add(tab);
            }
        }
    }
 */
/*
    private void initializeSpaceship(Player player, ImageView spaceshipIcon, GridPane spaceshipGridPane) {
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
    private void initializeBoard(GameLevel gameLevel) {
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
    private void initializeReserved() {
        for (int col = 0; col < reservedGridPane.getColumnCount(); col++) {
            StackPane stackPane = new StackPane();
            reservedGridPane.add(stackPane, col, 0);
        }
    }

    private void initializeComponentsTilePane() {
        //setting tilePane
        componentsTilePane.setHgap(10);
        componentsTilePane.setVgap(10);
        componentsTilePane.setPadding(new Insets(20, 0, 20, 20));

        componentPanes = new StackPane[numComponents];
        for (int i = 0; i < numComponents; i++) {
            StackPane stackPane = new StackPane();
            componentsTilePane.getChildren().add(stackPane);
            componentPanes[i] = stackPane;
        }
        //resize tilePane
        if (componentsScrollPane != null) {
            componentsScrollPane.widthProperty().addListener((_, _, newValue) -> {
                if (newValue != null && newValue.doubleValue() > 0) {
                    double availableWidth = newValue.doubleValue();
                    int numCol = (int) Math.floor(availableWidth / (100 + 10));
                    componentsTilePane.setPrefColumns(Math.max(1, numCol));
                }
            });
        }
    }

    private void initializeDecks(GameLevel gameLevel) {
        if (!gameLevel.equals(GameLevel.FIRST_FLIGHT)) {
            List<Deck> piles = shipBuild.getGame().getPiles();
            List<HBox> decksHBox = new ArrayList<>();
            decksHBox.add(deck1HBox);
            decksHBox.add(deck2HBox);
            decksHBox.add(deck3HBox);
            for (int i = 0; i < decksHBox.size(); i++) {
                Deck deck = piles.get(i);
                cardDrawer.drawDiscoveredDeck(deck, decksHBox.get(i));
            }
        }
        else {
            generalTabPane.getTabs().remove(3);
        }
    }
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
    private void drawSpaceship(Tile[][] spaceshipTiles, GridPane spaceshipGridPane, double hComponent, double wComponent, boolean highlightPlaceable) {
        if(spaceshipTiles != null && spaceshipGridPane != null){
            for(int i = 0; i < spaceshipTiles.length; i++){
                for(int j = 0; j < spaceshipTiles[i].length; j++){
                    StackPane gridPaneCell = getGridPaneCell(spaceshipGridPane, i, j);
                    if(gridPaneCell != null){

                        if (highlightPlaceable && spaceshipTiles[i][j].isPlaceable()) {
                            gridPaneCell.setStyle("-fx-background-color: radial-gradient(center 50% 50%, radius 100%, rgba(0, 128, 0, 0.3), rgba(0, 128, 0, 0.8))");
                        }
                        genericDrawer.drawComponent(spaceshipTiles[i][j].getComponent(), gridPaneCell, hComponent, wComponent, true);

                    }
                }
            }
        }
    }
/*
    private Tab findTabByName(TabPane tabPane, String tabName) {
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
    private GridPane getSpaceshipGridPaneFromTabPane(Player player) {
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
        for (Player player : shipBuild.getGame().getPlayers()) {
            GridPane spaceshipGridPane = getSpaceshipGridPaneFromTabPane(player, otherPlayersTabPane);
            if (spaceshipGridPane != null) {
                drawSpaceship(player.getSpaceship().getTiles(), spaceshipGridPane, 40, 40, false);
            }
        }
    }

    private void drawReserved() {
        for(int i = 0; i < shipBuild.getPlayer().getReservedComponents().length; i++){
            genericDrawer.drawComponent(shipBuild.getPlayer().getReservedComponents()[i], getGridPaneCell(reservedGridPane, 0, i), 100, 100, true);
        }
    }

    private void drawHand() {
        genericDrawer.drawComponent(shipBuild.getPlayer().getHand(), handPane, 100, 100, true);
    }

    private void drawAllComponents() {
        for(int i = 0; i < componentPanes.length; i++){
            genericDrawer.drawComponent(shipBuild.getGame().getComponents()[i], componentPanes[i], 100, 100, true);
        }
    }
/*
    private void drawRocketsOnBoard() {
        boardDrawer.drawAllRockets(shipBuild.getGame().getPlayers());
    }
*/
    @Override
    protected void drawAll() {
        drawSpaceship(shipBuild.getPlayer().getSpaceship().getTiles(), spaceshipGridPane, 100, 100, true);
        drawOtherSpaceships();
        drawReserved();
        drawAllComponents();
        drawHand();
        drawRocketsOnBoard(boardDrawer, shipBuild.getGame().getPlayers());
    }

    @Override
    protected void addSpaceshipPaneClickListener(StackPane cellPane, int col, int row) {
        if (cellPane != null) {
            cellPane.setOnMouseClicked(_ -> {
                if (shipBuild.getPlayer().getPosition() == -1) {
                    if (shipBuild.getPlayer().getSpaceship().getTiles()[row][col] != null &&
                            shipBuild.getPlayer().getSpaceship().getTiles()[row][col].getComponent() == null && shipBuild.getPlayer().getHand() != null) {
                        shipBuild.placeComponent(row, col);
                    }
                }
            });
        }
    }

    private void addComponentsPaneClickListener(StackPane cellPane, int index) {
        if (cellPane != null) {
            cellPane.setOnMouseClicked(_ -> {
                if (shipBuild.getPlayer().getPosition() == -1) {
                    if (shipBuild.getPlayer().getHand() == null) {
                        shipBuild.takeComponent(index);
                        if(shipBuild.getPlayer().getHand() != null){
                            generalTabPane.getSelectionModel().select(0);
                        }
                    }
                }
            });
        }
    }

    private void addReservedPaneClickListener(StackPane cellPane, int index) {
        if (cellPane != null) {
            cellPane.setOnMouseClicked(_ -> {
                if (shipBuild.getPlayer().getPosition() == -1) {
                    if (shipBuild.getPlayer().getReservedComponents()[index] == null && shipBuild.getPlayer().getHand() != null) {
                        shipBuild.reserveComponent();
                    }
                    else if (shipBuild.getPlayer().getReservedComponents()[index] != null && shipBuild.getPlayer().getHand() == null) {
                        shipBuild.deReserveComponent(index);
                    }
                }
            });
        }
    }

    private void addHandClickListener(StackPane cellPane){
        if (cellPane != null) {
            cellPane.setOnMouseClicked(_ -> {
                if (shipBuild.getPlayer().getPosition() == -1) {
                    if (shipBuild.getPlayer().getHand() != null && !shipBuild.getPlayer().getHand().isReserved()) {
                        shipBuild.returnComponent();
                        generalTabPane.getSelectionModel().select(1);
                    }
                }
            });
        }
    }

    private void addRocketClickListener(ImageView rocket) {
        rocket.setOnMouseClicked(_ -> {
            if (shipBuild.getPlayer().getPosition() == -1) {
                shipBuild.placeRocket();
                rocketIcon.setVisible(false);
                generalTabPane.getSelectionModel().select(2);
            }
        });
    }

    //rotate hand animation
    private void rotateHand(int degrees, Button button) {
        button.setDisable(true);
        RotateTransition rotateTransition = new RotateTransition(Duration.millis(200), handPane);
        rotateTransition.setFromAngle(handPane.getRotate());
        rotateTransition.setToAngle(handPane.getRotate() + degrees);
        rotateTransition.setCycleCount(1);
        rotateTransition.setAutoReverse(false);
        rotateTransition.setOnFinished(_ -> {
            button.setDisable(false);
        });
        rotateTransition.play();
    }

    @FXML
    public void rotateLeft() {
        if (shipBuild.getPlayer().getPosition() == -1) {
            if (shipBuild.getPlayer().getHand() != null) {
                rotateHand(-90, rotate_left_button);
                shipBuild.rotateComponent(Direction.LEFT);
            }
        }
    }

    @FXML
    public void rotateRight() {
        if (shipBuild.getPlayer().getPosition() == -1) {
            if (shipBuild.getPlayer().getHand() != null) {
                rotateHand(+90, rotate_right_button);
                shipBuild.rotateComponent(Direction.RIGHT);
            }
        }
    }

    private void startHourglass(int duration) {
        ImageView currentCircle = (ImageView) hourglassSlotsPane.getChildren().get(hourglassTurn + 1);
        currentCircle.setOpacity(1);
        if(hourglassTurn != -1){
            ImageView prevCircle = (ImageView) hourglassSlotsPane.getChildren().get(hourglassTurn);
            prevCircle.setOpacity(0);
        }
        int delay = 1;
        secondsRemaining = duration;
        totalTime = duration;
        resetTimer();
        timerLabel.setVisible(true);
        updateProgressBar();
        timeline = new Timeline(new KeyFrame(Duration.seconds(delay), _ -> {
            secondsRemaining--;
            if (secondsRemaining >= 0) {
                updateTimerLabel();
                updateProgressBar();
            }
            else {
                timeline.stop();
                timerLabel.setVisible(false);
                if (hourglassTurn > 2) {
                    endAllPlayersBuild();
                }
            }
        }));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    private void updateTimerLabel() {
        int minutes = secondsRemaining / 60;
        int seconds = secondsRemaining % 60;
        timerLabel.setText(String.format("%02d:%02d", minutes, seconds));
    }

    private void updateProgressBar() {
        double progress = (double) secondsRemaining / totalTime;
        progressBarTimer.setProgress(progress);
    }

    private void resetTimer() {
        if (timeline != null) {
            timeline.stop();
        }
        secondsRemaining = totalTime;
        hourglassTurn++;
        updateTimerLabel();
    }

    private void addCircleClickListener(Circle circle, int index) {
        circle.setOnMouseClicked(_ -> {
            if (hourglassTurn == index - 1) {
                shipBuild.rotateHourglass();
            }
        });
    }

    private void endAllPlayersBuild(){
        result.setText("End build");
    }
}
