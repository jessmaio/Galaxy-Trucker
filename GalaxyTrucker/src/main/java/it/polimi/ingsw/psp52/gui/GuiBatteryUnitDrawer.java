package it.polimi.ingsw.psp52.gui;

import it.polimi.ingsw.psp52.model.Tile;
import it.polimi.ingsw.psp52.model.components.BatteryUnit;
import it.polimi.ingsw.psp52.model.components.Component;
import it.polimi.ingsw.psp52.model.resources.Battery;
import javafx.geometry.Insets;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;

import java.util.Objects;
import java.util.Random;

public class GuiBatteryUnitDrawer extends GuiComponentDrawer{

    private BatteryUnit batteryUnit;

    public GuiBatteryUnitDrawer(BatteryUnit batteryUnit) {
        this.batteryUnit = batteryUnit;
    }

    @Override
    protected void addClickablePanes(Component component, StackPane pane, double height, double width) {
        switch (batteryUnit.getMaxCapacity()){
            case 2 -> addTwoBatteries(pane, height, width);
            case 3 -> addThreeBatteries(pane, height, width);
        }
        drawAvailableBatteries(pane, height, width);
    }

    private void drawAvailableBatteries(StackPane pane, double height, double width){
        for(int i = 1; i < pane.getChildren().size(); i++){
            ResourceDrawer.drawResource(batteryUnit.getBattery(i-1), (StackPane) pane.getChildren().get(i), height, width);
        }
    }

    private void addTwoBatteries(StackPane pane, double height, double width){
        StackPane battery1 = new StackPane();
        StackPane battery2 = new StackPane();

        double heightPerc = height/100;
        double widthPerc = width/100;

        battery1.setMaxWidth(18*widthPerc);
        battery1.setMaxHeight(43*heightPerc);
        battery2.setMaxWidth(18*widthPerc);
        battery2.setMaxHeight(43*heightPerc);

        StackPane.setMargin(battery1, new Insets(0,19*widthPerc,0,0));
        StackPane.setMargin(battery2, new Insets(0,0,0,19*widthPerc));

        battery1.setStyle("-fx-background-color: red");
        battery2.setStyle("-fx-background-color: red");
        pane.getChildren().add(battery1);
        pane.getChildren().add(battery2);

        //setCrewClickListener(battery1);
        //setCrewClickListener(battery2);
    }

    private void addThreeBatteries(StackPane pane, double height, double width){
        StackPane battery1 = new StackPane();
        StackPane battery2 = new StackPane();
        StackPane battery3 = new StackPane();

        double heightPerc = height/100;
        double widthPerc = width/100;

        battery1.setMaxWidth(18*widthPerc);
        battery1.setMaxHeight(43*heightPerc);
        battery2.setMaxWidth(18*widthPerc);
        battery2.setMaxHeight(43*heightPerc);
        battery3.setMaxWidth(18*widthPerc);
        battery3.setMaxHeight(43*heightPerc);

        StackPane.setMargin(battery1, new Insets(0,37*widthPerc,0,0));
        StackPane.setMargin(battery2, new Insets(0,0,0,0));
        StackPane.setMargin(battery3, new Insets(0,0,0,37*widthPerc));

        battery1.setStyle("-fx-background-color: red");
        battery2.setStyle("-fx-background-color: red");
        battery3.setStyle("-fx-background-color: red");

        pane.getChildren().add(battery1);
        pane.getChildren().add(battery2);
        pane.getChildren().add(battery3);

        //setCrewClickListener(battery1);
        //setCrewClickListener(battery2);
        //setCrewClickListener(battery3);
    }

    private void setCrewClickListener(StackPane crew){
        crew.setOnMouseClicked(_ -> {
            Random random = new Random();
            int color = random.nextInt(0xFFFFFF + 1);
            String hexColor = String.format("#%06X", color);
            crew.setStyle("-fx-background-color: " + hexColor);
        });
    }

}
