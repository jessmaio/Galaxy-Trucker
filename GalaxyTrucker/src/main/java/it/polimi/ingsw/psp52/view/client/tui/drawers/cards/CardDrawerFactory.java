package it.polimi.ingsw.psp52.view.client.tui.drawers.cards;

import it.polimi.ingsw.psp52.model.cards.*;
import it.polimi.ingsw.psp52.util.console.ConsoleString;

public final class CardDrawerFactory {

    private CardDrawerFactory() {

    }

    public static CardDrawer factory(Card card) {
        return switch (card) {
            case AbandonedShipCard as -> new AbandonedShipDrawer(as);
            case AbandonedStationCard as -> new AbandonedStationDrawer(as);
            case CombatZoneCard cz -> new CombatZoneDrawer(cz);
            case EpidemicCard e -> new EpidemicDrawer(e);
            case MeteorsCard m -> new MeteorsDrawer(m);
            case OpenSpaceCard os -> new OpenSpaceDrawer(os);
            case PiratesCard p -> new PiratesDrawer(p);
            case PlanetsCard p -> new PlanetsDrawer(p);
            case SlaversCard s -> new SlaversDrawer(s);
            case SmugglersCard s -> new SmugglersDrawer(s);
            case StardustCard s -> new StardustDrawer(s);
            default -> new CardDrawer() {
                @Override
                public ConsoleString[][] getMatrix() {
                    return new ConsoleString[0][0];
                }
            };
        };
    }
}
