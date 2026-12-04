package service;

import exception.InvalidMoveException;
import model.Boss;
import model.Card;
import model.ComboRule;
import model.Difficulty;
import model.Element;

import java.util.List;
import java.util.Objects;

public class CombatService {
    private static final ComboRule SAME_ELEMENT_BONUS = new ComboRule("Same element", 0.25);
    private static final ComboRule SEQUENCE_BONUS = new ComboRule("Elemental sequence", 0.15);
    private static final ComboRule ELEMENT_ADVANTAGE_BONUS = new ComboRule("Elemental advantage", 0.5);

    public void validateAttack(List<Card> cards) throws InvalidMoveException {
        if (cards == null || cards.isEmpty()) {
            throw new InvalidMoveException("Select at least one card");
        }
        if (cards.size() > 3) {
            throw new InvalidMoveException("An attack can contain at most 3 cards");
        }
        if (cards.stream().anyMatch(Objects::isNull)) {
            throw new InvalidMoveException("An attack cannot contain an empty card slot");
        }

        Element first = cards.get(0).getElement();
        boolean sameElement = cards.stream().allMatch(card -> card.getElement() == first);
        if (!sameElement) {
            boolean sequential = true;
            for (int i = 1; i < cards.size(); i++) {
                if (cards.get(i - 1).getElement().next() != cards.get(i).getElement()) {
                    sequential = false;
                    break;
                }
            }
            if (!sequential) {
                throw new InvalidMoveException("Cards must share an element or form an elemental sequence");
            }
        }
    }

    public int calculateDamage(List<Card> cards, Boss boss, Difficulty difficulty) {
        Objects.requireNonNull(cards, "Cards cannot be null");
        Objects.requireNonNull(boss, "Boss cannot be null");
        Objects.requireNonNull(difficulty, "Difficulty cannot be null");
        if (cards.isEmpty()) {
            throw new IllegalArgumentException("At least one card is required to calculate damage");
        }
        try {
            validateAttack(cards);
        } catch (InvalidMoveException exception) {
            throw new IllegalArgumentException(exception.getMessage(), exception);
        }

        int baseDamage = cards.stream().mapToInt(Card::getValue).sum();
        double multiplier = 1.0;

        boolean sameElement = cards.stream().allMatch(card -> card.getElement() == cards.get(0).getElement());
        if (sameElement && cards.size() >= 2) {
            multiplier += SAME_ELEMENT_BONUS.getMultiplier() * (cards.size() - 1);
        } else if (cards.size() >= 2) {
            multiplier += SEQUENCE_BONUS.getMultiplier() * (cards.size() - 1);
        }

        for (Card card : cards) {
            if (card.getElement().winsAgainst(boss.getElement())) {
                multiplier += ELEMENT_ADVANTAGE_BONUS.getMultiplier();
                break;
            }
        }

        multiplier *= difficulty.getMultiplier();
        return Math.max(1, (int) Math.round(baseDamage * multiplier));
    }
}
