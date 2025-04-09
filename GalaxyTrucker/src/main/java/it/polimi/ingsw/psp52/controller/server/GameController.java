package it.polimi.ingsw.psp52.controller.server;

import it.polimi.ingsw.psp52.model.*;
import it.polimi.ingsw.psp52.model.cards.Card;
import it.polimi.ingsw.psp52.model.components.Component;
import it.polimi.ingsw.psp52.model.resources.Good;
import it.polimi.ingsw.psp52.model.resources.GoodType;
import it.polimi.ingsw.psp52.util.generators.BoardsGenerator;
import it.polimi.ingsw.psp52.util.generators.CardsGenerator;
import it.polimi.ingsw.psp52.util.generators.ComponentsGenerator;
import it.polimi.ingsw.psp52.util.generators.SpaceshipsGenerator;

import java.util.*;
import java.util.function.BiFunction;

public class GameController {
    private final Random random = new Random();

    // BiFunction<Player, RequestBody, ResponseBody>
    private final Map<String, BiFunction<Player, Object, Object>> handlers = new HashMap<>();

    private final Game game;

    public GameController(GameLevel level, List<Player> players) {
        List<Component> components = ComponentsGenerator.generateComponents();
        Collections.shuffle(components);
        // Randomly rotates components
        for (Component component : components) {
            for (int i = 0; i < random.nextInt(4); i++) {
                component.rotate(Direction.LEFT);
            }
        }

        for (Player player : players) {
            player.setSpaceship(SpaceshipsGenerator.generateSpaceship(level, player));
        }

        // TODO: check how many goods there are
        List<Good> goods = new ArrayList<>(100);
        for (GoodType type : GoodType.values()) {
            for (int i = 0; i < 10; i++) {
                goods.add(new Good(type));
            }
        }


        EnumMap<GameLevel, List<Card>> cardsByLevel = new EnumMap<>(GameLevel.class);
        for (GameLevel gameLevel : GameLevel.values()) {
            cardsByLevel.put(gameLevel, CardsGenerator.generateCards(gameLevel));
            Collections.shuffle(cardsByLevel.get(gameLevel));
        }

        List<Deck> piles = new ArrayList<>();
        // TODO: do first flight cards count as level 1?
        switch (level) {
            case FIRST_FLIGHT -> {
                // One deck with just the cards given back by the generator
                Deck deck = new Deck();
                deck.addAll(cardsByLevel.get(GameLevel.FIRST_FLIGHT));
                piles.add(deck);
            }
            case ONE -> {
                // Four decks with two level 1 cards each
                EnumMap<GameLevel, Integer> sizeByLevel = new EnumMap<>(GameLevel.class);
                sizeByLevel.put(GameLevel.ONE, 2);
                for (int i = 0; i < 4; i++) {
                    Deck deck = new Deck();
                    for (GameLevel gameLevel : sizeByLevel.keySet()) {
                        if (sizeByLevel.get(gameLevel) != null) {
                            deck.addAll(cardsByLevel.get(gameLevel)
                                    .subList(i * sizeByLevel.get(gameLevel), (i + 1) * sizeByLevel.get(gameLevel)));
                        }
                    }
                }
            }
            case TWO -> {
                EnumMap<GameLevel, Integer> sizeByLevel = new EnumMap<>(GameLevel.class);
                sizeByLevel.put(GameLevel.ONE, 1);
                sizeByLevel.put(GameLevel.TWO, 2);
                for (int i = 0; i < 4; i++) {
                    Deck deck = new Deck();
                    for (GameLevel gameLevel : sizeByLevel.keySet()) {
                        if (sizeByLevel.get(gameLevel) != null) {
                            deck.addAll(cardsByLevel.get(gameLevel)
                                    .subList(i * sizeByLevel.get(gameLevel), (i + 1) * sizeByLevel.get(gameLevel)));
                        }
                    }
                }
            }
        }

        Board board = BoardsGenerator.generateBoard(level);

        game = new Game(level, players, components.toArray(new Component[0]), goods, piles, board);

        game.bindController(this);
    }
}
