package view.client.tui.drawers.resources;

import model.resources.Crew;
import util.console.ConsoleColor;
import util.console.ConsoleString;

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
