package it.polimi.ingsw.psp52.view.client.gui.drawers;

import it.polimi.ingsw.psp52.model.Player;
import it.polimi.ingsw.psp52.model.PlayerColor;
import it.polimi.ingsw.psp52.model.components.Cannon;
import it.polimi.ingsw.psp52.model.components.Engine;
import it.polimi.ingsw.psp52.view.client.tui.drawers.BoardDrawer;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.StackPane;

import java.util.List;
import java.util.Objects;

public final class GuiStatsDrawer {
    public GuiStatsDrawer() {}

    public static void drawStats(GridPane statsGridPane, List<Player> players) {
        statsGridPane.getChildren().clear();
        statsGridPane.getRowConstraints().clear();
        for (int i = -1; i < players.size(); i++) {
            RowConstraints newRow = new RowConstraints();
            newRow.setPrefHeight(30);
            newRow.setVgrow(Priority.SOMETIMES);
            for (int j = 0; j < 4; j++) {
                StackPane stackPane = new StackPane();
                if(i < 0){
                    switch (j){
                        case 0 -> {}
                        case 1 -> stackPane.getChildren().add(drawStatIcon("firePower"));
                        case 2 -> stackPane.getChildren().add(drawStatIcon("enginePower"));
                        case 3 -> stackPane.getChildren().add(drawStatIcon("crew"));
                    }
                }else{
                    switch (j) {
                        case 0 -> stackPane.getChildren().add(
                                //TODO: player.isConnected() invece di "true"
                                drawPlayerRocket(players.get(i).getColor(), players.get(i).isConnected()));
                        case 1 -> {
                                double firepower = players.get(i).getSpaceship().getCannons().stream().mapToDouble(Cannon::getFirepower).sum();
                                if (firepower > 0) {
                                    Crew purpleAlien = new Crew(CrewType.PURPLE_ALIEN);
                                    firepower += purpleAlien.count(players.get(i)) * 2;
                                }
                                stackPane.getChildren().add(new Label(String.valueOf(firepower)));
                            }
                        case 2 -> {
                                int enginePower = p.getSpaceship().getEngines().stream().mapToInt(Engine::getEnginePower).sum();
                                if (enginePower > 0) {
                                    Crew brownAlien = new Crew(CrewType.BROWN_ALIEN);
                                    enginePower += brownAlien.count(p) * 2;
                                }
                                stackPane.getChildren().add(new Label(String.valueOf(enginePower)));
                            }
                        case 3 -> stackPane.getChildren().add(new Label(String.valueOf(
                                players.get(i).getSpaceship().getCabins().stream().mapToInt(c -> c.getCrew().size()).sum())));
                    }

                }
                statsGridPane.add(stackPane, j, i+1);
            }
        }
    }

    private static ImageView drawPlayerRocket(PlayerColor playerColor, boolean connected){
        String color;
        if(connected){
            color = playerColor.toString().toLowerCase();
        }else{
            color = "grey";
        }
        ImageView rocketIcon = new ImageView(new Image(Objects.requireNonNull(GuiStatsDrawer.class
                .getResourceAsStream("/images/rockets/" + color +"-rocket.png"))));
        rocketIcon.setFitHeight(15);
        rocketIcon.setRotate(90);
        rocketIcon.setPreserveRatio(true);
        return rocketIcon;
    }

    private static ImageView drawStatIcon(String nameIcon){
        ImageView rocketIcon = new ImageView(new Image(Objects.requireNonNull(GuiStatsDrawer.class
                .getResourceAsStream("/images/stats/" + nameIcon +".png"))));
        rocketIcon.setFitHeight(25);
        rocketIcon.setPreserveRatio(true);
        return rocketIcon;
    }
}
