package it.polimi.ingsw.psp52.gui;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.components.Component;
import it.polimi.ingsw.psp52.model.resources.*;
import it.polimi.ingsw.psp52.util.generators.ComponentsGenerator;
import it.polimi.ingsw.psp52.util.generators.SpaceshipsGenerator;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

import java.util.*;
import java.util.List;

public class GuiShipBuildPageController extends GuiPageController {

    private Game currentGame = ClientController.getInstance().getCurrentGame();
    private Player player = ClientController.getInstance().getUser().getPlayer();
    private final GameLevel gameLevel = currentGame.getLevel();
    private List<Player> players = currentGame.getActivePlayers();

    @FXML
    private BorderPane contentRoot;

    @FXML
    private TabPane generalTabPane;

    @FXML
    private Label result;

    //spaceship
    @FXML
    private GridPane spaceshipGridPane;
    @FXML
    private ImageView spaceshipIcon;
    private Tile[][] spaceshipTiles;

    //reserved
    @FXML
    private GridPane reservedGridPane;
    private Component[] reservedComponents = new Component[2];
    private int reservedIndex;
    private Component selectedReservedComponent = null;

    //other players spaceships
    @FXML
    private TabPane otherPlayersTabPane;

    //components
    @FXML
    private ScrollPane componentsScrollPane;
    @FXML
    private TilePane componentsTilePane;
    private int componentsIndex;
    private final int numComponents = ComponentsGenerator.generateComponents().size();
    private Component[] components = currentGame.getComponents();
    private StackPane[] componentPanes;

    //hand
    @FXML
    private StackPane handPane;
    private Component hand = null;

    //board
    @FXML
    private ImageView boardIcon;
    @FXML
    private ImageView rocketImageView;
    @FXML
    private AnchorPane rocketsContainerPane;
    @FXML
    private AnchorPane generalBoardPane;
    @FXML
    private AnchorPane hourglassSlotsPane;
    private BoardPosition[] boardPositions;

    //decks
    @FXML
    private HBox deck1HBox;
    @FXML
    private HBox deck2HBox;
    @FXML
    private HBox deck3HBox;

    @FXML
    private VBox rightSideVBox;

    //hourglass
    @FXML
    private VBox hourglassVBox;
    @FXML
    private Label timer;
    @FXML
    private ProgressBar progressBarTimer;

    //buffers
    @FXML
    private TilePane grantedResourcesTilePane;
    @FXML
    private TilePane revokedResourcesTilePane;
    private List<StackPane> grantedResources = new ArrayList<>();
    private List<StackPane> revokedResources = new ArrayList<>();

    //drawers
    private final GuiComponentDrawer genericDrawer = new GuiComponentDrawer();
    private GuiComponentDrawer specificDrawer;
    private final GuiCardDrawer cardDrawer = new GuiCardDrawer();
    private GuiBoardDrawer boardDrawer;

/*
    private void playersGenerator(){
        for(int i = 0; i < PlayerColor.values().length; i++){
            Player player = new Player(new User(new UserCredentials("Player " + i, "password")));
            player.setColor(PlayerColor.values()[i]);
            player.setSpaceship(SpaceshipsGenerator.generateSpaceship(gameLevel, player));
            //player.setPosition(currentGame.getBoard().getStartPositions()[i]);
            players.add(player);
        }
        this.player = players.getFirst();
    }



    private void initializeBoardcurrentGame.getBoard().getStartPositions()(GameLevel gameLevel){
        if(gameLevel == GameLevel.TWO){
            currentGame.getBoard().getStartPositions() = new int[]{6, 3, 1, 0};
        }else{
            currentGame.getBoard().getStartPositions() = new int[]{4, 2, 1, 0};
        }
    }


    private Tile[][] spaceshipGenerator(){
        Tile[][] spaceship = new Tile[5][7];
        for(int i = 0; i < spaceship.length; i++){
            for(int j = 0; j < spaceship[i].length; j++){
                spaceship[i][j] = new BuildingTile(i, j);
            }
        }
        return spaceship;
    }
 */

    @Override
    protected void handleGameUpdate(Game gameUpdate) {
        this.currentGame = gameUpdate;
        
        Platform.runLater(() -> ClientController.getInstance().setCurrentGame(gameUpdate));
        ClientController.getInstance().setCurrentGame(gameUpdate);
    }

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

        ImageView imageView = new ImageView();;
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

    private String capitalizeFirstLetter(String originalString) {
        if (originalString == null || originalString.isEmpty()) {
            return originalString;
        }
        return originalString.substring(0, 1).toUpperCase() + originalString.substring(1).toLowerCase();
    }
/*
    private void createFakeSpaceship(Player player){
        List<Component> components = new ArrayList<>(ComponentsGenerator.generateComponents());
        Random random = new Random();
        for (Component component : components) {
            for (int i = 0; i < random.nextInt(4); i++) {
                component.rotate(Direction.LEFT);
            }
            component.discover();
        }

        player.getSpaceship().getTiles()[3][1].addComponent( player.getSpaceship().getTiles(), components.get(0), true);
        player.getSpaceship().getTiles()[2][1].addComponent( player.getSpaceship().getTiles(), components.get(12), true);
        player.getSpaceship().getTiles()[2][2].addComponent( player.getSpaceship().getTiles(), components.get(23), true);
        player.getSpaceship().getTiles()[2][4].addComponent( player.getSpaceship().getTiles(), components.get(28), true);
        player.getSpaceship().getTiles()[2][5].addComponent( player.getSpaceship().getTiles(), components.get(40), true);
        player.getSpaceship().getTiles()[3][5].addComponent( player.getSpaceship().getTiles(), components.get(62), true);
        player.getSpaceship().getTiles()[1][3].addComponent( player.getSpaceship().getTiles(), components.get(63), true);
    }
*/
    private void addOtherPlayersSpaceships(){
        for(Player player : players){
            if(!player.equals(this.player)){

                //player.setSpaceship(SpaceshipsGenerator.generateSpaceship(gameLevel, player));
                //createFakeSpaceship(player);

                Tab tab = new Tab();
                tab.setText(capitalizeFirstLetter(player.getColor().toString().toLowerCase()));
                tab.setContent(createScrollPaneOtherPlayersSpaceships());
                otherPlayersTabPane.getTabs().add(tab);
            }
        }
    }

    private void initializeSpaceship(Player player, ImageView spaceshipIcon, GridPane spaceshipGridPane) {

        spaceshipIcon.setImage(new Image(Objects.requireNonNull(getClass()
                .getResourceAsStream("/galaxy_trucker_imgs/" + player.getSpaceship().getIcon()))));

        for(int i = 0; i < player.getSpaceship().getTiles().length; i++){
            for(int j = 0; j < player.getSpaceship().getTiles()[0].length; j++){
                if(player.getSpaceship().getTiles()[i][j] instanceof BuildingTile){
                    StackPane stackPane = new StackPane();
                    spaceshipGridPane.add(stackPane, j, i);
                }
            }
        }
/*
        if(gameLevel.toString().equals("TWO")){
            spaceshipIcon.setImage(new Image(Objects.requireNonNull(getClass()
                    .getResourceAsStream("/galaxy_trucker_imgs/cardboard/cardboard-1b.jpg"))));
            for(int row = 0; row < spaceshipGridPane.getRowCount(); row++){
                for(int col = 0; col < spaceshipGridPane.getColumnCount(); col++){
                    if(!((row==0 && (col!=2 && col!=4)) || (row==1 && (col==0 || col==6)) || (row==4 && col==3))){
                        StackPane stackPane = new StackPane();
                        spaceshipGridPane.add(stackPane, col, row);
                    }
                }
            }
        }
        else{
            spaceshipIcon.setImage(new Image(Objects.requireNonNull(getClass()
                    .getResourceAsStream("/galaxy_trucker_imgs/cardboard/cardboard-1.jpg"))));
            for(int row = 0; row < spaceshipGridPane.getRowCount(); row++){
                for(int col = 0; col < spaceshipGridPane.getColumnCount(); col++){
                    if(!(col==0 || col==6 || (row==0 && col!=3) || (row==1 && (col!=2 && col!=3 && col!=4)) || (row==4 && col==3))){
                        StackPane stackPane = new StackPane();
                        spaceshipGridPane.add(stackPane, col, row);
                    }
                }
            }
        }

 */
    }

    private void initializeBoard(GameLevel gameLevel) {
        if(gameLevel.equals(GameLevel.TWO)){
            boardIcon.setImage(new Image(Objects.requireNonNull(getClass()
                    .getResourceAsStream("/galaxy_trucker_imgs/cardboard/cardboard-5.png"))));
        }
        else{
            boardIcon.setImage(new Image(Objects.requireNonNull(getClass()
                    .getResourceAsStream("/galaxy_trucker_imgs/cardboard/cardboard-3.png"))));
        }
    }

    private void initializeReserved(){
        for(int col = 0; col < reservedGridPane.getColumnCount(); col++){
            StackPane stackPane = new StackPane();
            reservedGridPane.add(stackPane, col, 0);
        }
    }

/*
    private void drawComponents(){
        for(int i = 0; i < numComponents; i++){
            genericDrawer.drawSingleComponent(components, componentPanes, i);
        }
    }
 */

    private Component[] componentsGenerator(){
        List<Component> components = new ArrayList<>(ComponentsGenerator.generateComponents());
        Collections.shuffle(components);
        // Randomly rotates components
        Random random = new Random();
        for (Component component : components) {
            for (int i = 0; i < random.nextInt(4); i++) {
                component.rotate(Direction.LEFT);
            }
            component.discover();
        }
        return components.toArray(Component[]::new);
    }

    private void initializeComponentsTilePane(){
        //setting tilePane
        componentsTilePane.setHgap(10);
        componentsTilePane.setVgap(10);
        componentsTilePane.setPadding(new Insets(20, 0, 20, 20));

        componentPanes = new StackPane[numComponents];
        for(int i = 0; i < numComponents; i++){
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

    private void resourcesGenerator(){
        player.addGrantedResource(new Good(GoodType.BLUE));
        player.addGrantedResource(new Good(GoodType.BLUE));
        player.addGrantedResource(new Good(GoodType.GREEN));
        player.addGrantedResource(new Good(GoodType.YELLOW));
        player.addGrantedResource(new Crew(CrewType.HUMAN));
        player.addGrantedResource(new Crew(CrewType.HUMAN));
        player.addGrantedResource(new Battery());
    }

    private void initializeBufferTilePane(TilePane tilePane){
        tilePane.setHgap(10);
        tilePane.setVgap(10);
        tilePane.setPadding(new Insets(10, 0, 10, 5));
    }
/*
    private List<Deck> decksGenerator(GameLevel level){
        EnumMap<GameLevel, List<Card>> cardsByLevel = new EnumMap<>(GameLevel.class);
        for (GameLevel gameLevel : GameLevel.values()) {
            cardsByLevel.put(gameLevel, CardsGenerator.generateCards(gameLevel));
            Collections.shuffle(cardsByLevel.get(gameLevel));
        }
        List<Deck> piles = new ArrayList<>(4);
        switch (level) {
            case FIRST_FLIGHT -> {
                // One deck with just the cards given back by the generator
                Deck deck = new Deck();
                deck.addAll(cardsByLevel.get(GameLevel.FIRST_FLIGHT));
                piles.add(deck);
            }
            case ONE -> {
                // Four decks with two level 1 cards each
                EnumMap<GameLevel, Integer> sizeByLevel = new EnumMap<>(GameLevel.class);
                sizeByLevel.put(GameLevel.ONE, 2);
                for (int i = 0; i < 4; i++) {
                    Deck deck = new Deck();
                    for (GameLevel gameLevel : sizeByLevel.keySet()) {
                        if (sizeByLevel.get(gameLevel) != null) {
                            deck.addAll(cardsByLevel.get(gameLevel)
                                    .subList(i * sizeByLevel.get(gameLevel), (i + 1) * sizeByLevel.get(gameLevel)));
                        }
                    }
                    piles.add(deck);
                }
            }
            case TWO -> {
                EnumMap<GameLevel, Integer> sizeByLevel = new EnumMap<>(GameLevel.class);
                sizeByLevel.put(GameLevel.ONE, 1);
                sizeByLevel.put(GameLevel.TWO, 2);
                for (int i = 0; i < 4; i++) {
                    Deck deck = new Deck();
                    for (GameLevel gameLevel : sizeByLevel.keySet()) {
                        if (sizeByLevel.get(gameLevel) != null) {
                            deck.addAll(cardsByLevel.get(gameLevel)
                                    .subList(i * sizeByLevel.get(gameLevel), (i + 1) * sizeByLevel.get(gameLevel)));
                        }
                    }
                    piles.add(deck);
                }
            }
        }
        return piles;
    }
*/
    private void initializeDecks(GameLevel gameLevel) {
        if(!gameLevel.equals(GameLevel.FIRST_FLIGHT)){
            List<Deck> piles = currentGame.getPiles();
            List<HBox> decksHBox = new ArrayList<>();
            decksHBox.add(deck1HBox);
            decksHBox.add(deck2HBox);
            decksHBox.add(deck3HBox);
            for(int i = 0; i < decksHBox.size(); i++){
                Deck deck = piles.get(i);
                cardDrawer.drawDiscoveredDeck(deck, decksHBox.get(i));
            }
        }else{
            generalTabPane.getTabs().remove(3);
        }
    }

    private BoardPosition[] boardPositionsGenerator(GameLevel gameLevel) {
        BoardPosition[] boardPositions;
        if(gameLevel.equals(GameLevel.TWO)){
            boardPositions = new BoardPosition[24];
        }else{
            boardPositions = new BoardPosition[18];
        }
        return boardPositions;
    }

    private StackPane getGridPaneCell(GridPane gridPane, int row, int column) {
        for (Node node : gridPane.getChildren()) {
            if (GridPane.getRowIndex(node) != null && GridPane.getColumnIndex(node) != null &&
                    GridPane.getRowIndex(node) == row && GridPane.getColumnIndex(node) == column) {
                return (StackPane) node;
            }
        }
        return null;
    }

    @FXML
    public void initialize() {
        super.setContentRoot(this.contentRoot);

        Game currentGame = ClientController.getInstance().getCurrentGame();
        Player player = ClientController.getInstance().getUser().getPlayer();
        GameLevel gameLevel = currentGame.getLevel();
        
        currentGame = ClientController.getInstance().getCurrentGame();
        startListeningForGameUpdates(currentGame);

        if(!gameLevel.equals(GameLevel.TWO)){
            rightSideVBox.getChildren().remove(hourglassVBox);
        }

        initializeBoard(gameLevel);
        //initializeBoardcurrentGame.getBoard().getStartPositions()(gameLevel);

        //playersGenerator();

        //player.setSpaceship(SpaceshipsGenerator.generateSpaceship(gameLevel, player));

        spaceshipTiles = player.getSpaceship().getTiles();

        initializeSpaceship(player, spaceshipIcon, spaceshipGridPane);
/*
        specificDrawer = GuiComponentDrawerFactory.factory(spaceshipTiles[2][3].getComponent());
        specificDrawer.drawComponent(spaceshipTiles[2][3].getComponent(), getGridPaneCell(spaceshipGridPane, 2, 3), 100, 100);


 */
        //adding spaceship click listeners
        for (int row = 0; row < spaceshipGridPane.getRowCount(); row++) {
            for (int col = 0; col < spaceshipGridPane.getColumnCount(); col++) {
                StackPane cell = getGridPaneCell(spaceshipGridPane, row, col);
                if (cell != null) {
                    addSpaceshipPaneClickListener(cell, col, row);
                }
            }
        }

        //adding hand click listener
        addHandClickListener(handPane);

        //adding reserved click listeners
        initializeReserved();
        for (int i = 0; i < reservedGridPane.getColumnCount(); i++) {
            addReservedPaneClickListener(getGridPaneCell(reservedGridPane, 0, i), i);
        }

        components = componentsGenerator();
        initializeComponentsTilePane();
        drawAllComponents();
        for(int index = 0; index < componentPanes.length; index++){
            addComponentsPaneClickListener(componentPanes[index], index);
        }

        boardPositions = boardPositionsGenerator(gameLevel);
        boardDrawer = new GuiBoardDrawer(boardPositions, gameLevel, rocketsContainerPane);

        //boardDrawer.drawAllRockets(players);
        boardDrawer.drawPlayerRocket(rocketImageView, player.getColor());
        addRocketClickListener(rocketImageView);
        if(gameLevel.equals(GameLevel.TWO)){
            boardDrawer.createClickableHourglassCircles(33, hourglassSlotsPane);
            for(int i = 0; i < hourglassSlotsPane.getChildren().size(); i++){
                Circle circle = (Circle) hourglassSlotsPane.getChildren().get(i);
                addCircleClickListener(circle, i);
            }
        }

        initializeDecks(gameLevel);

        addOtherPlayersSpaceships();
        drawAll();
        String color = player.getColor().toString().toLowerCase();
        progressBarTimer.setStyle("-fx-accent: " + "light" + color);
    }

    int componentSlotIndex = -1;

    private void setSlotClickListener(StackPane crew, int index){
        crew.setOnMouseClicked(_ -> {
            /*
            Random random = new Random();
            int color = random.nextInt(0xFFFFFF + 1);
            String hexColor = String.format("#%06X", color);
            crew.setStyle("-fx-background-color: " + hexColor);
             */
            componentSlotIndex = index;
        });
    }


    private void drawSpaceship(Tile[][] spaceshipTiles, GridPane spaceshipGridPane, double hComponent, double wComponent) {
        for(int i = 0; i < spaceshipTiles.length; i++){
            for(int j = 0; j < spaceshipTiles[i].length; j++){
                specificDrawer = GuiComponentDrawerFactory.factory(spaceshipTiles[i][j].getComponent());
                specificDrawer.drawComponent(spaceshipTiles[i][j].getComponent(), getGridPaneCell(spaceshipGridPane, i, j), hComponent, wComponent);

                StackPane stackPane = getGridPaneCell(spaceshipGridPane, i, j);
                if(stackPane != null && stackPane.getChildren().size() > 1){
                    for(int index = 1; index < stackPane.getChildren().size(); index++){
                        StackPane slot = (StackPane) stackPane.getChildren().get(index);
                        setSlotClickListener(slot, index-1);
                    }
                }

            }
        }
    }

    public Tab findTabByName(TabPane tabPane, String tabName) {
        if (tabPane == null || tabName == null) {
            return null;
        }

        for (Tab tab : tabPane.getTabs()) {
                if (tabName.equalsIgnoreCase(tab.getText())) {
                return tab;
            }
        }
        return null;
    }

    private GridPane getSpaceshipGridPaneFromTabPane(Player player){
        if(findTabByName(otherPlayersTabPane, player.getColor().toString()) != null){
            ScrollPane scrollPane = (ScrollPane) findTabByName(otherPlayersTabPane, player.getColor().toString()).getContent();
            AnchorPane anchorPane = (AnchorPane) scrollPane.getContent();
            return (GridPane) anchorPane.getChildren().get(1);
        }
        return null;
    }

    public static void removeAllClickedListeners(Node node) {
        if (node == null) {
            return;
        }
        node.setOnMouseClicked(null);
        if (node instanceof Parent parent) {
            for (Node child : parent.getChildrenUnmodifiable()) {
                removeAllClickedListeners(child);
            }
        }
    }

    private void drawOtherSpaceships(){
        for (Player player : players) {
            GridPane spaceshipGridPane = getSpaceshipGridPaneFromTabPane(player);
            if (spaceshipGridPane != null) {
                drawSpaceship(player.getSpaceship().getTiles(), spaceshipGridPane, 40, 40);
                removeAllClickedListeners(spaceshipGridPane);
            }
        }
    }

    private void drawReserved(){
        for(int i = 0; i < reservedComponents.length; i++){
            genericDrawer.drawComponent(reservedComponents[i], getGridPaneCell(reservedGridPane, 0, i), 100, 100);
        }
    }

    private void drawHand(){
        genericDrawer.drawComponent(hand, handPane, 100, 100);
    }

    private void drawAllComponents(){
        for(int i = 0; i < componentPanes.length; i++){
            genericDrawer.drawComponent(components[i], componentPanes[i], 100, 100);
        }
    }

    private void drawRockets(){
        boardDrawer.drawAllRockets(players);
    }

    private void drawAll(){
        drawSpaceship(spaceshipTiles, spaceshipGridPane, 100, 100);
        drawOtherSpaceships();
        drawReserved();
        drawAllComponents();
        drawHand();
        drawRockets();
    }

    private void addSpaceshipPaneClickListener(StackPane cellPane, int col, int row) {
        if (cellPane != null) {
            cellPane.setOnMouseClicked(_ -> {
                if(player.getPosition() == -1){
                    result.setText("Row: " + row + " Col: " + col + " Index: " + componentSlotIndex);
                    if (spaceshipTiles[row][col] != null && spaceshipTiles[row][col].getComponent() == null) {
                        if(selectedReservedComponent == null){
                            if(hand != null){
                                spaceshipTiles[row][col].addComponent(spaceshipTiles, hand, true);
                                hand = null;
                                drawAll();
                            /*
                            specificDrawer = GuiComponentDrawerFactory.factory(spaceshipTiles[row][col].getComponent());
                            specificDrawer.drawSpaceshipTile(spaceshipTiles, getGridPaneCell(spaceshipGridPane, row, col), row, col);
                            genericDrawer.drawHand(hand, handPane);
                             */
                            }
                        }else if(selectedReservedComponent == reservedComponents[reservedIndex]){
                            spaceshipTiles[row][col].addComponent(spaceshipTiles, selectedReservedComponent, true);
                            selectedReservedComponent = null;
                            reservedComponents[reservedIndex] = null;
                            drawAll();
                        /*
                        genericDrawer.drawReserved(reservedComponents, getGridPaneCell(reservedGridPane, 0, reservedIndex), reservedIndex);
                        specificDrawer = GuiComponentDrawerFactory.factory(spaceshipTiles[row][col].getComponent());
                        specificDrawer.drawSpaceshipTile(spaceshipTiles, getGridPaneCell(spaceshipGridPane, row, col), row, col);
                         */
                        }
                    }
                    //TODO: message
                }
            });
        }
    }

    private void addComponentsPaneClickListener(StackPane cellPane, int index) {
        if (cellPane != null) {
            cellPane.setOnMouseClicked(_ -> {
                if(player.getPosition() == -1){
                    if(hand == null && selectedReservedComponent == null){
                        componentsIndex = index;
                        result.setText("Component: " + componentsIndex);
                        components[index].discover();
                        hand = components[index];
                        components[index] = null;
                        drawAll();
                    /*
                    genericDrawer.drawSingleComponent(components, componentPanes, index);
                    genericDrawer.drawHand(hand, handPane);
                     */
                        generalTabPane.getSelectionModel().select(0);
                        //TODO: message
                    }
                }
            });
        }
    }

    private void addReservedPaneClickListener(StackPane cellPane, int index) {
        if (cellPane != null) {
            cellPane.setOnMouseClicked(_ -> {
                if(player.getPosition() == -1){
                    if(reservedComponents[index] == null && selectedReservedComponent == null){
                        reservedIndex = index;
                        result.setText("Reserved: " + index);
                        if(hand != null){
                            reservedComponents[index] = hand;
                            hand = null;
                            drawAll();
                            cellPane.setStyle("-fx-effect: none");
                        /*
                        genericDrawer.drawReserved(reservedComponents, getGridPaneCell(reservedGridPane, 0, index), index);
                        genericDrawer.drawHand(hand, handPane);
                         */
                            result.setText("Added reserved: " + index);
                        }
                    }else if(hand == null){
                        if(selectedReservedComponent == null){
                            reservedIndex = index;
                            selectedReservedComponent = reservedComponents[index];
                            cellPane.toFront();
                            cellPane.setStyle("-fx-effect: dropshadow(gaussian, rgb(230, 230, 250), 5, 0.8, 0, 0);");
                            result.setText("Reserved selected: " + index);
                        }else if(selectedReservedComponent == reservedComponents[index]){
                            reservedIndex = index;
                            selectedReservedComponent = null;
                            cellPane.setStyle("-fx-effect: none");
                            result.setText("Reserved deselected: " + index);
                        }
                    }
                    //TODO: message
                }
            });
        }
    }

    private void addHandClickListener(StackPane cellPane){
        if (cellPane != null) {
            cellPane.setOnMouseClicked(_ -> {
                if(player.getPosition() == -1){
                    int index = 0;
                    while(components[index] != null){
                        index++;
                    }
                    if(hand != null){
                        result.setText("Hand to component: " + index);
                        components[index] = hand;
                        hand = null;
                        generalTabPane.getSelectionModel().select(1);
                        drawAll();
                    /*
                    genericDrawer.drawSingleComponent(components, componentPanes, index);
                    genericDrawer.drawHand(hand, handPane);
                     */
                        //TODO: message
                    }
                }
            });
        }
    }

    private void addRocketClickListener(ImageView rocket){
        rocket.setOnMouseClicked(_ -> {
            if(player.getPosition() == -1){
                result.setText("Place-rocket");
                for(int i = 0; player.getPosition() == -1 && i < currentGame.getBoard().getStartPositions().length; i++){
                    if(!boardPositions[currentGame.getBoard().getStartPositions()[i]].isOccupied()){
                        player.setPosition(currentGame.getBoard().getStartPositions()[i]);
                        boardPositions[currentGame.getBoard().getStartPositions()[i]].setOccupied(true);
                        rocketImageView.setVisible(false);
                        drawAll();
                    }
                }
            }
        });
    }

    @FXML
    public void rotateLeft() {
        if(player.getPosition() == -1){
            if(selectedReservedComponent == null){
                if(hand != null){
                    result.setText("Rotate left");
                    hand.rotate(Direction.LEFT);
                    drawAll();
                }
            }else{
                result.setText("Rotate reserved left");
                selectedReservedComponent.rotate(Direction.LEFT);
                drawAll();
            }
            //TODO: message
        }
    }

    @FXML
    public void rotateRight() {
        if(player.getPosition() == -1){
            if(selectedReservedComponent == null){
                if(hand != null){
                    result.setText("Rotate right");
                    hand.rotate(Direction.RIGHT);
                    drawAll();
                }
            }else{
                result.setText("Rotate reserved right");
                selectedReservedComponent.rotate(Direction.RIGHT);
                drawAll();
            }
            //TODO: message
        }
    }

    private Timeline timeline;
    private int secondsRemaining;
    private final int totalTime = 2;

    private int hourglassTurn = -1;

    private void updateTimerLabel() {
        int minutes = secondsRemaining / 60;
        int seconds = secondsRemaining % 60;
        timer.setText(String.format("%02d:%02d", minutes, seconds));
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
        updateTimerLabel();
    }

    private void rotateHourglass() {
        if (timeline != null && timeline.getStatus() == Timeline.Status.RUNNING) {
            return;
        }
        if (secondsRemaining <= 0 || timeline == null) {
            resetTimer();
            timer.setVisible(true);
            updateProgressBar();
        }
        timeline = new Timeline(new KeyFrame(Duration.seconds(1), _ -> {
                secondsRemaining--;
                if (secondsRemaining >= 0) {
                    updateTimerLabel();
                    updateProgressBar();
                }
                else{
                    timeline.stop();
                    timer.setVisible(false);
                    if(hourglassTurn > 2){
                        endAllPlayersBuild();
                    }
                }
            })
        );
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    private void addCircleClickListener(Circle circle, int index) {
        circle.setOnMouseClicked(_ -> {
            if(hourglassTurn == index || (hourglassTurn == -1 && index == 0)){
                result.setText("Hourglass slot: " + index + ", turn: " + hourglassTurn);
                rotateHourglass();
                hourglassTurn++;
            }
        });
    }

    private void endAllPlayersBuild(){
        result.setText("End build");
    }
}
