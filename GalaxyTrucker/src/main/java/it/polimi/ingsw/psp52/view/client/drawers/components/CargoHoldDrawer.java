package it.polimi.ingsw.psp52.view.client.drawers.components;

import it.polimi.ingsw.psp52.model.components.CargoHold;
import it.polimi.ingsw.psp52.model.resources.Good;
import it.polimi.ingsw.psp52.util.console.ConsoleColor;
import it.polimi.ingsw.psp52.util.console.ConsoleString;

import java.util.ArrayList;
import java.util.List;

public class CargoHoldDrawer extends ComponentDrawer {
    private final CargoHold cargoHold;

    public CargoHoldDrawer(CargoHold cargoHold) {
        this.cargoHold = cargoHold;
    }

    @Override
    public void draw(int baseRow, int baseCol) {
        List<ConsoleString> goodsRep = new ArrayList<>(3);
        Good good;
        switch (cargoHold.getCargoHoldType()) {
            case "Standard" -> {
                switch (cargoHold.getMaxCapacity()) {
                    case 2 -> {
                        good = cargoHold.getGood(0);
                        if (good == null) {
                            goodsRep.add(new ConsoleString("■", ConsoleColor.WHITE));
                        }
                        else {
                            goodsRep.add(new ConsoleString("■", ConsoleColor.valueOf(good.getGoodType().name())));
                        }
                        goodsRep.add(new ConsoleString(" ", ConsoleColor.WHITE));
                        good = cargoHold.getGood(1);
                        if (good == null) {
                            goodsRep.add(new ConsoleString("■", ConsoleColor.WHITE));
                        }
                        else {
                            goodsRep.add(new ConsoleString("■", ConsoleColor.valueOf(good.getGoodType().name())));
                        }
                    }
                    case 3 -> {
                        good = cargoHold.getGood(0);
                        if (good == null) {
                            goodsRep.add(new ConsoleString("▄", ConsoleColor.WHITE));
                        }
                        else {
                            goodsRep.add(new ConsoleString("▄", ConsoleColor.valueOf(good.getGoodType().name())));
                        }
                        good = cargoHold.getGood(1);
                        if (good == null) {
                            goodsRep.add(new ConsoleString("▀", ConsoleColor.WHITE));
                        }
                        else {
                            goodsRep.add(new ConsoleString("▀", ConsoleColor.valueOf(good.getGoodType().name())));
                        }
                        good = cargoHold.getGood(2);
                        if (good == null) {
                            goodsRep.add(new ConsoleString("▄", ConsoleColor.WHITE));
                        }
                        else {
                            goodsRep.add(new ConsoleString("▄", ConsoleColor.valueOf(good.getGoodType().name())));
                        }
                    }
                }
            }
            case "Special" -> {
                switch (cargoHold.getMaxCapacity()) {
                    case 1 -> {
                        goodsRep.add(new ConsoleString("╬", ConsoleColor.FUCHSIA));
                        good = cargoHold.getGood(0);
                        if (good == null) {
                            goodsRep.add(new ConsoleString("■", ConsoleColor.WHITE));
                        }
                        else {
                            goodsRep.add(new ConsoleString("■", ConsoleColor.valueOf(good.getGoodType().name())));
                        }
                        goodsRep.add(new ConsoleString("╬", ConsoleColor.FUCHSIA));
                    }
                    case 2 -> {
                        good = cargoHold.getGood(0);
                        if (good == null) {
                            goodsRep.add(new ConsoleString("■", ConsoleColor.WHITE));
                        }
                        else {
                            goodsRep.add(new ConsoleString("■", ConsoleColor.valueOf(good.getGoodType().name())));
                        }
                        goodsRep.add(new ConsoleString("╬", ConsoleColor.FUCHSIA));
                        good = cargoHold.getGood(1);
                        if (good == null) {
                            goodsRep.add(new ConsoleString("■", ConsoleColor.WHITE));
                        }
                        else {
                            goodsRep.add(new ConsoleString("■", ConsoleColor.valueOf(good.getGoodType().name())));
                        }
                    }
                }
            }
        }
        ConsoleString[][] componentMatrix = new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, goodsRep.get(0), goodsRep.get(1), goodsRep.get(2), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        };
        print(combineWithConnectors(cargoHold, componentMatrix), baseRow, baseCol);
    }
}
