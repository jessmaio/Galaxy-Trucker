package view.client.gui.drawers;

import model.components.Engine;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.ImageView;

public class GuiEngineDrawer extends GuiComponentDrawer{

    private Engine engine;

    public GuiEngineDrawer(Engine engine) {
        this.engine = engine;
    }

    @Override
    protected void checkActivation(ImageView icon) {
        if(!engine.isActive()){
            ColorAdjust colorAdjust = new ColorAdjust();
            colorAdjust.setSaturation(-1.0);
            icon.setEffect(colorAdjust);
        }
    }
}
