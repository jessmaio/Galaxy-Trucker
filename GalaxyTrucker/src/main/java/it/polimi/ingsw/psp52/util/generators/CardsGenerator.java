package it.polimi.ingsw.psp52.util.generators;

import it.polimi.ingsw.psp52.model.Direction;
import it.polimi.ingsw.psp52.model.GameLevel;
import it.polimi.ingsw.psp52.model.cards.*;
import it.polimi.ingsw.psp52.model.resources.Good;
import it.polimi.ingsw.psp52.model.resources.GoodType;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;

public final class CardsGenerator {
    private static final EnumMap<GameLevel, List<Card>> cardsByLevel = new EnumMap<>(GameLevel.class);
    static {
        List<Card> firstFlightCards = new ArrayList<>(8);
        /*
        firstFlightCards.add(new SmugglersCard("cards/GT-cards_I_IT_012.jpg",
                GameLevel.FIRST_FLIGHT,
                1,
                4,
                2,
                List.of(new Good(GoodType.YELLOW),
                        new Good(GoodType.GREEN),
                        new Good(GoodType.BLUE)
                )
        ));
        firstFlightCards.add(new StardustCard("cards/GT-cards_I_IT_014.jpg", GameLevel.FIRST_FLIGHT));
        firstFlightCards.add(new OpenSpaceCard("cards/GT-cards_I_IT_015.jpg", GameLevel.FIRST_FLIGHT));
        firstFlightCards.add(new MeteorsCard("cards/GT-cards_I_IT_019.jpg",
                GameLevel.FIRST_FLIGHT,
                List.of(
                        new IncomingFire(IncomingFireType.METEOR_BIG, Direction.UP),
                        new IncomingFire(IncomingFireType.METEOR_SMALL, Direction.LEFT),
                        new IncomingFire(IncomingFireType.METEOR_SMALL, Direction.RIGHT)
                )
        ));

         */
        firstFlightCards.add(new PlanetsCard("cards/GT-cards_I_IT_0113.jpg",
                GameLevel.FIRST_FLIGHT,
                2,
                List.of(
                        new Planet("", List.of(
                                new Good(GoodType.RED),
                                new Good(GoodType.RED)
                        )),
                        new Planet("", List.of(
                                new Good(GoodType.RED),
                                new Good(GoodType.BLUE),
                                new Good(GoodType.BLUE)
                        )),
                        new Planet("", List.of(
                                new Good(GoodType.YELLOW)
                        ))
                )
        ));
        /*
        firstFlightCards.add(new CombatZoneCard("cards/GT-cards_I_IT_0116.jpg",
                GameLevel.FIRST_FLIGHT,
                3,
                2,
                List.of(
                        new IncomingFire(IncomingFireType.CANNON_LIGHT, Direction.DOWN),
                        new IncomingFire(IncomingFireType.CANNON_HEAVY, Direction.DOWN)
                )
        ));
        firstFlightCards.add(new AbandonedShipCard("cards/GT-cards_I_IT_0118.jpg",
                GameLevel.FIRST_FLIGHT,
                1,
                4,
                3
        ));
        firstFlightCards.add(new AbandonedStationCard("cards/GT-cards_I_IT_0119.jpg",
                GameLevel.FIRST_FLIGHT,
                1,
                5,
                List.of(
                        new Good(GoodType.YELLOW),
                        new Good(GoodType.GREEN)
                )
        ));
        */
        cardsByLevel.put(GameLevel.FIRST_FLIGHT, firstFlightCards);

        List<Card> oneCards = new ArrayList<>(12);
        oneCards.add(new SlaversCard("cards/GT-cards_I_IT_01.jpg",
                GameLevel.ONE,
                1,
                6,
                5,
                3
        ));
        oneCards.add(new PiratesCard("cards/GT-cards_I_IT_013.jpg",
                GameLevel.ONE,
                1,
                5,
                4,
                List.of(new IncomingFire(IncomingFireType.CANNON_LIGHT, Direction.UP),
                        new IncomingFire(IncomingFireType.CANNON_HEAVY, Direction.UP),
                        new IncomingFire(IncomingFireType.CANNON_LIGHT, Direction.UP)
                )
        ));
        oneCards.add(new OpenSpaceCard("cards/GT-cards_I_IT_016.jpg", GameLevel.ONE));
        oneCards.add(new OpenSpaceCard("cards/GT-cards_I_IT_017.jpg", GameLevel.ONE));
        oneCards.add(new OpenSpaceCard("cards/GT-cards_I_IT_018.jpg", GameLevel.ONE));
        oneCards.add(new MeteorsCard("cards/GT-cards_I_IT_0110.jpg",
                GameLevel.ONE,
                List.of(
                        new IncomingFire(IncomingFireType.METEOR_SMALL, Direction.UP),
                        new IncomingFire(IncomingFireType.METEOR_SMALL, Direction.UP),
                        new IncomingFire(IncomingFireType.METEOR_SMALL, Direction.LEFT),
                        new IncomingFire(IncomingFireType.METEOR_SMALL, Direction.RIGHT),
                        new IncomingFire(IncomingFireType.METEOR_SMALL, Direction.DOWN)
                )
        ));
        oneCards.add(new MeteorsCard("cards/GT-cards_I_IT_0111.jpg",
                GameLevel.ONE,
                List.of(
                        new IncomingFire(IncomingFireType.METEOR_BIG, Direction.UP),
                        new IncomingFire(IncomingFireType.METEOR_SMALL, Direction.UP),
                        new IncomingFire(IncomingFireType.METEOR_BIG, Direction.UP)
                )
        ));
        oneCards.add(new PlanetsCard("cards/GT-cards_I_IT_0112.jpg",
                GameLevel.ONE,
                3,
                List.of(
                        new Planet("", List.of(
                                new Good(GoodType.RED),
                                new Good(GoodType.GREEN),
                                new Good(GoodType.BLUE),
                                new Good(GoodType.BLUE),
                                new Good(GoodType.BLUE)
                        )),
                        new Planet("", List.of(
                                new Good(GoodType.RED),
                                new Good(GoodType.YELLOW),
                                new Good(GoodType.BLUE)
                        )),
                        new Planet("", List.of(
                                new Good(GoodType.RED),
                                new Good(GoodType.BLUE),
                                new Good(GoodType.BLUE),
                                new Good(GoodType.BLUE)
                        )),
                        new Planet("", List.of(
                                new Good(GoodType.RED),
                                new Good(GoodType.GREEN)
                        ))
                )
        ));
        oneCards.add(new PlanetsCard("cards/GT-cards_I_IT_0114.jpg",
                GameLevel.ONE,
                3,
                List.of(
                        new Planet("", List.of(
                                new Good(GoodType.YELLOW),
                                new Good(GoodType.GREEN),
                                new Good(GoodType.BLUE),
                                new Good(GoodType.BLUE)
                        )),
                        new Planet("", List.of(
                                new Good(GoodType.YELLOW),
                                new Good(GoodType.YELLOW)
                        ))
                )
        ));
        oneCards.add(new PlanetsCard("cards/GT-cards_I_IT_0115.jpg",
                GameLevel.ONE,
                1,
                List.of(
                        new Planet("", List.of(
                                new Good(GoodType.GREEN),
                                new Good(GoodType.GREEN)
                        )),
                        new Planet("", List.of(
                                new Good(GoodType.YELLOW)
                        )),
                        new Planet("", List.of(
                                new Good(GoodType.BLUE),
                                new Good(GoodType.BLUE),
                                new Good(GoodType.BLUE)
                        ))
                )
        ));
        oneCards.add(new AbandonedShipCard("cards/GT-cards_I_IT_0117.jpg",
                GameLevel.ONE,
                1,
                3,
                2
        ));
        oneCards.add(new AbandonedStationCard("cards/GT-cards_I_IT_0120.jpg",
                GameLevel.ONE,
                1,
                6,
                List.of(
                        new Good(GoodType.RED),
                        new Good(GoodType.RED)
                )
        ));
        cardsByLevel.put(GameLevel.ONE, oneCards);

        List<Card> twoCards = new ArrayList<>(20);
        twoCards.add(new SlaversCard("cards/GT-cards_II_IT_01.jpg",
                GameLevel.TWO,
                2,
                7,
                8,
                4
        ));
        twoCards.add(new SmugglersCard("cards/GT-cards_II_IT_012.jpg",
                GameLevel.TWO,
                1,
                8,
                3,
                List.of(
                        new Good(GoodType.RED),
                        new Good(GoodType.YELLOW),
                        new Good(GoodType.YELLOW)
                )
        ));
        twoCards.add(new PiratesCard("cards/GT-cards_II_IT_013.jpg",
                GameLevel.TWO,
                2,
                6,
                7,
                List.of(
                        new IncomingFire(IncomingFireType.CANNON_HEAVY, Direction.UP),
                        new IncomingFire(IncomingFireType.CANNON_LIGHT, Direction.UP),
                        new IncomingFire(IncomingFireType.CANNON_HEAVY, Direction.UP)
                )
        ));
        twoCards.add(new StardustCard("cards/GT-cards_II_IT_014.jpg",
                GameLevel.TWO
        ));
        twoCards.add(new EpidemicCard("cards/GT-cards_II_IT_015.jpg",
                GameLevel.TWO
        ));
        twoCards.add(new OpenSpaceCard("cards/GT-cards_II_IT_016.jpg",
                GameLevel.TWO
        ));
        twoCards.add(new OpenSpaceCard("cards/GT-cards_II_IT_017.jpg",
                GameLevel.TWO
        ));
        twoCards.add(new OpenSpaceCard("cards/GT-cards_II_IT_018.jpg",
                GameLevel.TWO
        ));
        twoCards.add(new MeteorsCard("cards/GT-cards_II_IT_019.jpg",
                GameLevel.TWO,
                List.of(
                        new IncomingFire(IncomingFireType.METEOR_SMALL, Direction.UP),
                        new IncomingFire(IncomingFireType.METEOR_SMALL, Direction.UP),
                        new IncomingFire(IncomingFireType.METEOR_BIG, Direction.LEFT),
                        new IncomingFire(IncomingFireType.METEOR_SMALL, Direction.LEFT),
                        new IncomingFire(IncomingFireType.METEOR_SMALL, Direction.LEFT)
                )
        ));
        twoCards.add(new MeteorsCard("cards/GT-cards_II_IT_0110.jpg",
                GameLevel.TWO,
                List.of(
                        new IncomingFire(IncomingFireType.METEOR_BIG, Direction.UP),
                        new IncomingFire(IncomingFireType.METEOR_BIG, Direction.UP),
                        new IncomingFire(IncomingFireType.METEOR_SMALL, Direction.DOWN),
                        new IncomingFire(IncomingFireType.METEOR_SMALL, Direction.DOWN)
                )
        ));
        twoCards.add(new MeteorsCard("cards/GT-cards_II_IT_0111.jpg",
                GameLevel.TWO,
                List.of(
                        new IncomingFire(IncomingFireType.METEOR_SMALL, Direction.UP),
                        new IncomingFire(IncomingFireType.METEOR_SMALL, Direction.UP),
                        new IncomingFire(IncomingFireType.METEOR_BIG, Direction.RIGHT),
                        new IncomingFire(IncomingFireType.METEOR_SMALL, Direction.RIGHT),
                        new IncomingFire(IncomingFireType.METEOR_SMALL, Direction.RIGHT)
                )
        ));
        twoCards.add(new PlanetsCard("cards/GT-cards_II_IT_0112.jpg",
                GameLevel.TWO,
                4,
                List.of(
                        new Planet("", List.of(
                                new Good(GoodType.RED),
                                new Good(GoodType.RED),
                                new Good(GoodType.RED),
                                new Good(GoodType.YELLOW)
                        )),
                        new Planet("", List.of(
                                new Good(GoodType.RED),
                                new Good(GoodType.RED),
                                new Good(GoodType.GREEN),
                                new Good(GoodType.GREEN)
                        )),
                        new Planet("", List.of(
                                new Good(GoodType.RED),
                                new Good(GoodType.BLUE),
                                new Good(GoodType.BLUE),
                                new Good(GoodType.BLUE),
                                new Good(GoodType.BLUE)
                        ))
                )
        ));
        twoCards.add(new PlanetsCard("cards/GT-cards_II_IT_0113.jpg",
                GameLevel.TWO,
                3,
                List.of(
                        new Planet("", List.of(
                                new Good(GoodType.RED),
                                new Good(GoodType.RED)
                        )),
                        new Planet("", List.of(
                                new Good(GoodType.GREEN),
                                new Good(GoodType.GREEN),
                                new Good(GoodType.GREEN),
                                new Good(GoodType.GREEN)
                        ))
                )
        ));
        twoCards.add(new PlanetsCard("cards/GT-cards_II_IT_0114.jpg",
                GameLevel.TWO,
                2,
                List.of(
                        new Planet("", List.of(
                                new Good(GoodType.RED),
                                new Good(GoodType.YELLOW)
                        )),
                        new Planet("", List.of(
                                new Good(GoodType.YELLOW),
                                new Good(GoodType.GREEN),
                                new Good(GoodType.BLUE)
                        )),
                        new Planet("", List.of(
                                new Good(GoodType.GREEN),
                                new Good(GoodType.GREEN)
                        )),
                        new Planet("", List.of(
                                new Good(GoodType.YELLOW)
                        ))
                )
        ));
        twoCards.add(new PlanetsCard("cards/GT-cards_II_IT_0115.jpg",
                GameLevel.TWO,
                3,
                List.of(
                        new Planet("", List.of(
                                new Good(GoodType.GREEN),
                                new Good(GoodType.GREEN),
                                new Good(GoodType.GREEN),
                                new Good(GoodType.GREEN)
                        )),
                        new Planet("", List.of(
                                new Good(GoodType.YELLOW),
                                new Good(GoodType.YELLOW)
                        )),
                        new Planet("", List.of(
                                new Good(GoodType.BLUE),
                                new Good(GoodType.BLUE),
                                new Good(GoodType.BLUE),
                                new Good(GoodType.BLUE)
                        ))
                )
        ));
        twoCards.add(new CombatZoneCard("cards/GT-cards_II_IT_0116.jpg",
                GameLevel.TWO,
                4,
                3,
                List.of(
                        new IncomingFire(IncomingFireType.CANNON_LIGHT, Direction.UP),
                        new IncomingFire(IncomingFireType.CANNON_LIGHT, Direction.LEFT),
                        new IncomingFire(IncomingFireType.CANNON_LIGHT, Direction.RIGHT),
                        new IncomingFire(IncomingFireType.CANNON_HEAVY, Direction.DOWN)
                )
        ));
        twoCards.add(new AbandonedShipCard("cards/GT-cards_II_IT_0117.jpg",
                GameLevel.TWO,
                1,
                6,
                4
        ));
        twoCards.add(new AbandonedShipCard("cards/GT-cards_II_IT_0118.jpg",
                GameLevel.TWO,
                2,
                8,
                5
        ));
        twoCards.add(new AbandonedStationCard("cards/GT-cards_II_IT_0119.jpg",
                GameLevel.TWO,
                1,
                7,
                List.of(
                        new Good(GoodType.RED),
                        new Good(GoodType.YELLOW)
                )
        ));
        twoCards.add(new AbandonedStationCard("cards/GT-cards_II_IT_0120.jpg",
                GameLevel.TWO,
                2,
                8,
                List.of(
                        new Good(GoodType.YELLOW),
                        new Good(GoodType.YELLOW),
                        new Good(GoodType.GREEN)
                )
        ));
        cardsByLevel.put(GameLevel.TWO, twoCards);
    }

    private CardsGenerator() {

    }

    public synchronized static List<Card> generateCards(GameLevel level) {
        // TODO: return first flight cards if requested level 1? Yes?
        List<Card> cards = new ArrayList<>();
        if (level == GameLevel.ONE) {
            cards.addAll(cardsByLevel.get(GameLevel.FIRST_FLIGHT).stream().map(Card::copy).toList());
        }
        cards.addAll(cardsByLevel.get(level).stream().map(Card::copy).toList());
        return cards;
    }
}
