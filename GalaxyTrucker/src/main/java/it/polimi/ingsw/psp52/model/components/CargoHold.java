package it.polimi.ingsw.psp52.model.components;

import it.polimi.ingsw.psp52.model.Direction;
import it.polimi.ingsw.psp52.model.resources.Good;
import it.polimi.ingsw.psp52.model.resources.GoodType;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.ComponentVisitor;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Objects;

public class CargoHold extends Component {
    private final String cargoHoldType;
    private final int maxCapacity;
    private final Good[] goods;

    public CargoHold(String icon,
                     EnumMap<Direction, Connector> connectors,
                     String cargoHoldType,
                     int maxCapacity) {
        super("Cargo Hold", icon, connectors);
        this.cargoHoldType = cargoHoldType;
        this.maxCapacity = maxCapacity;
        this.goods = new Good[maxCapacity];
    }

    private CargoHold(CargoHold cargoHold) {
        super(cargoHold);
        this.cargoHoldType = cargoHold.cargoHoldType;
        this.maxCapacity = cargoHold.maxCapacity;
        this.goods = new Good[cargoHold.maxCapacity];
    }

    @Override
    public Component copy() {
        CargoHold copy = new CargoHold(this);
        for (int i = 0; i < maxCapacity; i++) {
            if (goods[i] != null) {
                copy.goods[i] = goods[i].copy();
            }
        }
        return copy;
    }

    public String getCargoHoldType() {
        return cargoHoldType;
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }

    public boolean canStore(GoodType goodType) {
        return cargoHoldType.equals("Special") || goodType != GoodType.RED;
    }

    public List<Good> getGoods() {
        return Arrays.stream(goods).filter(Objects::nonNull).toList();
    }

    public Good getGood(int index) {
        if (index < 0 || index >= maxCapacity) {
            return null;
        }
        return goods[index];
    }

    public boolean addGood(Good good, int slot) {
        if (slot < 0 || slot >= maxCapacity) {
            return false;
        }
        if (canStore(good.getGoodType()) && goods[slot] == null) {
            goods[slot] = good;
            return true;
        }
        return false;
    }

    public Good removeGood(int slot) {
        if (slot < 0 || slot >= goods.length) {
            return null;
        }
        if (goods[slot] != null) {
            Good good = goods[slot];
            goods[slot] = null;
            return good;
        }
        return null;
    }

    @Override
    public boolean testType(ComponentVisitor visitor) {
        return visitor.isCargoHold(this);
    }
}
