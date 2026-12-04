package service;

import model.Card;
import model.Element;
import model.GameState;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Objects;

public class DeckService {
    private final Random random;

    public DeckService() {
        this(new Random());
    }

    public DeckService(Random random) {
        this.random = Objects.requireNonNull(random, "Random cannot be null");
    }

    public List<Card> createDeck() {
        List<Card> deck = new ArrayList<>();
        int id = 1;
        for (Element element : Element.values()) {
            for (int value = 1; value <= 6; value++) {
                deck.add(new Card(id++, element, value));
            }
        }
        Collections.shuffle(deck, random);
        return deck;
    }

    public List<Card> draw(int n, GameState state) {
        Objects.requireNonNull(state, "Game state cannot be null");
        if (n < 0) {
            throw new IllegalArgumentException("Number of cards to draw cannot be negative");
        }
        int count = n;
        List<Card> drawn = new ArrayList<>();
        if (state.getDeck().size() < count) {
            recycleDiscard(state);
        }
        while (count > 0 && !state.getDeck().isEmpty()) {
            drawn.add(state.getDeck().remove(state.getDeck().size() - 1));
            count--;
        }
        return drawn;
    }

    public void recycleDiscard(GameState state) {
        Objects.requireNonNull(state, "Game state cannot be null");
        if (state.getDiscard().isEmpty()) {
            return;
        }
        state.getDeck().addAll(state.getDiscard());
        state.getDiscard().clear();
        Collections.shuffle(state.getDeck(), random);
    }
}
