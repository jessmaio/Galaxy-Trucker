package it.polimi.ingsw.psp52.model.components;

import it.polimi.ingsw.psp52.model.Direction;
import it.polimi.ingsw.psp52.model.resources.CrewType;
import it.polimi.ingsw.psp52.controller.visitors.ComponentVisitor;

import java.util.EnumMap;

public class LifeSupportSystem extends Component {
    private final CrewType alienType;

    public LifeSupportSystem(String icon,
                             Direction orientation,
                             EnumMap<Direction, Connector> connectors,
                             CrewType alienType) {
        super("Life Support System", icon, orientation, connectors);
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
