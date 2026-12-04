package model;

import java.util.Objects;

public record Card(Element element, int value) {
    public Card {
        Objects.requireNonNull(element, "Card element cannot be null");
        if (value < 1) {
            throw new IllegalArgumentException("Card value must be positive");
        }
    }

    public Card(Element element) {
        this(element, 1);
    }

    public Element type() {
        return element;
    }

    public Element getElement() {
        return element;
    }

    public int getValue() {
        return value;
    }

    @Override
    public String toString() {
        return String.format("%s (%d)", element, value);
    }
}
