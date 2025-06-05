package it.polimi.ingsw.psp52.gui.game.ShipBuild;

import it.polimi.ingsw.psp52.model.resources.Resource;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

import java.util.Objects;

public final class ResourceDrawer {

    public ResourceDrawer(){

    }

    public static void drawResource(Resource resource, StackPane pane, double height, double width){
        if(resource != null){
            pane.getChildren().clear();
            ImageView resourceIcon = new ImageView(new Image(Objects.requireNonNull(ResourceDrawer.class
                    .getResourceAsStream("/galaxy_trucker_imgs/" + resource.getIcon()))));
            resourceIcon.setFitHeight(height);
            resourceIcon.setFitWidth(width);
            resourceIcon.setPreserveRatio(true);
            pane.getChildren().add(resourceIcon);
        }else{
            pane.getChildren().clear();
            pane.setStyle("");
        }
    }
}
