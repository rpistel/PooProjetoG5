package model;

import java.util.Random;

public enum Element {
    WATER("Water"),
    FIRE("Fire"),
    GRASS("Grass"),
    ROCK("Rock"),
    AIR("Air"),
    THUNDER("Thunder");

    private static final Element[] ALL = values();

    private final String label;

    Element(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public Element beatenBy() {
        return ALL[(ordinal() + ALL.length - 1) % ALL.length];
    }

    public Element beats() {
        return ALL[(ordinal() + 1) % ALL.length];
    }

    public boolean beats(Element other) {
        return beats() == other;
    }

    public static Element random(Random random) {
        return ALL[random.nextInt(ALL.length)];
    }

    public static Element randomDifferentFrom(Element previous, Random random) {
        if (previous == null) {
            return random(random);
        }
        Element t;
        do {
            t = random(random);
        } while (t == previous);
        return t;
    }

    @Override
    public String toString() {
        return label;
    }
}
