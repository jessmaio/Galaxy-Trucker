package it.polimi.ingsw.psp52.view.client.gui.drawers;

import it.polimi.ingsw.psp52.model.components.CargoHold;
import it.polimi.ingsw.psp52.model.components.Component;
import it.polimi.ingsw.psp52.model.resources.Good;
import it.polimi.ingsw.psp52.model.resources.Resource;
import javafx.geometry.Insets;
import javafx.scene.layout.StackPane;

import java.util.Random;

public class GuiCargoHoldDrawer extends GuiComponentDrawer {

    private CargoHold cargoHold;

    public GuiCargoHoldDrawer(CargoHold cargoHold) {
        this.cargoHold = cargoHold;
    }

    @Override
    protected void addClickablePanes(Component component, StackPane pane, double height, double width) {
        double heightPerc = height/100;
        double widthPerc = width/100;
        switch (cargoHold.getMaxCapacity()){
            case 1:
                addOneSlot(pane, heightPerc, widthPerc);
                break;
            case 2:
                switch (cargoHold.getCargoHoldType()){
                case "Standard":
                    addTwoStandardSlots(pane, heightPerc, widthPerc);
                    break;
                case "Special":
                    addTwoSpecialSlots(pane, heightPerc, widthPerc);
                    break;
                };
                break;
            case 3:
                addThreeSlots(pane, heightPerc, widthPerc);
                break;
        }
    }

    private void addSlot(StackPane pane, Good good, double height, double width, double top, double right, double bottom, double left) {
        StackPane slot = new StackPane();
        slot.setMaxHeight(height);
        slot.setMaxWidth(width);
        StackPane.setMargin(slot, new Insets(top,right,bottom,left));
        GuiResourceDrawer.drawResource(good, slot, height, width, false);
        pane.getChildren().add(slot);
    }

    private void addOneSlot(StackPane pane, double heightPerc, double widthPerc){
        addSlot(pane, cargoHold.getGood(0),37*heightPerc,37*widthPerc, 0,1*widthPerc,0,0);
    }

    private void addTwoStandardSlots(StackPane pane, double heightPerc, double widthPerc){
        addSlot(pane, cargoHold.getGood(0),28*heightPerc,28*widthPerc, 0,0,36*widthPerc,0);
        addSlot(pane, cargoHold.getGood(1),28*heightPerc,28*widthPerc, 36*widthPerc,0,0,0);
    }

    private void addTwoSpecialSlots(StackPane pane, double heightPerc, double widthPerc){
        addSlot(pane, cargoHold.getGood(0),32*heightPerc,32*widthPerc, 35*widthPerc,1*widthPerc,0,0);
        addSlot(pane, cargoHold.getGood(1),32*heightPerc,32*widthPerc, 0,1*widthPerc,42*widthPerc,0);
    }

    private void addThreeSlots(StackPane pane, double heightPerc, double widthPerc){
        addSlot(pane, cargoHold.getGood(0),28*heightPerc,28*widthPerc, 0,0,37*widthPerc,38*widthPerc);
        addSlot(pane, cargoHold.getGood(1),28*heightPerc,28*widthPerc, 0,33*widthPerc,0,0);
        addSlot(pane, cargoHold.getGood(2),28*heightPerc,28*widthPerc, 37*widthPerc,0,0,38*widthPerc);
    }
}
