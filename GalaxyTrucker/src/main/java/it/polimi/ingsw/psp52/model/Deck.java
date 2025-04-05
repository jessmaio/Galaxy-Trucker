package it.polimi.ingsw.psp52.model;

import it.polimi.ingsw.psp52.model.cards.Card;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Deck {
    private final List<Card> cards;

    public Deck() {
        cards = new ArrayList<>();
    }

    public List<Card> getCards() {
        return cards;
    }

    public void add(Card card) {
        cards.add(card.copy());
    }

    public void addAll(List<Card> cards) {
        this.cards.addAll(cards.stream().map(Card::copy).toList());
    }

    public void shuffle(GameLevel level) {
        do {
            Collections.shuffle(cards);
        } while (cards.getLast().getGameLevel() != level);
    }

    public Card draw() {
        if (!cards.isEmpty()) {
            return cards.removeLast();
        }
        return null;
    }
}
