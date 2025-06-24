package it.polimi.ingsw.psp52.view.client.gui.cards;

import it.polimi.ingsw.psp52.model.PlayerPhase;
import it.polimi.ingsw.psp52.model.cards.Card;

public final class CardActionFactory {

    public static CardAction factory (PlayerPhase playerPhase, Card card) {
        if (card != null) {
            return switch (playerPhase){
                case IDLE -> new ContinueAction(card);
                case CHOOSING -> new ChoosingAction(card);
                case LANDING -> new LandingAction(card);
                case THROWING -> new ThrowingAction(card);
                case ACTIVATING -> new ActivatingAction(card);
                case LOADING -> new LoadingAction(card);
                default -> new DefaultActionCard();
            };
        }
        return new DefaultActionCard();
    }
}
/*
 * IDLE: ContinueAction
 * CHOOSING: ChoosingAction
 * LANDING: LandingAction
 * THROWING: ThrowingAction
 * ACTIVATING: ActivatingAction
 * LOADING: LoadingAction
 * Default: DefaultActionCard
 * */
