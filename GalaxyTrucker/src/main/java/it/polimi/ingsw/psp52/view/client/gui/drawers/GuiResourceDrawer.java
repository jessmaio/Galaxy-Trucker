package it.polimi.ingsw.psp52.view.client.gui.drawers;

import it.polimi.ingsw.psp52.model.resources.Resource;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

import java.util.Objects;

public final class GuiResourceDrawer {

    public GuiResourceDrawer(){

    }

    public static void drawResource(Resource resource, StackPane pane, double height, double width){
        if(resource != null){
            pane.getChildren().clear();
            ImageView resourceIcon = new ImageView(new Image(Objects.requireNonNull(GuiResourceDrawer.class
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
