package it.polimi.ingsw.psp52.model;

import java.util.EnumMap;

public class LifeSupportSystem extends Component {
    String alienColor;

    public LifeSupportSystem(String icon,
                             boolean connected,
                             Direction orientation,
                             EnumMap<Direction, Connector> connectors,
                             String alienColor) {
        super("LifeSupportSystem", icon, connected, orientation, connectors);
        this.alienColor = alienColor;
    }

     public String getAlienColor() {
        return alienColor;
     }
}
