package model;

public abstract class Combatant {
    private int life;
    private final int lifeMax;

    /** Cria um combatente com a vida cheia */
    protected Combatant(int maxLife) {
        if (maxLife <= 0) {
            throw new IllegalArgumentException("A vida máxima tem de ser positiva");
        }
        this.lifeMax = maxLife;
        this.life = maxLife;
    }

    public void takeDamage(int damage) {
        if (damage < 0) {
            throw new IllegalArgumentException("O dano não pode ser negativo");
        }
        this.life = Math.max(0, this.life - damage);
    }

    public boolean isAlive() {
        return life > 0;
    }

    public int getLife() {
        return life;
    }

    public int getLifeMax() {
        return lifeMax;
    }

    public abstract String getName();

    /** Resumo do estado atual do combatente, em texto, para a interface */
    public abstract String describeStatus();

    /** Frase para o registo de combate quando o combatente sofre dano */
    public abstract String describeHit(int damage);
}
