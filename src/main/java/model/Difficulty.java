package model;

public enum Difficulty {
    /** Fácil: boss com 70 de vida e dano das cartas x1,2. */
    EASY("Fácil", 70, 1.2, 16, 1.0),
    /** Normal: boss com 100 de vida e dano das cartas x1,0. */
    NORMAL("Normal", 100, 1.0, 16, 1.5),
    /** Difícil: boss com 140 de vida e dano das cartas x0,9. */
    HARD("Difícil", 140, 0.9, 22, 2.0);

    private final String label;
    private final int bossLife;
    private final double multiplier;
    private final int bossDamage;
    private final double scoreFactor;

    Difficulty(String label, int bossLife, double multiplier, int bossDamage, double scoreFactor) {
        this.label = label;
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

    /** @return pontos de vida do boss neste nível */
    public int getBossLife() {
        return bossLife;
    }

    /** Multiplicador aplicado ao dano de cada carta do jogador */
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
