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

    public void shuffle(GameLevel level) {
        do {
            Collections.shuffle(cards);
        } while (cards.getLast().getLevel() != level);
    }

    public GameLevel getTopLevel() {
        return cards.getLast().getLevel();
    }

    public Card draw() {
        if (!cards.isEmpty()) {
            return cards.removeLast();
        }
        return null;
    }
}
