package view.client.tui.drawers.resources;

import model.resources.*;

public final class ResourceDrawerFactory {

    private ResourceDrawerFactory() {

    }

    public static ResourceDrawer factory(Resource resource) {
        return switch (resource) {
            case Battery b -> new BatteryDrawer(b);
            case Crew c -> new CrewDrawer(c);
            case Good g -> new GoodDrawer(g);
            default -> null;
        };
    }
}
