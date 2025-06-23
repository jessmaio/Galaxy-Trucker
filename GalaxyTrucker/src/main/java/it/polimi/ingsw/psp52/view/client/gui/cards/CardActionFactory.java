package it.polimi.ingsw.psp52.view.client.gui.cards;

import it.polimi.ingsw.psp52.model.cards.Card;

public final class CardActionFactory {

    public static CardAction factory (Card card) {
        if (card != null) {
            return switch (card.getCardActionBaseName()){
                case "card/abandoned-ship/", "card/abandoned-station/", "card/planets/" -> new TakeActionCard(card);
                case "card/pirates/", "card/slavers/", "card/smugglers/" -> new FightActionCard(card);
                case "card/meteors/", "card/open-space/", "card/combat-zone/" -> new EventActionCard(card);
                // Stardust, Epidemic
                default -> new DefaultActionCard();
            };
        }
        return new DefaultActionCard();
    }
}
/*
 * Take Card : Nave abbandonata, Stazione abbandonata, Pianeti (?)
 *       azioni: accetta o skip, wins/losses
 * Fight Card: Schiavisti, Pirati, Contrabbandieri
 *       azioni: attivare componenti e/o battaglia, wins/losses
 * Imprevisti: Meteoriti, OpenSpace, WarZone
 *       azioni: attivare componenti o skip
 * Default: Stardust, Epidemic
 *       azioni: nessuna
 * */
