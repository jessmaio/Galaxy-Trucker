package it.polimi.ingsw.psp52.controller.client.pages.gui.game.discover;

import it.polimi.ingsw.psp52.controller.client.pages.gui.game.GuiGamePageController;
import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.cards.Card;
import it.polimi.ingsw.psp52.view.client.gui.drawers.*;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import javafx.animation.RotateTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TabPane;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.transform.Rotate;
import javafx.util.Duration;

import java.util.Map;
import java.util.NoSuchElementException;

public class AdventureIdleController extends GuiGamePageController {
    @FXML private Label status_label;
    @FXML private ImageView boardIcon;
    @FXML private ImageView spaceshipIcon;
    @FXML private ImageView rocketIcon;
    @FXML private GridPane statsGridPane;
    @FXML private Label playerName;

    @FXML private GridPane spaceshipGridPane;
    @FXML private AnchorPane rocketsContainerPane;
    @FXML private TabPane otherPlayersTabPane;
    @FXML private StackPane cardDisplayed;

    @FXML private AnchorPane creditsAnchorPane;

    @FXML private Button draw_button;
    @FXML private Button abandon_button;

    private final AdventureIdle adventureIdle = new AdventureIdle();

    private GuiBoardDrawer boardDrawer;
    private final GuiCardDrawer cardDrawer = new GuiCardDrawer();

    private final int cardSize = 270;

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

            Player leader = adventureIdle.getGame().getActivePlayers().stream().filter(player ->
                            player.getPlayerPhase().equals(PlayerPhase.IDLE))
                    .findFirst().orElseThrow(() -> new NoSuchElementException("No Leader player found"));

            Platform.runLater(() -> {
                if (adventureIdle.getPlayer().getPlayerPhase() == PlayerPhase.WAITING) {
                    status_label.setText("Wait for " + leader.getUser().getUsername() + " to draw a card");
                    setVisibility(draw_button, false);
                    status_label.setTextFill(Color.RED);
                } else {
                    status_label.setText("Draw a card !");
                    status_label.setTextFill(Color.GREEN);
                }
            });
        }
    }

    private void initializeGame(Game game) {
        initializeBoard(adventureIdle.getGame().getLevel(), boardIcon);
        initializeSpaceship(adventureIdle.getPlayer(), spaceshipIcon, spaceshipGridPane);
        initializeDeck(cardDisplayed);
        addSpaceshipClickListener(spaceshipGridPane);
        boardDrawer = new GuiBoardDrawer(adventureIdle.getGame().getBoard().getPath(), adventureIdle.getGame().getLevel(), rocketsContainerPane);
        addOtherPlayersSpaceships(adventureIdle.getGame().getPlayers(), adventureIdle.getPlayer(), otherPlayersTabPane);
        //boardDrawer.drawPlayerRocket(rocketIcon, adventureIdle.getPlayer().getColor());
        playerName.setText(adventureIdle.getPlayer().getUser().getDisplayUsername(10));
        Color color = Color.valueOf(adventureIdle.getPlayer().getColor().toString().toLowerCase());
        if(color == Color.YELLOW){
            color = Color.DARKGOLDENROD;
        }
        playerName.setTextFill(color);
    }

    @Override
    protected void drawAll() {
        drawSpaceship(adventureIdle.getPlayer().getSpaceship().getTiles(), spaceshipGridPane, 100, 100, true);
        drawOtherSpaceships();
        drawRocketsOnBoard(boardDrawer, adventureIdle.getGame().getPlayers());
        CreditDrawer.drawCredits(creditsAnchorPane, adventureIdle.getPlayer().getCredits());
        GuiStatsDrawer.drawStats(statsGridPane, adventureIdle.getGame().getActivePlayers());
    }

    private void drawSpaceship(Tile[][] spaceshipTiles, GridPane spaceshipGridPane, double hComponent, double wComponent, boolean slotClickable) {
        if(spaceshipTiles != null && spaceshipGridPane != null) {
            for (int i = 0; i < spaceshipTiles.length; i++) {
                for (int j = 0; j < spaceshipTiles[i].length; j++) {
                    StackPane gridPaneCell = getGridPaneCell(spaceshipGridPane, i, j);
                    if(gridPaneCell != null){
                        GuiComponentDrawer genericDrawer;
                        genericDrawer = GuiComponentDrawerFactory.factory(spaceshipTiles[i][j].getComponent());
                        genericDrawer.drawComponent(spaceshipTiles[i][j].getComponent(), gridPaneCell, hComponent, wComponent, true);
                    }
                }
            }
        }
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
        Card card = adventureIdle.getGame().getPiles().getFirst().getCards().getLast();
        if(card == null || adventureIdle.getGame().getPiles().isEmpty()){
                status_label.setText("No cards in the deck");
                return;
            }
        cardDrawer.drawCard(card, pane, cardSize, false);
    }

    private void drawDeck(){
        if (adventureIdle.getGame().getPiles().isEmpty() ||
                adventureIdle.getGame().getPiles().getFirst().getCards().isEmpty()) {
            status_label.setText("No cards in the deck");
            return;
        }
        Card card = adventureIdle.getGame().getPiles().getFirst().getCards().getLast();

        // Rotation animation, after completing : Server call -> adventureIdle.draw();
        RotateTransition flipOut = new RotateTransition(Duration.millis(200), cardDisplayed);
        flipOut.setFromAngle(180);
        flipOut.setToAngle(90);
        flipOut.setAxis(Rotate.Y_AXIS);
        flipOut.setOnFinished(event -> {
            cardDisplayed.getChildren().clear();
            cardDrawer.drawCard(card, cardDisplayed, cardSize, true);
            RotateTransition flipIn = new RotateTransition(Duration.millis(200), cardDisplayed);
            flipIn.setFromAngle(90);
            flipIn.setToAngle(0);
            flipIn.setAxis(Rotate.Y_AXIS);
            flipIn.setOnFinished(e -> adventureIdle.draw());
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
        } catch (Exception e){
            status_label.setText("Error: " + e.getMessage());
        }
    }

    @Override
    public void forwardMessage(Message<?> message) {
        Player leader = adventureIdle.getGame().getActivePlayers().stream().filter(player ->
                        player.getPlayerPhase().equals(PlayerPhase.IDLE))
                .findFirst().orElseThrow(() -> new NoSuchElementException("No Leader player found"));

        if (message.getType().equals(ServerMessageType.GAME_MODEL.name())) {
            Game game;
            try {
                game = (Game) message.getBody();
            }
            catch (ClassCastException e) {
                return;
            }
            if (game == null) return;
            if (adventureIdle.needsUpdate(game.getSerial())) {
                Platform.runLater(() -> {
                    adventureIdle.setGame(game);
                    drawAll();
                });
            }
        }

        Platform.runLater(() -> {
            if (adventureIdle.getPlayer().getPlayerPhase() == PlayerPhase.WAITING) {
                status_label.setText("Wait for " + leader.getUser().getUsername() + " to draw a card");
                setVisibility(draw_button, false);
                status_label.setTextFill(Color.RED);
            } else if (adventureIdle.getPlayer().hasAbandoned()) {
                status_label.setText("You've abandoned the trip: wait until it's finished");
                setVisibility(draw_button, false);
                setVisibility(abandon_button, false);
            }else {
                setVisibility(draw_button, true);
                status_label.setText("Draw a card !");
                status_label.setTextFill(Color.GREEN);
            }
        });
    }

}
