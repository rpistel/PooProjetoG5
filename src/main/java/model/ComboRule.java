package model;

import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

/** Define um combo com nome, condição e multiplicador de dano */
public class ComboRule {
    private final String name;
    private final double multiplier;
    private final Predicate<List<Card>> condition;

    /** Cria um combo, validando o nome e o multiplicador de dano */
    public ComboRule(String name, double multiplier, Predicate<List<Card>> condition) {
        Objects.requireNonNull(name, "O nome do combo não pode ser nulo");
        if (name.isBlank()) {
            throw new IllegalArgumentException("O nome do combo não pode ser vazio");
        }
        if (!Double.isFinite(multiplier) || multiplier < 0) {
            throw new IllegalArgumentException("O multiplicador tem de ser finito e não negativo");
        }
        this.name = name;
        this.multiplier = multiplier;
        this.condition = Objects.requireNonNull(condition, "A condição não pode ser nula");
    }

    public String getName() {
        return name;
    }

    /** Multiplicador de dano do combo */
    public double getMultiplier() {
        return multiplier;
    }

    /** Verifica se as cartas formam este combo */
    public boolean matches(List<Card> cards) {
        return condition.test(cards);
    }
}
