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
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TabPane;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.transform.Rotate;
import javafx.util.Duration;

import java.util.Arrays;
import java.util.Map;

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
    @FXML private Button play_IIIbutton;

    @FXML private VBox buffersVBox;
    @FXML private HBox planetsHBox;

    private final CardDiscovered discovered = new CardDiscovered();

    private GuiBoardDrawer boardDrawer;
    private GuiComponentDrawer specificDrawer;
    private final GuiCardDrawer cardDrawer = new GuiCardDrawer();

    private int tempComponentTransactionSlotIndex = -1;
    private final int cardSize = 300;

    @FXML
    public void initialize() {
        super.setContentRoot(this.contentRoot);
        setVisibility(play_button,false);
        setVisibility(play_IIbutton,false);
        setVisibility(play_IIIbutton,false);
        setVisibility(trashBinIcon,false);
        setVisibility(buffersVBox,false);
        setVisibility(planetsHBox,false);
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
            initializeGame(discovered.getGame());
            drawAll();
            playCard(discovered.getGame().getDiscoveredCard());
        }
    }

    private void initializeGame(Game game) {
        initializeBoard(discovered.getGame().getLevel(), boardIcon);
        initializeSpaceship(discovered.getPlayer(), spaceshipIcon, spaceshipGridPane);
        initializeDeck(cardDisplayed);
        addSpaceshipClickListener(spaceshipGridPane);
        boardDrawer = new GuiBoardDrawer(discovered.getGame().getBoard().getPath(), discovered.getGame().getLevel(), rocketsContainerPane);
        addOtherPlayersSpaceships(discovered.getGame().getPlayers(), discovered.getPlayer(), otherPlayersTabPane);
        boardDrawer.drawPlayerRocket(rocketIcon, discovered.getPlayer().getColor());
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
        }

        Platform.runLater(() -> {
                if (discovered.getPlayer() != discovered.getGame().getTurn().getFirst()) {
                    status_label.setText("Wait for your Turn");
                    setVisibility(play_button, false);
                    setVisibility(play_IIbutton, false);
                    setVisibility(play_IIIbutton, false);
                } else {
                    status_label.setText("It's your Turn !");
                    playCard(discovered.getGame().getDiscoveredCard());
                }

        });
    }

    private void playCard(Card card){
        CardAction action = CardActionFactory.factory(discovered.getPlayer().getPlayerPhase(), card);
        Platform.runLater(() -> {
            updateButton(play_button, action.getButtonLabel());
            updateButton(play_IIbutton, action.getIIButtonLabel());
            updateButton(play_IIIbutton, action.getIIIButtonLabel());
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
        CardAction action = CardActionFactory.factory(discovered.getPlayer().getPlayerPhase(), card);
        Button playButton = (Button) event.getSource();
        if (playButton == play_button) {
            action.execute();
            playCard(discovered.getGame().getDiscoveredCard());
        } else if (playButton == play_IIbutton) {
            action.executeII();
            playCard(discovered.getGame().getDiscoveredCard());
        } else if (playButton == play_IIIbutton) {
            action.executeIII();
            playCard(discovered.getGame().getDiscoveredCard());
        }
    }
}
