package model;

import java.util.Objects;

public class ComboRule {
    private final String name;
    private final double multiplier;

    public ComboRule(String name, double multiplier) {
        this.name = Objects.requireNonNull(name, "Combo rule name cannot be null");
        if (name.isBlank()) {
            throw new IllegalArgumentException("Combo rule name cannot be blank");
        }
        if (!Double.isFinite(multiplier) || multiplier < 0) {
            throw new IllegalArgumentException("Combo multiplier must be finite and non-negative");
        }
        this.multiplier = multiplier;
    }

    public String getName() {
        return name;
    }

    public double getMultiplier() {
        return multiplier;
    }
}
