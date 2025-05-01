package it.polimi.ingsw.psp52.model.components;

import it.polimi.ingsw.psp52.controller.spaceshipvisitors.LifeSupportSystemVisitor;
import it.polimi.ingsw.psp52.model.Direction;
import it.polimi.ingsw.psp52.model.PlayerColor;
import it.polimi.ingsw.psp52.model.Tile;
import it.polimi.ingsw.psp52.model.resources.Crew;
import it.polimi.ingsw.psp52.model.resources.CrewType;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.ComponentVisitor;

import java.util.*;

public class Cabin extends Component {
    private final String cabinType;
    private final PlayerColor color;
    private final int housingSpace;
    private final Crew[] crew;
    private final Set<CrewType> canHouse;

    public Cabin(String icon,
                 EnumMap<Direction, Connector> connectors,
                 int housingSpace) {
        super("Cabin", icon, connectors);
        this.cabinType = "Standard";
        this.color = null;
        this.housingSpace = housingSpace;
        this.crew = new Crew[2];
        this.canHouse = new HashSet<>();
        this.canHouse.add(CrewType.HUMAN);
    }

    public Cabin(String icon,
                 EnumMap<Direction, Connector> connectors,
                 PlayerColor color,
                 int housingSpace) {
        super("Cabin", icon, connectors);
        this.cabinType = "Central";
        this.color = color;
        this.housingSpace = housingSpace;
        this.crew = new Crew[2];
        this.canHouse = new HashSet<>();
        this.canHouse.add(CrewType.HUMAN);
    }

    private Cabin(Cabin cabin) {
        super(cabin);
        this.cabinType = cabin.cabinType;
        this.color = cabin.color;
        this.housingSpace = cabin.housingSpace;
        this.crew = new Crew[2];
        this.canHouse = new HashSet<>(cabin.canHouse);
    }

    @Override
    public Component copy() {
        Cabin copy = new Cabin(this);
        for (int i = 0; i < 2; i++) {
            if (crew[i] != null) {
                copy.crew[i] = crew[i].copy();
            }
        }
        copy.canHouse().addAll(canHouse);
        return copy;
    }

    public String getCabinType() {
        return cabinType;
    }

    public PlayerColor getColor() {
        return color;
    }

    public boolean isCentral() {
        return cabinType.equals("Central");
    }

    public int getHousingSpace() {
        return housingSpace;
    }

    public Set<CrewType> canHouse() {
        return canHouse;
    }

    public boolean addCanHouse(CrewType crewType) {
        if (!cabinType.equals("Central")) {
            return canHouse.add(crewType);
        }
        return false;
    }

    @Override
    public void checkIntegrity(Tile[][] tiles) {
        super.checkIntegrity(tiles);
        canHouse.clear();
        for (Direction direction : Direction.values()) {
            Component neighbor = getNeighborComponent(tiles, direction);
            if (neighbor != null && isConnectedTo(neighbor)) {
                if (new LifeSupportSystemVisitor().visit(neighbor)) {
                    LifeSupportSystem lss = (LifeSupportSystem) neighbor;
                    addCanHouse(lss.getAlienType());
                }
            }
        }
        for (int i = 0; i < crew.length; i++) {
            if (!(crew[i] == null || canHouse.contains(crew[i].getCrewType()))) {
                crew[i] = null;
            }
        }
    }

    public List<Crew> getCrew() {
        return Arrays.stream(crew).filter(Objects::nonNull).toList();
    }

    public Crew getCrew(int i) {
        if (i < 0 || i >= housingSpace) {
            return null;
        }
        return crew[i];
    }

    public boolean addCrew(Crew crewMember, int slot) {
        if (slot < 0 || slot >= crew.length) {
            return false;
        }
        int capacity = Arrays.stream(crew).filter(Objects::nonNull).mapToInt(Crew::getHousingSpace).sum() + crewMember.getHousingSpace();
        if (canHouse.contains(crewMember.getCrewType()) && capacity <= housingSpace) {
            if (crew[slot] == null) {
                crew[slot] = crewMember;
                return true;
            }
        }
        return false;
    }

    public Crew removeCrew(int slot) {
        if (slot < 0 || slot >= crew.length) {
            return null;
        }
        if (crew[slot] != null) {
            Crew crewMember = crew[slot];
            crew[slot] = null;
            return crewMember;
        }
        return null;
    }

    @Override
    public boolean testType(ComponentVisitor visitor) {
        return visitor.isCabin(this);
    }
}
