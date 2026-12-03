package model;

public abstract class Combatant {
    private int life;
    private int lifeMax;

    public Combatant(int vidaMax) {
        this.lifeMax = vidaMax;
        this.life = vidaMax;
    }

    public void takeDamage(int valor) {
        this.life = Math.max(0, this.life - valor);
    }

    public boolean itAlive() {
        return this.life > 0;
    }

    public int getLife() { return life; }
    public int getLifeMax() { return lifeMax; }
    public void setLife(int vida) { this.life = Math.max(0, Math.min(vida, lifeMax)); }


}
