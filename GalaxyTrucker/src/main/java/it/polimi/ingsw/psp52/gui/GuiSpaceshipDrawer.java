package it.polimi.ingsw.psp52.gui;

import it.polimi.ingsw.psp52.model.Tile;
import javafx.scene.layout.StackPane;

public class GuiSpaceshipDrawer {

    private Tile[][] spaceship;
    private StackPane[][] stackPanes;

    public GuiSpaceshipDrawer(Tile[][] spaceship, StackPane[][] stackPanes) {
        this.spaceship = spaceship;
        this.stackPanes = stackPanes;
    }

    public void drawSpaceship() {
        for (int i = 0; i < spaceship.length; i++) {
            for (int j = 0; j < spaceship[i].length; j++) {
                if (spaceship[i][j] != null) {
                    if(spaceship[i][j].getComponent() != null){
                        //TODO: print component image in stackPanes[i][j]
                        // stackPanes[i][j] color = null
                        // removeClickListener(stackPanes[i][j])
                    }
                    else if(spaceship[i][j].isPlaceable()){
                        //TODO: stackPanes[i][j] color = green
                        // addClickListener(stackPanes[i][j])
                    }
                }
            }
        }
    }
}
