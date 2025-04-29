package it.polimi.ingsw.psp52.view.client.drawers.components;

import it.polimi.ingsw.psp52.model.components.Cabin;
import it.polimi.ingsw.psp52.model.resources.Crew;
import it.polimi.ingsw.psp52.util.console.ConsoleColor;
import it.polimi.ingsw.psp52.util.console.ConsoleString;

import java.util.ArrayList;
import java.util.List;

public class CabinDrawer extends ComponentDrawer {
    private final Cabin cabin;

    public CabinDrawer(Cabin cabin) {
        this.cabin = cabin;
    }

    @Override
    public void draw(int baseRow, int baseCol) {
        List<ConsoleString> crewRep = new ArrayList<>(3);
        for (int i = 0; i < cabin.getHousingSpace(); i++) {
            Crew crew = cabin.getCrew(i);
            if (crew == null) {
                crewRep.add(new ConsoleString(" ", ConsoleColor.WHITE));
            }
            else {
                switch (crew.getCrewType()) {
                    case HUMAN -> crewRep.add(new ConsoleString("◉", ConsoleColor.WHITE));
                    case PURPLE_ALIEN -> crewRep.add(new ConsoleString("◉", ConsoleColor.PURPLE));
                    case BROWN_ALIEN -> crewRep.add(new ConsoleString("◉", ConsoleColor.OLIVE));
                }
            }
        }
        while (crewRep.size() < 3) {
            crewRep.add(1, new ConsoleString("◎", ConsoleColor.WHITE));
        }
        ConsoleString[][] componentMatrix = new ConsoleString[][]{
                new ConsoleString[]{ blank, blank, blank, blank, blank },
                new ConsoleString[]{ blank, crewRep.get(0), crewRep.get(1), crewRep.get(2), blank },
                new ConsoleString[]{ blank, blank, blank, blank, blank },
        };
        print(combineWithConnectors(cabin, componentMatrix), baseRow, baseCol);
    }
}
