package it.polimi.ingsw.psp52.model;

import it.polimi.ingsw.psp52.model.cards.*;
import it.polimi.ingsw.psp52.model.resources.Good;
import it.polimi.ingsw.psp52.model.resources.GoodType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DeckTest {
    private Deck deck;
    private Card card1, card2, card3, card4, card5;

    @BeforeEach
    void setUp() {
        deck = new Deck();
        card1 = new PlanetsCard("", GameLevel.FIRST_FLIGHT, 2, List.of(
                new Planet(0, "", List.of(
                        new Good(GoodType.RED),
                        new Good(GoodType.RED)
                )),
                new Planet(1, "", List.of(
                        new Good(GoodType.RED),
                        new Good(GoodType.BLUE),
                        new Good(GoodType.BLUE)
                )),
                new Planet(2, "", List.of(
                        new Good(GoodType.YELLOW)
                ))
        ));
        card2 = new AbandonedShipCard("", GameLevel.FIRST_FLIGHT, 2, 4, 3);
        card3 = new OpenSpaceCard("", GameLevel.ONE);
        card4 = new MeteorsCard("", GameLevel.TWO, List.of(
                new IncomingFire(IncomingFireType.METEOR_BIG, Direction.UP),
                new IncomingFire(IncomingFireType.METEOR_SMALL, Direction.UP),
                new IncomingFire(IncomingFireType.METEOR_BIG, Direction.UP)
        ));
        card5 = new CombatZoneCard("", GameLevel.TWO, 2, 3, List.of(
                new IncomingFire(IncomingFireType.CANNON_LIGHT, Direction.UP),
                new IncomingFire(IncomingFireType.CANNON_LIGHT, Direction.LEFT),
                new IncomingFire(IncomingFireType.CANNON_LIGHT, Direction.RIGHT),
                new IncomingFire(IncomingFireType.CANNON_HEAVY, Direction.DOWN)
        ));
    }

    @Test
    void testDeckInitialization() {
        assertTrue(deck.getCards().isEmpty());
    }

    @Test
    void testAddCard() {
        deck.add(card1);
        assertAll(
                () -> assertEquals(1, deck.getCards().size()),
                () -> assertNotSame(card1, deck.getCards().getLast()),
                () -> assertEquals(card1.getName(), deck.getCards().getLast().getName())
        );
    }

    @Test
    void testAddAllCards() {
        List<Card> cards = List.of(card1, card2, card3, card4, card5);
        deck.addAll(cards);
        assertEquals(5, deck.getCards().size());
    }

    @Test
    void testShuffle() {
        List<Card> cards = List.of(card1, card2, card3, card4, card5);
        deck.addAll(cards);

        deck.shuffle(GameLevel.TWO);

        assertEquals(GameLevel.TWO, deck.getCards().getLast().getGameLevel());
    }

    @Test
    void testDrawCard() {
        List<Card> cards = List.of(card1, card2, card3);
        deck.addAll(cards);
        Card card = deck.getCards().getLast();
        Card drawn = deck.draw();

        assertSame(card, drawn);
    }

    @Test
    void testEmptyDeck() {
        List<Card> cards = List.of(card1, card2, card3);
        deck.addAll(cards);
        deck.draw();
        deck.draw();
        deck.draw();
        assertTrue(deck.getCards().isEmpty());
    }

    @Test
    void testDrawFromEmptyDeck() {
        assertNull(deck.draw());
    }
}