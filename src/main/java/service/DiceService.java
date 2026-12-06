package service;


import java.util.Objects;
import java.util.Random;

/**
 Lança o dado de seis faces. O resultado é o número de pontos de ação da ronda.
 */
public class DiceService {
    /** Número de faces do dado. */
    public static final int FACES = 6;

    private final Random random;

    /** Cria um dado com gerador aleatório próprio. */
    public DiceService() {
        this(new Random());
    }

    /** Cria um dado com um gerador dado */
    public DiceService(Random random) {
        this.random = Objects.requireNonNull(random, "O gerador aleatório não pode ser nulo");
    }

    public int roll() {
        return random.nextInt(FACES) + 1;
    }
}
