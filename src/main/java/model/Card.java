package model;

import java.util.Objects;

/**
 Uma carta do jogo, com um elemento e um valor de 1 a 6.
 <p>É uma classe abstrata: cada tipo de carta define o seu dano base em
 {@link #baseDamage()}. Neste momento só existe {@link AttackCard}; novos
 tipos (cura, feitiços) acrescentam-se como subclasses sem alterar o resto.</p>
 */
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
     */
    protected Card(Element element, int value) {
        this.element = Objects.requireNonNull(element, "O elemento da carta não pode ser nulo");
        if (value < MIN_VALUE || value > MAX_VALUE) {
            throw new IllegalArgumentException(
                    "O valor da carta tem de estar entre " + MIN_VALUE + " e " + MAX_VALUE);
        }
        this.value = value;
    }


    public Element getElement() {
        return element;
    }

    public int getValue() {
        return value;
    }

    /**
     * Dano base da carta, antes de fator elemental, dificuldade e combo.
     * Cada tipo de carta decide como o calcula
     */
    public abstract int baseDamage();

    @Override
    public String toString() {
        return element + " " + value;
    }
}
