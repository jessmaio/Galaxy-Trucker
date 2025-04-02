package it.polimi.ingsw.psp52.model.components;

import it.polimi.ingsw.psp52.model.Direction;
import it.polimi.ingsw.psp52.model.Player;
import it.polimi.ingsw.psp52.model.Tile;
import it.polimi.ingsw.psp52.model.resources.Battery;
import it.polimi.ingsw.psp52.controller.visitors.ComponentVisitor;

import java.util.EnumMap;

public class Engine extends Component {
    private final int enginePower;
    private final int requiredCharge;

    public Engine(String icon,
                  Direction orientation,
                  EnumMap<Direction, Connector> connectors,
                  int enginePower,
                  int requiredCharge) {
        super("Engine", icon, orientation, connectors);
        this.enginePower = enginePower;
        this.requiredCharge = requiredCharge;
    }

    private Engine(Engine engine) {
        super(engine);
        this.enginePower = engine.enginePower;
        this.requiredCharge = engine.requiredCharge;
    }

    @Override
    public Component copy() {
        return new Engine(this);
    }

    public int getEnginePower(Player player) {
        if (activate(player)) {
            return enginePower;
        }
        return 0;
    }

    public int getRequiredCharge() {
        return requiredCharge;
    }

    @Override
    protected void checkSpecificConstraints(Tile[][] tiles) {
        if (getOrientation() != Direction.DOWN) {
            tiles[getRow()][getColumn()].setValid(false);
            return;
        }
        Component neighbor = getNeighborComponent(tiles, getOrientation());
        if (neighbor == null) {
            tiles[getRow()][getColumn()].setValid(true);
        }
        else {
            tiles[getRow()][getColumn()].setValid(false);
            tiles[neighbor.getRow()][neighbor.getColumn()].setValid(false);
        }
    }

    private boolean alwaysActive() {
        return requiredCharge == 0;
    }

    public boolean activate(Player player) {
        // Always active or ask player
        return alwaysActive() || player.getController().askActivationCost(this, new Battery(), requiredCharge);
    }

    @Override
    public boolean testType(ComponentVisitor visitor) {
        return visitor.isEngine(this);
    }
}
