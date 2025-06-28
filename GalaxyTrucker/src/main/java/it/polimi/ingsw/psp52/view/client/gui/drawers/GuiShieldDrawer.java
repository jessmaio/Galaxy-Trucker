package it.polimi.ingsw.psp52.view.client.gui.drawers;

import it.polimi.ingsw.psp52.model.components.Shield;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.ImageView;

public class GuiShieldDrawer extends GuiComponentDrawer{

    private Shield shield;

    public GuiShieldDrawer(Shield shield) {
        this.shield = shield;
    }

    @Override
    protected void checkActivation(ImageView icon) {
        if(!shield.isActive()){
            ColorAdjust colorAdjust = new ColorAdjust();
            colorAdjust.setSaturation(-1.0);
            icon.setEffect(colorAdjust);
        }
    }
}
