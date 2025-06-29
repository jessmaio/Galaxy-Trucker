package it.polimi.ingsw.psp52.view.client.tui.drawers.resources;

import it.polimi.ingsw.psp52.model.resources.Crew;
import it.polimi.ingsw.psp52.util.console.ConsoleColor;
import it.polimi.ingsw.psp52.util.console.ConsoleString;

public class CrewDrawer extends ResourceDrawer {
    private final Crew crew;

    public CrewDrawer(Crew crew) {
        this.crew = crew;
    }

    @Override
    protected ConsoleString getRep() {
        return switch (crew.getCrewType()) {
            case ANY -> new ConsoleString("◉", ConsoleColor.GREY);
            case HUMAN -> new ConsoleString("◉", ConsoleColor.WHITE);
            case PURPLE_ALIEN -> new ConsoleString("◉", ConsoleColor.PURPLE);
            case BROWN_ALIEN -> new ConsoleString("◉", ConsoleColor.OLIVE);
        };
    }
}
