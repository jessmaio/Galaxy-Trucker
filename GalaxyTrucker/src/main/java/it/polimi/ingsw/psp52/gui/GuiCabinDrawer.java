package it.polimi.ingsw.psp52.gui;

import it.polimi.ingsw.psp52.model.Tile;
import it.polimi.ingsw.psp52.model.components.Cabin;
import it.polimi.ingsw.psp52.model.components.Component;
import javafx.geometry.Insets;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;

import java.util.Objects;
import java.util.Random;

public class GuiCabinDrawer extends GuiComponentDrawer{

    private Cabin cabin;

    public GuiCabinDrawer(Cabin cabin) {
        this.cabin = cabin;
    }

    @Override
    protected void addClickablePanes(Component component, StackPane pane, double height, double width) {
        StackPane crew1 = new StackPane();
        StackPane crew2 = new StackPane();

        double heightPerc = height/100;
        double widthPerc = width/100;
        crew1.setMaxWidth(15*widthPerc);
        crew1.setMaxHeight(20*heightPerc);
        crew2.setMaxWidth(15*widthPerc);
        crew2.setMaxHeight(20*heightPerc);

        StackPane.setMargin(crew1, new Insets(0,30*widthPerc,0,0));
        StackPane.setMargin(crew2, new Insets(0,0,0,30*widthPerc));

        crew1.setStyle("-fx-background-color: red");
        crew2.setStyle("-fx-background-color: red");

        pane.getChildren().add(crew1);
        pane.getChildren().add(crew2);

        //setCrewClickListener(crew1);
        //setCrewClickListener(crew2);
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
