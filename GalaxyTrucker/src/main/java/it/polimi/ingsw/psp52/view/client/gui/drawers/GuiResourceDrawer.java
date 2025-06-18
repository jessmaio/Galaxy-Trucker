package it.polimi.ingsw.psp52.view.client.gui.drawers;

import it.polimi.ingsw.psp52.model.resources.Resource;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

import java.util.Objects;

public final class GuiResourceDrawer {

    public GuiResourceDrawer(){

    }

    public static void drawResource(Resource resource, StackPane pane, double height, double width, boolean voidAndVisible){
        pane.setPrefHeight(height);
        pane.setPrefWidth(width);
        if(resource != null){
            pane.getChildren().clear();
            System.out.println(resource.getIcon());
            ImageView resourceIcon = new ImageView(new Image(Objects.requireNonNull(GuiResourceDrawer.class
                    .getResourceAsStream("/images/assets/" + resource.getIcon()))));
            resourceIcon.setFitHeight(height);
            resourceIcon.setFitWidth(width);
            resourceIcon.setPreserveRatio(true);
            pane.getChildren().add(resourceIcon);
            //pane.setStyle("-fx-background-color: yellow");
        }
        else if (voidAndVisible){
            pane.getChildren().clear();
            pane.setStyle("-fx-background-color: radial-gradient(center 50% 50%, radius 100%, rgba(128, 0, 0, 0.3), rgba(128, 0, 0, 0.8))");
        }
        else{
            pane.getChildren().clear();
            //pane.setStyle("-fx-background-color: grey");
        }
    }
}
