package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Player extends Combatant {
    private final List<Card> hand;

    public Player(int lifeMax) {
        super(lifeMax);
        this.hand = new ArrayList<>();
    }

    public List<Card> getHand() {
        return hand;
    }

    public void addCard(Card card) {
        hand.add(Objects.requireNonNull(card, "Card cannot be null"));
    }

    public boolean removeCard(Card card) {
        return hand.remove(card);
    }
}

