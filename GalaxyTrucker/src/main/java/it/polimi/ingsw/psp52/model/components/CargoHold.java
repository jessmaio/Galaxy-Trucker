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

    /**
     * Checks whether this cargo hold can store the {@code goodType}.
     * @param goodType          the good type to check if the cargo hold can store
     * @return                  true if the cargo hold can store the good type
     */
    public boolean canStore(GoodType goodType) {
        return cargoHoldType.equals("Special") || goodType != GoodType.RED;
    }

    /**
     * Gets all the non-null goods stored in this cargo hold.
     * @return              a list of the non-null goods housed in this cargo hold
     */
    public List<Good> getGoods() {
        return Arrays.stream(goods).filter(Objects::nonNull).toList();
    }

    /**
     * Gets the good in the specified {@code slot}.
     * @param slot          the specified cargo hold slot
     * @return              the good if present, null if {@code slot} is out of bounds or if the slot is empty
     */
    public Good getGood(int slot) {
        if (slot < 0 || slot >= maxCapacity) {
            return null;
        }
        return goods[slot];
    }

    /**
     * Adds {@code good} to the specified cargo hold's {@code slot}.
     * @param good          the good to add
     * @param slot          the specified cargo hold's slot
     * @return              true if the add operation has been successful (the slot is valid and empty), false otherwise
     */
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

    /**
     * Removes the good from the specified cargo hold's {@code slot}.
     * @param slot      the specified cargo hold's slot
     * @return          the removed good if the slot is valid and the good is present, otherwise null
     */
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
