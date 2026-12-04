package model;

public abstract class Combatant {
    private int life;
    private final int lifeMax;

    public Combatant(int maxLife) {
        if (maxLife <= 0) {
            throw new IllegalArgumentException("Maximum life must be positive");
        }
        this.lifeMax = maxLife;
        this.life = maxLife;
    }

    public void takeDamage(int damage) {
        if (damage < 0) {
            throw new IllegalArgumentException("Damage cannot be negative");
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

    public void setLife(int life) {
        this.life = Math.max(0, Math.min(life, lifeMax));
    }
}
