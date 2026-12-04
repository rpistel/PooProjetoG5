package model;

import java.util.Objects;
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
        return ALL[Math.floorMod(ordinal() - 1, ALL.length)];
    }

    public Element beats() {
        return ALL[(ordinal() + 1) % ALL.length];
    }

    public boolean beats(Element other) {
        return other != null && beats() == other;
    }

    public boolean winsAgainst(Element other) {
        return beats(other);
    }

    public boolean isWeakAgainst(Element other) {
        return other != null && other.beats(this);
    }

    public double damageMultiplierAgainst(Element other) {
        if (beats(other)) {
            return 1.5;
        }
        if (isWeakAgainst(other)) {
            return 0.5;
        }
        return 1.0;
    }

    public Element next() {
        return beats();
    }

    public static Element random(Random random) {
        return ALL[Objects.requireNonNull(random, "Random cannot be null").nextInt(ALL.length)];
    }

    public static Element randomDifferentFrom(Element previous, Random random) {
        Objects.requireNonNull(random, "Random cannot be null");
        if (previous == null) {
            return random(random);
        }
        int nextIndex = random.nextInt(ALL.length - 1);
        if (nextIndex >= previous.ordinal()) {
            nextIndex++;
        }
        return ALL[nextIndex];
    }

    @Override
    public String toString() {
        return label;
    }
}
