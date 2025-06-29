package it.polimi.ingsw.psp52.view.client.gui.drawers;

import it.polimi.ingsw.psp52.model.components.Cannon;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.ImageView;

public class GuiCannonDrawer extends GuiComponentDrawer{

    private Cannon cannon;

    public GuiCannonDrawer(Cannon cannon) {
        this.cannon = cannon;
    }

    @Override
    protected void checkActivation(ImageView icon) {
        if(!cannon.isActive()){
            ColorAdjust colorAdjust = new ColorAdjust();
            colorAdjust.setSaturation(-1.0);
            icon.setEffect(colorAdjust);
        }
    }
}
