package it.polimi.ingsw.psp52.model.components;

import it.polimi.ingsw.psp52.model.Direction;
import it.polimi.ingsw.psp52.controller.visitors.ComponentVisitor;

import java.util.EnumMap;

public class SewerPipes extends Component {
    public SewerPipes(String icon,
                      Direction orientation,
                      EnumMap<Direction, Connector> connectors) {
        super("Sewer Pipes", icon, orientation, connectors);
    }

    private SewerPipes(SewerPipes sewerPipes) {
        super(sewerPipes);
    }

    @Override
    public Component copy() {
        return new SewerPipes(this);
    }

    @Override
    public boolean testType(ComponentVisitor visitor) {
        return visitor.isDefault(this);
    }
}
