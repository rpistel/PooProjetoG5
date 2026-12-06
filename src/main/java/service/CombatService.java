package service;


import exception.InvalidMoveException;
import model.Boss;
import model.Card;
import model.ComboRule;
import model.Difficulty;
import model.Element;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import java.util.*;

public class CombatService {
    /** Número máximo de cartas num ataque */
    public static final int MAX_ATTACK_SIZE = 6;

    /** Quatro ou mais cartas com o mesmo valor: x2. */
    public static final ComboRule QUAD = new ComboRule("Quadra", 2.0,
            cards -> highestValueCount(cards) >= 4);
    /** Três ou mais cartas com o mesmo valor: x1,5. */
    public static final ComboRule TRIO = new ComboRule("Trio", 1.5,
            cards -> highestValueCount(cards) >= 3);
    /** Duas ou mais cartas com o mesmo valor: x1,2. */
    public static final ComboRule PAIR = new ComboRule("Par", 1.2,
            cards -> highestValueCount(cards) >= 2);
    /** Duas ou mais cartas, todas do mesmo elemento: x1,3. */
    public static final ComboRule SAME_ELEMENT = new ComboRule("Mesmo elemento", 1.3,
            cards -> cards.size() >= 2
                    && cards.stream().allMatch(c -> c.getElement() == cards.get(0).getElement()));

    private static final List<ComboRule> COMBO_RULES = List.of(QUAD, TRIO, SAME_ELEMENT, PAIR);

    public CombatService() {
        // sem estado para inicializar
    }

    /**
     * Verifica se um conjunto de cartas pode ser jogado como ataque.
     *
     * @param cards cartas escolhidas
     * @throws InvalidMoveException se estiver vazio, tiver mais de 6 cartas ou uma carta nula
     */
    public void validateAttack(List<Card> cards) throws InvalidMoveException {
        if (cards == null || cards.isEmpty()) {
            throw new InvalidMoveException("Seleciona pelo menos uma carta.");
        }
        if (cards.size() > MAX_ATTACK_SIZE) {
            throw new InvalidMoveException(
                    "Um ataque não pode ter mais de " + MAX_ATTACK_SIZE + " cartas.");
        }
        if (cards.stream().anyMatch(Objects::isNull)) {
            throw new InvalidMoveException("Um ataque não pode ter uma carta vazia.");
        }
    }

    /**
     * Descobre o combo que as cartas formam. Se vários se aplicam, devolve o de
     * maior multiplicador.
     *
     * @param cards cartas jogadas
     * @return o combo aplicável, ou vazio se não formam nenhum
     */
    public Optional<ComboRule> findCombo(List<Card> cards) {
        Objects.requireNonNull(cards, "As cartas não podem ser nulas");
        if (cards.size() < 2 || !hasSingleElement(cards)) {
            return Optional.empty();
        }
        ComboRule best = null;
        for (ComboRule rule : COMBO_RULES) {
            if (rule.matches(cards)
                    && (best == null || rule.getMultiplier() > best.getMultiplier())) {
                best = rule;
            }
        }
        return Optional.ofNullable(best);
    }

    /**
     * Finds the combo that will actually affect damage for this attack.
     * Cards of losing elements are ignored, just as they are for damage.
     */
    public Optional<ComboRule> findComboForAttack(List<Card> cards, Boss boss) {
        Objects.requireNonNull(cards, "As cartas não podem ser nulas");
        Objects.requireNonNull(boss, "O boss não pode ser nulo");
        if (cards.isEmpty()) {
            return Optional.empty();
        }
        return findCombo(strongestElementCards(cards, boss));
    }

    /**
     * Calcula o dano total de um ataque ao boss.
     *
     * @param cards      cartas jogadas (1 a 6)
     * @param boss       o boss atacado (o seu elemento atual define as vantagens)
     * @param difficulty nível de dificuldade (não altera o dano das cartas)
     * @return o dano, arredondado e nunca inferior a 1
     * @throws IllegalArgumentException se as cartas não formarem um ataque válido
     */
    public int calculateDamage(List<Card> cards, Boss boss, Difficulty difficulty) {
        Objects.requireNonNull(cards, "As cartas não podem ser nulas");
        Objects.requireNonNull(boss, "O boss não pode ser nulo");
        Objects.requireNonNull(difficulty, "A dificuldade não pode ser nula");
        try {
            validateAttack(cards);
        } catch (InvalidMoveException exception) {
            throw new IllegalArgumentException(exception.getMessage(), exception);
        }

        List<Card> attackCards = strongestElementCards(cards, boss);
        double base = attackCards.stream()
                .mapToDouble(Card::baseDamage)
                .sum() * attackCards.get(0).getElement()
                .damageMultiplierAgainst(boss.getElement()) * difficulty.getMultiplier();
        double comboMultiplier = findCombo(attackCards)
                .map(ComboRule::getMultiplier).orElse(1.0);
        return Math.max(1, (int) Math.round(base * comboMultiplier));
    }

    private List<Card> strongestElementCards(List<Card> cards, Boss boss) {
        double bestElementMultiplier = -1;
        double bestDamage = -1;
        List<Card> bestCards = List.of();
        for (Element element : Element.values()) {
            List<Card> matchingCards = cards.stream()
                    .filter(card -> card.getElement() == element)
                    .toList();
            if (matchingCards.isEmpty()) {
                continue;
            }

            double elementMultiplier = element.damageMultiplierAgainst(boss.getElement());
            double base = matchingCards.stream()
                    .mapToDouble(Card::baseDamage)
                    .sum() * elementMultiplier;
            double comboMultiplier = findCombo(matchingCards)
                    .map(ComboRule::getMultiplier).orElse(1.0);
            double damage = base * comboMultiplier;
            if (elementMultiplier > bestElementMultiplier
                    || (elementMultiplier == bestElementMultiplier && damage > bestDamage)) {
                bestElementMultiplier = elementMultiplier;
                bestDamage = damage;
                bestCards = matchingCards;
            }
        }
        return bestCards;
    }

    private static boolean hasSingleElement(List<Card> cards) {
        return cards.stream().allMatch(card -> card.getElement() == cards.get(0).getElement());
    }

    private static int highestValueCount(List<Card> cards) {
        Map<Integer, Integer> counts = new HashMap<>();
        int highest = 0;
        for (Card card : cards) {
            highest = Math.max(highest, counts.merge(card.getValue(), 1, Integer::sum));
        }
        return highest;
    }
}
