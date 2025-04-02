package it.polimi.ingsw.psp52.model.components;

import it.polimi.ingsw.psp52.model.Direction;
import it.polimi.ingsw.psp52.model.resources.Crew;
import it.polimi.ingsw.psp52.model.resources.CrewType;
import it.polimi.ingsw.psp52.controller.visitors.ComponentVisitor;

import java.util.*;


public class Cabin extends Component {
    private final String cabinType;
    private final int housingSpace;
    private final Crew[] crew;
    private final Set<CrewType> canHouse;

    public Cabin(String icon,
                 Direction orientation,
                 EnumMap<Direction, Connector> connectors,
                 String cabinType,
                 int housingSpace) {
        super("Cabin", icon, orientation, connectors);
        this.cabinType = cabinType;
        this.housingSpace = housingSpace;
        this.crew = new Crew[2];
        this.canHouse = new HashSet<>();
        this.canHouse.add(CrewType.HUMAN);
    }

    private Cabin(Cabin cabin) {
        super(cabin);
        this.cabinType = cabin.cabinType;
        this.housingSpace = cabin.housingSpace;
        this.crew = new Crew[2];
        this.canHouse = new HashSet<>();
        this.canHouse.add(CrewType.HUMAN);
    }

    @Override
    public Component copy() {
        return new Cabin(this);
    }

    public boolean isCentral() {
        return cabinType.equals("Central");
    }

    public int getHousingSpace() {
        return housingSpace;
    }

    public boolean canHouse(CrewType crewType) {
        return canHouse.contains(crewType);
    }

    public boolean addCanHouse(CrewType crewType) {
        if (!cabinType.equals("Central")) {
            return canHouse.add(crewType);
        }
        return false;
    }

    public List<Crew> getCrew() {
        return Arrays.stream(crew).filter(Objects::nonNull).toList();
    }

    public boolean addCrew(Crew crewMember) {
        int capacity = Arrays.stream(crew).filter(Objects::nonNull).mapToInt(Crew::getHousingSpace).sum() + crewMember.getHousingSpace();
        if (canHouse(crewMember.getCrewType()) && capacity <= housingSpace) {
            for (int i = 0; i < housingSpace; i++) {
                if (crew[i] == null) {
                    crew[i] = crewMember;
                    return true;
                }
            }
        }
        return false;
    }

    public Crew removeCrew(int index) {
        if (index < 0 || index >= crew.length) {
            return null;
        }
        if (crew[index] != null) {
            Crew crewMember = crew[index];
            crew[index] = null;
            return crewMember;
        }
        return null;
    }

    @Override
    public boolean testType(ComponentVisitor visitor) {
        return visitor.isCabin(this);
    }
}
