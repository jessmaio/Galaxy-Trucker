package it.polimi.ingsw.psp52.view.client.gui.drawers;

import it.polimi.ingsw.psp52.model.components.CargoHold;
import it.polimi.ingsw.psp52.model.components.Component;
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

    private void addSlot(StackPane pane, double height, double width, double top, double right, double bottom, double left) {
        StackPane slot1 = new StackPane();

        slot1.setMaxHeight(height);
        slot1.setMaxWidth(width);

        StackPane.setMargin(slot1, new Insets(top,right,bottom,left));

        slot1.setStyle("-fx-background-color: red");

        pane.getChildren().add(slot1);

        //setSlotClickListener(slot1);
    }

    private void addOneSlot(StackPane pane, double heightPerc, double widthPerc){
        addSlot(pane,37*heightPerc,37*widthPerc, 0,1*widthPerc,0,0);
        /*
        StackPane slot1 = new StackPane();

        slot1.setMaxWidth(37);
        slot1.setMaxHeight(37);

        StackPane.setMargin(slot1, new Insets(0,0,0,0));

        slot1.setStyle("-fx-background-color: red");

        pane.getChildren().add(slot1);

        setCrewClickListener(slot1);

         */
    }

    private void addTwoStandardSlots(StackPane pane, double heightPerc, double widthPerc){
        addSlot(pane,28*heightPerc,28*widthPerc, 0,0,36*widthPerc,0);
        addSlot(pane,28*heightPerc,28*widthPerc, 36*widthPerc,0,0,0);
        /*
        StackPane slot1 = new StackPane();
        StackPane slot2 = new StackPane();

        slot1.setMaxWidth(28);
        slot1.setMaxHeight(28);
        slot2.setMaxWidth(28);
        slot2.setMaxHeight(28);

        StackPane.setMargin(slot1, new Insets(0,0,36,0));
        StackPane.setMargin(slot2, new Insets(36,0,0,0));

        slot1.setStyle("-fx-background-color: red");
        slot2.setStyle("-fx-background-color: red");

        pane.getChildren().add(slot1);
        pane.getChildren().add(slot2);

        setSlotClickListener(slot1);
        setSlotClickListener(slot2);

         */
    }

    private void addTwoSpecialSlots(StackPane pane, double heightPerc, double widthPerc){
        addSlot(pane,32*heightPerc,32*widthPerc, 35*widthPerc,1*widthPerc,0,0);
        addSlot(pane,32*heightPerc,32*widthPerc, 0,1*widthPerc,42*widthPerc,0);
        /*
        StackPane slot1 = new StackPane();
        StackPane slot2 = new StackPane();

        slot1.setMaxWidth(28);
        slot1.setMaxHeight(28);
        slot2.setMaxWidth(28);
        slot2.setMaxHeight(28);

        StackPane.setMargin(slot1, new Insets(0,0,36,0));
        StackPane.setMargin(slot2, new Insets(36,0,0,0));

        slot1.setStyle("-fx-background-color: red");
        slot2.setStyle("-fx-background-color: red");

        pane.getChildren().add(slot1);
        pane.getChildren().add(slot2);

        setSlotClickListener(slot1);
        setSlotClickListener(slot2);

         */
    }

    private void addThreeSlots(StackPane pane, double heightPerc, double widthPerc){
        addSlot(pane,28*heightPerc,28*widthPerc, 0,0,37*widthPerc,38*widthPerc);
        addSlot(pane,28*heightPerc,28*widthPerc, 0,33*widthPerc,0,0);
        addSlot(pane,28*heightPerc,28*widthPerc, 37*widthPerc,0,0,38*widthPerc);
        /*
        StackPane slot1 = new StackPane();
        StackPane slot2 = new StackPane();
        StackPane slot3 = new StackPane();

        slot1.setMaxWidth(28);
        slot1.setMaxHeight(28);
        slot2.setMaxWidth(28);
        slot2.setMaxHeight(28);
        slot3.setMaxWidth(28);
        slot3.setMaxHeight(28);

        StackPane.setMargin(slot1, new Insets(0,0,37,38));
        StackPane.setMargin(slot2, new Insets(0,33,0,0));
        StackPane.setMargin(slot3, new Insets(37,0,0,38));

        slot1.setStyle("-fx-background-color: red");
        slot2.setStyle("-fx-background-color: red");
        slot3.setStyle("-fx-background-color: red");

        pane.getChildren().add(slot1);
        pane.getChildren().add(slot2);
        pane.getChildren().add(slot3);

        setSlotClickListener(slot1);
        setSlotClickListener(slot2);
        setSlotClickListener(slot3);

         */
    }

    private void setSlotClickListener(StackPane crew){
        crew.setOnMouseClicked(_ -> {
            Random random = new Random();
            int color = random.nextInt(0xFFFFFF + 1);
            String hexColor = String.format("#%06X", color);
            crew.setStyle("-fx-background-color: " + hexColor);
        });
    }

}
