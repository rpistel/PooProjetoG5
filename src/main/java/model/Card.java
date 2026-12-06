package model;

import java.util.Objects;

public abstract class Card {
    /** Menor valor possível de uma carta. */
    public static final int MIN_VALUE = 1;
    /** Maior valor possível de uma carta. */
    public static final int MAX_VALUE = 6;

    private final Element element;
    private final int value;

    /**
     Cria uma carta.
     @param element elemento da carta (não pode ser {@code null})
     @param value   valor entre {@value #MIN_VALUE} e {@value #MAX_VALUE}
     @throws IllegalArgumentException se o valor estiver fora do intervalo
     */
    protected Card(Element element, int value) {
        this.element = Objects.requireNonNull(element, "O elemento da carta não pode ser nulo");
        if (value < MIN_VALUE || value > MAX_VALUE) {
            throw new IllegalArgumentException(
                    "O valor da carta tem de estar entre " + MIN_VALUE + " e " + MAX_VALUE);
        }
        this.value = value;
    }

    /**
     Elemento da carta.
     @return o elemento
     */
    public Element getElement() {
        return element;
    }

    public int getValue() {
        return value;
    }

    /**
     * Dano base da carta, antes de fator elemental, dificuldade e combo.
     * Cada tipo de carta decide como o calcula.
     *
     * @return o dano base
     */
    public abstract int baseDamage();

    @Override
    public String toString() {
        return element + " " + value;
    }
}
