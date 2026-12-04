package model;

public record Card(Element type) {
    public Card {
        if (type == null) {
            throw new IllegalArgumentException("Card type cannot be null");
        }
    }

    @Override
    public String toString() {
        return type.label();
    }
}