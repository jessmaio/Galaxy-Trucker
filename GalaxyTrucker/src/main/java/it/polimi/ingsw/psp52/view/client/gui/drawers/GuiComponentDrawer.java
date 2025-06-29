package it.polimi.ingsw.psp52.view.client.gui.drawers;

import it.polimi.ingsw.psp52.model.components.Component;
import javafx.scene.effect.InnerShadow;
import javafx.scene.image.Image;
import javafx.scene.layout.StackPane;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;

import java.util.Objects;

public class GuiComponentDrawer {

    public GuiComponentDrawer() {

    }

    public void drawComponent(Component component, StackPane pane, double height, double width, boolean valid) {
        if(pane != null) {
            if(component != null){
                ImageView icon;
                if(component.isDiscovered()){
                    icon = new ImageView(new Image(Objects.requireNonNull(getClass()
                            .getResourceAsStream("/images/" + component.getIcon()))));
                }else{
                    icon = new ImageView(new Image(Objects.requireNonNull(getClass()
                            .getResourceAsStream("/images/tiles/GT-new_tiles_16_for web157.jpg"))));
                }
                icon.setFitHeight(height);
                icon.setFitWidth(width);
                icon.setPreserveRatio(true);
                icon.setSmooth(true);
                pane.getChildren().clear();
                pane.getChildren().add(icon);
                addClickablePanes(component, pane, height, width);
                checkActivation(icon);
                if(!valid){
                    InnerShadow innerShadow = new InnerShadow();
                    innerShadow.setColor(Color.RED);
                    innerShadow.setRadius(40.0);
                    innerShadow.setChoke(0.0);
                    icon.setEffect(innerShadow);
                }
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

    protected void checkActivation(ImageView icon) {

    }

}
