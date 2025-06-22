package it.polimi.ingsw.psp52.controller.client.pages.gui.game.discover;

import it.polimi.ingsw.psp52.controller.client.pages.gui.game.GuiGamePageController;
import it.polimi.ingsw.psp52.model.Deck;
import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.model.Player;
import it.polimi.ingsw.psp52.model.Tile;
import it.polimi.ingsw.psp52.view.client.gui.drawers.GuiBoardDrawer;
import it.polimi.ingsw.psp52.view.client.gui.drawers.GuiCardDrawer;
import it.polimi.ingsw.psp52.view.client.gui.drawers.GuiComponentDrawer;
import it.polimi.ingsw.psp52.view.client.gui.drawers.GuiComponentDrawerFactory;
import it.polimi.ingsw.psp52.view.messages.Message;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TabPane;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;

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

    private final AdventureIdle adventureIdle = new AdventureIdle();

    private GuiBoardDrawer boardDrawer;
    private GuiComponentDrawer specificDrawer;
    private final GuiCardDrawer cardDrawer = new GuiCardDrawer();

    private int tempComponentTransactionSlotIndex = -1;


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
        }
    }

    private void initializeGame(Game game) {
        initializeBoard(adventureIdle.getGame().getLevel(), boardIcon);
        initializeSpaceship(adventureIdle.getPlayer(), spaceshipIcon, spaceshipGridPane);
        initializeDeck(cardDisplayed);
        addSpaceshipClickListener(spaceshipGridPane);
        boardDrawer = new GuiBoardDrawer(adventureIdle.getGame().getBoard().getPath(), adventureIdle.getGame().getLevel(), rocketsContainerPane);
        addOtherPlayersSpaceships(adventureIdle.getGame().getPlayers(), adventureIdle.getPlayer(), otherPlayersTabPane);
    }

    @Override
    protected void drawAll() {
        drawSpaceship(adventureIdle.getPlayer().getSpaceship().getTiles(), spaceshipGridPane, 100, 100, true);
        drawOtherSpaceships();
        drawRocketsOnBoard(boardDrawer, adventureIdle.getGame().getPlayers());
        boardDrawer.drawPlayerRocket(rocketIcon, adventureIdle.getPlayer().getColor());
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
        cardDrawer.drawCard(deck.getFirst().getCards().getFirst(), pane, 200, false);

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
            adventureIdle.draw();
        } catch (Exception e){
            status_label.setText("Error: " + e.getMessage());
        }
    }

    @Override
    public void forwardMessage(Message<?> message) {
    }


}
