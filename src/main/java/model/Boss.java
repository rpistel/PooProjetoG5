package model;

public class Boss extends Combatant{
    private Element elemento;
    private int dano;

    public Boss(int vidaMax, Element elemento, int dano) {
        super(vidaMax);
        this.elemento = elemento;
        this.dano = dano;

    }
}
