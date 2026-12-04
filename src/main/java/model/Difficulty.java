package model;

public enum Difficulty {
    EASY,
    MEDIUM,
    HARD;

    public int getBossLife() {
        return switch (this) {
            case EASY -> 70;
            case MEDIUM -> 100;
            case HARD -> 140;
        };
    }

    public double getMultiplier() {
        return switch (this) {
            case EASY -> 1.25;
            case MEDIUM -> 1.0;
            case HARD -> 0.8;
        };
    }
}
