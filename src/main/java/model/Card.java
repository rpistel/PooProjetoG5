package model;

import java.util.Objects;

public record Card(int id, Element element, int value) {
    public Card {
        if (id < 0) {
            throw new IllegalArgumentException("Card ID cannot be negative");
        }
        Objects.requireNonNull(element, "Card element cannot be null");
        if (value < 1) {
            throw new IllegalArgumentException("Card value must be positive");
        }
    }

    public Card(Element element) {
        this(0, element, 1);
    }

    public Element type() {
        return element;
    }

    public Element getElement() {
        return element;
    }

    public int getId() {
        return id;
    }

    public int getValue() {
        return value;
    }

    @Override
    public String toString() {
        return id == 0 ? element.toString() : String.format("#%d %s (%d)", id, element, value);
    }
}
