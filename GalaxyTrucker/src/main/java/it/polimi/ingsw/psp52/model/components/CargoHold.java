package it.polimi.ingsw.psp52.model.components;

import it.polimi.ingsw.psp52.model.Direction;
import it.polimi.ingsw.psp52.model.resources.Good;
import it.polimi.ingsw.psp52.model.resources.GoodType;
import it.polimi.ingsw.psp52.controller.visitors.ComponentVisitor;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Objects;

public class CargoHold extends Component {
    private final String cargoHoldType;
    private final int maxCapacity;
    private int capacity;
    private final Good[] goods;

    public CargoHold(String icon,
                     Direction orientation,
                     EnumMap<Direction, Connector> connectors,
                     String cargoHoldType,
                     int maxCapacity) {
        super("Cargo Hold", icon, orientation, connectors);
        this.cargoHoldType = cargoHoldType;
        this.maxCapacity = maxCapacity;
        this.capacity = 0;
        this.goods = new Good[maxCapacity];
    }

    private CargoHold(CargoHold cargoHold) {
        super(cargoHold);
        this.cargoHoldType = cargoHold.cargoHoldType;
        this.maxCapacity = cargoHold.maxCapacity;
        this.capacity = 0;
        this.goods = new Good[cargoHold.maxCapacity];
    }

    @Override
    public Component copy() {
        return new CargoHold(this);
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

    public boolean addGood(Good good) {
        if (canStore(good.getGoodType()) && capacity < maxCapacity) {
            for (int i = 0; i < maxCapacity; i++) {
                if (goods[i] == null) {
                    goods[i] = good;
                    capacity++;
                    return true;
                }
            }
        }
        return false;
    }

    public Good removeGood(int index) {
        if (index < 0 || index >= goods.length) {
            return null;
        }
        if (goods[index] != null) {
            Good good = goods[index];
            goods[index] = null;
            capacity--;
            return good;
        }
        return null;
    }

    @Override
    public boolean testType(ComponentVisitor visitor) {
        return visitor.isCargoHold(this);
    }
}
