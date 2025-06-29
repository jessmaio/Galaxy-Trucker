package it.polimi.ingsw.psp52.model;

import it.polimi.ingsw.psp52.model.cards.Card;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Deck implements Serializable {
    private final List<Card> cards;

    public Deck() {
        cards = new ArrayList<>();
    }

    public List<Card> getCards() {
        return cards;
    }

    public void add(Card card) {
        cards.add(card);
    }

    public void addAll(List<Card> cards) {
        this.cards.addAll(cards);
    }

    /**
     * Shuffles the deck until the last card is of the same level as {@code level}.
     * @param level     the level of the last card after shuffling
     */
    public void shuffle(GameLevel level) {
        do {
            Collections.shuffle(cards);
        } while (cards.getLast().getLevel() != level);
    }

    /**
     * Gets the top card's {@link GameLevel}.
     * @return          the top card's {@link GameLevel}
     */
    public GameLevel getTopLevel() {
        return cards.getLast().getLevel();
    }

    /**
     * Draws the deck's top card (the last one).
     * @return          the drawn card or else null if there aren't any more cards
     */
    public Card draw() {
        if (!cards.isEmpty()) {
            return cards.removeLast();
        }
        return null;
    }
}
