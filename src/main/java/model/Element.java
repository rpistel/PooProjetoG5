package model;

import java.util.Objects;
import java.util.Random;

public enum Element {
    WATER("Água"),
    FIRE("Fogo"),
    GRASS("Erva"),
    ROCK("Pedra"),
    AIR("Ar"),
    THUNDER("Trovão");

    /**
     * Multiplicador de dano quando o atacante tem vantagem.
     */
    public static final double ADVANTAGE_MULTIPLIER = 1.5;
    /**
     * Multiplicador de dano quando o atacante tem desvantagem.
     */
    public static final double DISADVANTAGE_MULTIPLIER = 0.5;

    private static final Element[] ALL = values();

    private final String label;

    Element(String label) {
        this.label = label;
    }

    /**
     * Nome do elemento para apresentar ao jogador
     */
    public String label() {
        return label;
    }

    /**
     * Elemento que este elemento vence.
     */
    public Element beats() {
        return ALL[(ordinal() + 1) % ALL.length];
    }

    /**
     * Elemento que vence este elemento
     */
    public Element beatenBy() {
        return ALL[Math.floorMod(ordinal() - 1, ALL.length)];
    }

    /**
     * Indica se este elemento vence o outro.
     *
     * @param other elemento a comparar (pode ser {@code null})
     * @return {@code true} se {@code other} é o elemento que este vence
     */
    public boolean beats(Element other) {
        return other != null && beats() == other;
    }

    /**
     * Indica se este elemento perde contra o outro
     */
    public boolean isWeakAgainst(Element other) {
        return other != null && other.beats(this);
    }

    /**
     * Fator elemental do dano de uma carta deste elemento contra um alvo.
     *
     * @param other elemento do alvo
     * @return {@value #ADVANTAGE_MULTIPLIER} com vantagem,
     * {@value #DISADVANTAGE_MULTIPLIER} com desvantagem, 1,0 caso contrário
     */
    public double damageMultiplierAgainst(Element other) {
        if (beats(other)) {
            return ADVANTAGE_MULTIPLIER;
        }
        if (other == this || isWeakAgainst(other)) {
            return DISADVANTAGE_MULTIPLIER;
        }
        return 1.0;
    }

    /**
     * Próximo elemento na rotação do boss (Fogo, Erva, Pedra, Ar, Trovão, Água).
     *
     * @return o elemento seguinte no ciclo
     */
    public Element next() {
        return beats();
    }

    @Override
    public String toString() {
        return label;
    }

}