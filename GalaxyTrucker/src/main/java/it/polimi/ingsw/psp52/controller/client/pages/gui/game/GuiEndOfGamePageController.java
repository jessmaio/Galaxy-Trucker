package it.polimi.ingsw.psp52.controller.client.pages.gui.game;

import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.model.Player;
import it.polimi.ingsw.psp52.view.client.gui.drawers.GuiComponentDrawer;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import it.polimi.ingsw.psp52.view.messages.dto.GameResults;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class GuiEndOfGamePageController extends GuiGamePageController {
    private final GuiEndOfGamePage endOfGame  = new GuiEndOfGamePage();
    private GameResults[] gameResults;

    @FXML private GridPane tableGridPane;
    @FXML private TilePane discardPileTilePane;
    @FXML private ScrollPane discardPileScrollPane;

    @Override
    public void loadWithParams(Map<String, Object> params) {
        endOfGame.setCurrentGameSerial(-1);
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
            endOfGame.setGame(game);

            //TODO
            gameResults = gameResultsGenerator(game);
            drawAll();
        }
    }

    @Override
    public void forwardMessage(Message<?> message) {
        if (message.getType().equals(ServerMessageType.GAME_RESULTS.name())) {
            Game game;
            try {
                gameResults = (GameResults[]) message.getBody();
                drawAll();
            }
            catch (ClassCastException e) {
                return;
            }
        }
    }

    @FXML
    public void initialize() {
        super.setContentRoot(this.contentRoot);
    }

    //TODO
    private GameResults[] gameResultsGenerator(Game game) {
        List<GameResults> results = new ArrayList<>();
        for(Player player : game.getPlayers()) {
            results.add(new GameResults(player, 10, 20, 1,40, 16));
        }
        return results.toArray(GameResults[]::new);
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
        if(!endOfGame.getPlayer().getDiscardPile().isEmpty()){
            GuiComponentDrawer genericDrawer = new GuiComponentDrawer();
            discardPileTilePane.setHgap(10);
            discardPileTilePane.setVgap(10);
            discardPileTilePane.setPadding(new Insets(20, 0, 20, 20));
            discardPileTilePane.setPrefColumns(endOfGame.getPlayer().getDiscardPile().size());
            for (int i = 0; i < endOfGame.getPlayer().getDiscardPile().size(); i++) {
                StackPane componentPane = new StackPane();
                genericDrawer.drawComponent(endOfGame.getPlayer().getDiscardPile().get(i), componentPane, 100, 100, true);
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
        switch (index) {
            case 0 -> label.setText(gameResults.player().getUser().getDisplayUsername(10));
            case 1 -> label.setText(String.valueOf(gameResults.finishReward()));
            case 2 -> label.setText(String.valueOf(gameResults.goodsValue()));
            case 3 -> label.setText(String.valueOf(gameResults.bestShipAward()));
            case 4 -> label.setText(String.valueOf(gameResults.componentsPenalty()));
            case 5 -> label.setText(String.valueOf(gameResults.totalCredits()));
        }
        stackPane.getChildren().add(label);
    }

    @FXML
    public void exit() {
        
    }
}
