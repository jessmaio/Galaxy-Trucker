package it.polimi.ingsw.psp52.model;

import java.util.EnumMap;

public class SewerPipes extends Component {
    public SewerPipes(String icon,
                      boolean connected,
                      Direction orientation,
                      EnumMap<Direction, Connector> connectors) {
        super("SewerPipes", icon, connected, orientation, connectors);
    }
}
