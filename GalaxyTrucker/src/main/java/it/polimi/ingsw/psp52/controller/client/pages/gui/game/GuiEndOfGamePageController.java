package it.polimi.ingsw.psp52.controller.client.pages.gui.game;

import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.model.Player;
import it.polimi.ingsw.psp52.view.client.gui.drawers.GuiComponentDrawer;
import it.polimi.ingsw.psp52.view.messages.dto.GameResults;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.SplitPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import java.util.*;

public class GuiEndOfGamePageController extends GuiGamePageController {
    private final GuiEndOfGamePage endOfGame  = new GuiEndOfGamePage();
    private GameResults[] gameResults;
    private Player player;

    @FXML private GridPane tableGridPane;
    @FXML private TilePane discardPileTilePane;
    @FXML private ScrollPane discardPileScrollPane;

    @Override
    public void loadWithParams(Map<String, Object> params) {
        try {
            gameResults = (GameResults[]) params.get("game_results");
            Arrays.stream(gameResults)
                    .map(GameResults::player)
                    .filter((p) -> p.getUser().equals(ClientController.getInstance().getUser()))
                    .findFirst().ifPresent((p) -> this.player = p);
        }
        catch (ClassCastException e) {
            System.out.println("Error load with Params End Game: " + e.getMessage());
        }
        drawAll();
    }

    /*
    @Override
    public void forwardMessage(Message<?> message) {
        if (message.getType().equals(ServerMessageType.GAME_RESULTS.name())) {
            Game game;
            try {
                //gameResults = (GameResults[]) message.getBody();
                drawAll();
            }
            catch (ClassCastException e) {
                return;
            }
        }
    }

    private GameResults[] gameResultsGenerator(Game game) {
        List<GameResults> results = new ArrayList<>();
        for(Player player : game.getPlayers()) {
            results.add(new GameResults(player, 10, 20, 1,40, 16));
        }
        return results.toArray(GameResults[]::new);
    }

     */

    @FXML
    public void initialize() {
        super.setContentRoot(this.contentRoot);
    }

    private void drawTable(){
        for(int i = 0; i < gameResults.length; i++) {
            RowConstraints rowConstraints = new RowConstraints();
            rowConstraints.setPrefHeight(30);
            rowConstraints.setVgrow(Priority.SOMETIMES);
            tableGridPane.getRowConstraints().add(rowConstraints);
            for(int j = 0; j < 6; j++){
                StackPane stackPane = new StackPane();
                addToStackPane(stackPane, j, gameResults[i]);
                tableGridPane.add(stackPane, j, i+1);
            }
        }
    }

    private void drawDiscardPile(){
        if(!player.getDiscardPile().isEmpty()){
            GuiComponentDrawer genericDrawer = new GuiComponentDrawer();
            discardPileTilePane.setHgap(10);
            discardPileTilePane.setVgap(10);
            discardPileTilePane.setPadding(new Insets(20, 0, 20, 20));
            discardPileTilePane.setPrefColumns(player.getDiscardPile().size());
            for (int i = 0; i < player.getDiscardPile().size(); i++) {
                StackPane componentPane = new StackPane();
                genericDrawer.drawComponent(player.getDiscardPile().get(i), componentPane, 100, 100, true);
                discardPileTilePane.getChildren().add(componentPane);
            }
        }else{
            discardPileScrollPane.setVisible(false);
        }
    }

    @Override
    protected void drawAll(){
        drawTable();
        drawDiscardPile();
    }

    private void addToStackPane(StackPane stackPane, int index, GameResults gameResults) {
        Label label = new Label();
        label.setFont(Font.font(24));
        switch (index) {
            case 0 -> {
                label.setTextFill(Color.valueOf(gameResults.player().getColor().toString().toLowerCase()));
                label.setText(gameResults.player().getUser().getDisplayUsername(10));}
            case 1 -> label.setText(String.valueOf(gameResults.finishReward()));
            case 2 -> label.setText(String.valueOf(gameResults.goodsValue()));
            case 3 -> drawBestShipAward(stackPane, gameResults.bestShipAward());
            case 4 -> label.setText(String.valueOf(gameResults.componentsPenalty()));
            case 5 -> label.setText(String.valueOf(gameResults.totalCredits()));
        }
        if(stackPane.getChildren().isEmpty()){
            stackPane.getChildren().add(label);
        }
    }

    private void drawBestShipAward(StackPane stackPane, int bestShipAward){
        if(bestShipAward != 0){
            ImageView bestShipAwardIcon = new ImageView(new Image(Objects.requireNonNull(getClass()
                    .getResourceAsStream("/images/rockets/launch.png"))));
            bestShipAwardIcon.setFitHeight(30);
            bestShipAwardIcon.setFitWidth(30);
            bestShipAwardIcon.setPreserveRatio(true);
            stackPane.getChildren().add(bestShipAwardIcon);
        }
    }

    @FXML
    public void exit() {
        endOfGame.exit();
    }
}
