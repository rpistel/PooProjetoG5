package service;

import java.util.Random;
import java.util.Objects;

public class DiceService {
    private final Random random;

    public DiceService() {
        this(new Random());
    }

    public DiceService(Random random) {
        this.random = Objects.requireNonNull(random, "Random cannot be null");
    }

    public int roll() {
        return random.nextInt(6) + 1;
    }
}
