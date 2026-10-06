package model.components;

import model.Direction;
import model.resources.CrewType;
import controller.spaceshipvisitors.ComponentVisitor;

import java.util.EnumMap;

public class LifeSupportSystem extends Component {
    private final CrewType alienType;

    public LifeSupportSystem(String icon,
                             EnumMap<Direction, Connector> connectors,
                             CrewType alienType) {
        super("Life Support System", icon, connectors);
        this.alienType = alienType;
    }

    private LifeSupportSystem(LifeSupportSystem lifeSupportSystem) {
        super(lifeSupportSystem);
        this.alienType = lifeSupportSystem.alienType;
    }

    @Override
    public Component copy() {
        return new LifeSupportSystem(this);
    }

    public CrewType getAlienType() {
        return alienType;
    }

    @Override
    public boolean testType(ComponentVisitor visitor) {
        return visitor.isLifeSupportSystem(this);
    }
}
