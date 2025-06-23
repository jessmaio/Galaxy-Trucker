package it.polimi.ingsw.psp52.controller.client.pages.gui.game.discover;

import it.polimi.ingsw.psp52.controller.client.pages.gui.game.GuiGamePageController;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.cards.Card;
import it.polimi.ingsw.psp52.view.client.gui.cards.CardAction;
import it.polimi.ingsw.psp52.view.client.gui.cards.CardActionFactory;
import it.polimi.ingsw.psp52.view.client.gui.drawers.GuiBoardDrawer;
import it.polimi.ingsw.psp52.view.client.gui.drawers.GuiCardDrawer;
import it.polimi.ingsw.psp52.view.client.gui.drawers.GuiComponentDrawer;
import it.polimi.ingsw.psp52.view.client.gui.drawers.GuiComponentDrawerFactory;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import javafx.animation.RotateTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TabPane;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.transform.Rotate;
import javafx.util.Duration;

import java.util.List;
import java.util.Map;

public class AdventureIdleController extends GuiGamePageController {
    @FXML private Label status_label;
    @FXML private ImageView boardIcon;
    @FXML private ImageView spaceshipIcon;
    @FXML private ImageView rocketIcon;

    @FXML private GridPane spaceshipGridPane;
    @FXML private AnchorPane rocketsContainerPane;
    @FXML private TabPane otherPlayersTabPane;
    @FXML private StackPane cardDisplayed;

    @FXML private Button draw_button;
    @FXML private Button abandon_button;
    @FXML private Button play_button;
    @FXML private Button play_IIbutton;

    @FXML private VBox resourcesTransactionVBox;

    private final AdventureIdle adventureIdle = new AdventureIdle();

    private GuiBoardDrawer boardDrawer;
    private GuiComponentDrawer specificDrawer;
    private final GuiCardDrawer cardDrawer = new GuiCardDrawer();

    private int tempComponentTransactionSlotIndex = -1;
    private final int cardSize = 300;

    @FXML
    public void initialize() {
        super.setContentRoot(this.contentRoot);
    }

    @Override
    public void loadWithParams(Map<String, Object> params) {
        adventureIdle.setCurrentGameSerial(-1);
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
            adventureIdle.setGame(currentGame);
            initializeGame(currentGame);
            drawAll();
            setVisibility(play_button,false);
            setVisibility(play_IIbutton,false);
            setVisibility(resourcesTransactionVBox,false);
            Player leader = adventureIdle.getGame().getPlayers().getFirst();
            if (adventureIdle.getPlayer() != leader) {
                setVisibility(draw_button, false);
            }
        }
    }

    private void initializeGame(Game game) {
        initializeBoard(adventureIdle.getGame().getLevel(), boardIcon);
        initializeSpaceship(adventureIdle.getPlayer(), spaceshipIcon, spaceshipGridPane);
        initializeDeck(cardDisplayed);
        addSpaceshipClickListener(spaceshipGridPane);
        boardDrawer = new GuiBoardDrawer(adventureIdle.getGame().getBoard().getPath(), adventureIdle.getGame().getLevel(), rocketsContainerPane);
        addOtherPlayersSpaceships(adventureIdle.getGame().getPlayers(), adventureIdle.getPlayer(), otherPlayersTabPane);
        boardDrawer.drawPlayerRocket(rocketIcon, adventureIdle.getPlayer().getColor());
    }

    @Override
    protected void drawAll() {
        drawSpaceship(adventureIdle.getPlayer().getSpaceship().getTiles(), spaceshipGridPane, 100, 100, true);
        drawOtherSpaceships();
        drawRocketsOnBoard(boardDrawer, adventureIdle.getGame().getPlayers());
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

    private void setSlotClickListener(StackPane resource, int index){
        resource.setOnMouseClicked(_ -> {
            tempComponentTransactionSlotIndex = index;
        });
    }

    private void drawOtherSpaceships() {
        for (Player player : adventureIdle.getGame().getPlayers()) {
            GridPane spaceshipGridPane = getSpaceshipGridPaneFromTabPane(player, otherPlayersTabPane);
            if (spaceshipGridPane != null) {
                drawSpaceship(player.getSpaceship().getTiles(), spaceshipGridPane, 40, 40, false);
            }
        }
    }

    private void initializeDeck(StackPane pane) {
        pane.getChildren().clear();
        List<Deck> deck = adventureIdle.getGame().getPiles();
        if(deck.isEmpty() || deck.getFirst().getCards().isEmpty()) {
                status_label.setText("No cards in the deck");
                return;
            }
        cardDrawer.drawCard(deck.getFirst().getCards().getFirst(), pane, cardSize, adventureIdle.isDiscovered());
    }

    private void drawDeck(){
        if (adventureIdle.getGame().getPiles().isEmpty() ||
                adventureIdle.getGame().getPiles().getFirst().getCards().isEmpty()) {
            status_label.setText("No cards in the deck");
            return;
        }
        Card card = adventureIdle.getGame().getPiles().getFirst().getCards().getFirst();

        // Rotation animation
        RotateTransition flipOut = new RotateTransition(Duration.millis(200), cardDisplayed);
        flipOut.setFromAngle(180);
        flipOut.setToAngle(90);
        flipOut.setAxis(Rotate.Y_AXIS);
        flipOut.setOnFinished(event -> {
            cardDisplayed.getChildren().clear();
            cardDrawer.drawCard(card, cardDisplayed, cardSize, adventureIdle.isDiscovered());
            RotateTransition flipIn = new RotateTransition(Duration.millis(200), cardDisplayed);
            flipIn.setFromAngle(90);
            flipIn.setToAngle(0);
            flipIn.setAxis(Rotate.Y_AXIS);
            flipIn.play();
        });
        flipOut.play();
    }

    @FXML
    public void abandonTrip(){
        try{
            adventureIdle.abandon();
        } catch (Exception e){
            status_label.setText("Error: " + e.getMessage());
        }
    }

    @FXML
    public void drawCard(){
        try{
            drawDeck();
            adventureIdle.draw();
        } catch (Exception e){
            status_label.setText("Error: " + e.getMessage());
        }
    }

    @Override
    public void forwardMessage(Message<?> message) {
        Player leader = adventureIdle.getGame().getPlayers().getFirst();
        if (message.getType().equals(ServerMessageType.GAME_MODEL.name())) {
            Game game;
            try {
                game = (Game) message.getBody();
            }
            catch (ClassCastException e) {
                return;
            }
            if (game != null && adventureIdle.needsUpdate(game.getSerial())) {
                adventureIdle.setGame(game);
                if (adventureIdle.isDiscovered()) {
                    Platform.runLater(this::drawCard);
                    Card card = adventureIdle.getGame().getPiles().getFirst().getCards().getFirst();
                    playCard(card);
                } else {
                    Platform.runLater(this::drawAll);
                }
            }
        }
        Platform.runLater(() -> {
            if (adventureIdle.getGame().getPhase() == GamePhase.ADVENTURE_IDLE ) {
                if (adventureIdle.getPlayer() != leader){
                    setVisibility(draw_button, false);
                    status_label.setText("Wait for " + leader.getUser().getUsername() + " to draw a card");
                }
                setVisibility(draw_button, true);
                setVisibility(abandon_button, true);
            } else if (adventureIdle.getGame().getPhase() == GamePhase.CARD_DISCOVERED) {
                status_label.setText("");
                setVisibility(draw_button, false);
                setVisibility(abandon_button, false);

            }
        });
    }
    
    private void setVisibility(Node node, Boolean show){
        Platform.runLater(() -> {
            node.setVisible(show);
            node.setManaged(show);
        });
    }

    private void playCard(Card card){
        CardAction action = CardActionFactory.factory(card);
        Platform.runLater(() -> {
                updateButton(play_button, action.getButtonLabel());
                updateButton(play_IIbutton, action.getIIButtonLabel());
        });
    }

    private void updateButton(Button button, String label){
        boolean show = label != null && !label.isEmpty();
        button.setVisible(show);
        button.setManaged(show);
        if (show) {
            button.setText(label);
        }
    }

}
