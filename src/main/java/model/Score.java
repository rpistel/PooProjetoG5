package model;

public class Score {
    private int totalDamage;

    /** Cria uma pontuação a zero. */
    public Score() {
        // começa com dano total 0
    }

    /** Dano total causado ao boss até agora */
    public int getTotalDamage() {
        return totalDamage;
    }

    /**
     * Soma dano causado ao boss.
     *
     * @param damage dano a somar (não pode ser negativo)
     * @throws IllegalArgumentException se o dano for negativo
     */
    public void addDamage(int damage) {
        if (damage < 0) {
            throw new IllegalArgumentException("O dano não pode ser negativo");
        }
        this.totalDamage = Math.addExact(this.totalDamage, damage);
    }
}
