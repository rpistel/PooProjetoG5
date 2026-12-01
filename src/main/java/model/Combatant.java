package model;

public abstract class Combatant {
    private int vida;
    private int vidaMax;

    public Combatant(int vidaMax) {
        this.vidaMax = vidaMax;
        this.vida = vidaMax;
    }

    public void receberDano(int valor) {
        this.vida = Math.max(0, this.vida - valor);
    }

    public boolean estaVivo() {
        return this.vida > 0;
    }

    public int getVida() { return vida; }
    public int getVidaMax() { return vidaMax; }
    public void setVida(int vida) { this.vida = Math.max(0, Math.min(vida, vidaMax)); }


}
