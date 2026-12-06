package model;

public enum Difficulty {
    /** Fácil: o boss tem menos vida. */
    EASY("Fácil", 100, 60, 1.0, 16, 1.0),
    /** Normal: o boss tem vida intermédia. */
    NORMAL("Normal", 100, 80, 1.0, 16, 1.0),
    /** Difícil: o boss tem mais vida. */
    HARD("Difícil", 100, 100, 1.0, 16, 1.0);

    private final String label;
    private final int playerLife;
    private final int bossLife;
    private final double multiplier;
    private final int bossDamage;
    private final double scoreFactor;

    Difficulty(String label, int playerLife, int bossLife, double multiplier, int bossDamage,
               double scoreFactor) {
        this.label = label;
        this.playerLife = playerLife;
        this.bossLife = bossLife;
        this.multiplier = multiplier;
        this.bossDamage = bossDamage;
        this.scoreFactor = scoreFactor;
    }

    /**
     * Nome do nível para apresentar ao jogador.
     *
     * @return o nome em português
     */
    public String label() {
        return label;
    }

    /** @return pontos de vida do jogador neste nível */
    public int getPlayerLife() {
        return playerLife;
    }

    /** @return pontos de vida do boss neste nível */
    public int getBossLife() {
        return bossLife;
    }

    /** Multiplicador do dano das cartas (igual em todas as dificuldades). */
    public double getMultiplier() {
        return multiplier;
    }

    /** Dano que o boss causa ao jogador em cada contra-ataque */
    public int getBossDamage() {
        return bossDamage;
    }

    /**
     * Fator que multiplica a pontuação final, para valorizar níveis mais altos.
     *
     * @return o fator de pontuação
     */
    public double getScoreFactor() {
        return scoreFactor;
    }

    @Override
    public String toString() {
        return label;
    }
}
