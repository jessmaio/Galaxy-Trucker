package it.polimi.ingsw.psp52.view.client.gui.drawers;

import it.polimi.ingsw.psp52.model.components.Cabin;
import it.polimi.ingsw.psp52.model.components.Component;
import javafx.geometry.Insets;
import javafx.scene.layout.StackPane;

import java.util.Random;

public class GuiCabinDrawer extends GuiComponentDrawer{

    private Cabin cabin;

    public GuiCabinDrawer(Cabin cabin) {
        this.cabin = cabin;
    }

    @Override
    protected void addClickablePanes(Component component, StackPane pane, double height, double width) {
        StackPane crew1 = new StackPane();
        StackPane crew2 = new StackPane();

        double heightPerc = height/100;
        double widthPerc = width/100;
        crew1.setMaxWidth(25*widthPerc);
        crew1.setMaxHeight(30*heightPerc);
        crew2.setMaxWidth(25*widthPerc);
        crew2.setMaxHeight(30*heightPerc);

        StackPane.setMargin(crew1, new Insets(0,26*widthPerc,0,0));
        StackPane.setMargin(crew2, new Insets(0,0,0,26*widthPerc));

        GuiResourceDrawer.drawResource(cabin.getCrew(0), crew1, 30*heightPerc, 25*widthPerc, true);
        GuiResourceDrawer.drawResource(cabin.getCrew(1), crew2, 30*heightPerc, 25*widthPerc, true);

        pane.getChildren().add(crew1);
        pane.getChildren().add(crew2);
    }

}
