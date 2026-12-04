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
    private static final int MAX_ATTACK_SIZE = 6;
    private static final ComboRule SAME_ELEMENT_BONUS = new ComboRule("Same element", 0.25);
    private static final ComboRule MIXED_ELEMENT_BONUS = new ComboRule("Mixed elements", 0.15);

    public void validateAttack(List<Card> cards) throws InvalidMoveException {
        if (cards == null || cards.isEmpty()) {
            throw new InvalidMoveException("Select at least one card");
        }
        if (cards.size() > MAX_ATTACK_SIZE) {
            throw new InvalidMoveException("An attack cannot contain more than 6 cards");
        }
        if (cards.stream().anyMatch(Objects::isNull)) {
            throw new InvalidMoveException("An attack cannot contain an empty card slot");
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

        double baseDamage = cards.stream()
                .mapToDouble(card -> card.getValue()
                        * card.getElement().damageMultiplierAgainst(boss.getElement()))
                .sum();

        boolean sameElement = cards.stream().allMatch(card -> card.getElement() == cards.get(0).getElement());
        double comboMultiplier = 1.0;
        if (sameElement && cards.size() >= 2) {
            comboMultiplier += SAME_ELEMENT_BONUS.getMultiplier() * (cards.size() - 1);
        } else if (cards.size() >= 2) {
            comboMultiplier += MIXED_ELEMENT_BONUS.getMultiplier() * (cards.size() - 1);
        }

        double damage = baseDamage * comboMultiplier * difficulty.getMultiplier();
        return Math.max(1, (int) Math.round(damage));
    }
}
