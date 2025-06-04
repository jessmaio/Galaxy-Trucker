package it.polimi.ingsw.psp52.gui;

import it.polimi.ingsw.psp52.model.Tile;
import it.polimi.ingsw.psp52.model.components.Component;
import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.image.ImageView;
import java.util.Objects;

public class GuiComponentDrawer {

    public GuiComponentDrawer() {

    }

    protected void drawComponent(Component component, StackPane pane, double height, double width) {
        if(pane != null) {
            if(component != null){
                ImageView icon;
                if(component.isDiscovered()){
                    icon = new ImageView(new Image(Objects.requireNonNull(getClass()
                            .getResourceAsStream("/galaxy_trucker_imgs/" + component.getIcon()))));
                }else{
                    icon = new ImageView(new Image(Objects.requireNonNull(getClass()
                            .getResourceAsStream("/galaxy_trucker_imgs/tiles/GT-new_tiles_16_for web157.jpg"))));
                }
                icon.setFitHeight(height);
                icon.setFitWidth(width);
                icon.setPreserveRatio(true);
                pane.getChildren().clear();
                pane.getChildren().add(icon);
                addClickablePanes(component, pane, height, width);
                switch (component.getOrientation()){
                    case UP -> pane.setRotate(0);
                    case DOWN -> pane.setRotate(180);
                    case LEFT -> pane.setRotate(-90);
                    case RIGHT -> pane.setRotate(90);
                }
            }else{
                pane.getChildren().clear();
            }
        }
    }

    protected void addClickablePanes(Component component, StackPane pane, double height, double width) {

    }

}
