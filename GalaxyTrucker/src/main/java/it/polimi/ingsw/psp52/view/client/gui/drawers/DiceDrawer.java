package it.polimi.ingsw.psp52.view.client.gui.drawers;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

import java.util.Objects;

public final class DiceDrawer {

    public DiceDrawer() {}

    private static void drawDiceFace(StackPane stackPane, Integer face) {
        if(face != null && face > 0 && face <= 6){
            ImageView faceIcon = new ImageView(new Image(Objects.requireNonNull(GuiResourceDrawer.class
                    .getResourceAsStream("/images/dice/" + face + ".png"))));
            faceIcon.setStyle("-fx-effect: dropshadow(gaussian, black, 4, 0.5, 0, 0);");
            faceIcon.setFitHeight(50);
            faceIcon.setFitWidth(50);
            faceIcon.setPreserveRatio(true);
            stackPane.getChildren().add(faceIcon);
        }else{
            stackPane.getChildren().clear();
        }
    }

    public static void drawDices(StackPane dice1Pane, StackPane dice2Pane, Integer[] values) {
        if(values != null && values.length > 1){
            drawDiceFace(dice1Pane, values[0]);
            drawDiceFace(dice2Pane, values[1]);
        }
    }
}
