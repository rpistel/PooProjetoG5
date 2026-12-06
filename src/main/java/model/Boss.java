package model;

import java.util.Objects;

public class Boss extends Combatant {
    private Element element;
    private final int damage;

    /**
     Cria um boss.
     @param maxLife vida máxima
     @param element elemento inicial (não pode ser {@code null})
     @param damage  dano que causa em cada contra-ataque (tem de ser positivo)
     @throws IllegalArgumentException se o dano não for positivo
     */
    public Boss(int maxLife, Element element, int damage) {
        super(maxLife);
        this.element = Objects.requireNonNull(element, "O elemento do boss não pode ser nulo");
        if (damage <= 0) {
            throw new IllegalArgumentException("O dano do boss tem de ser positivo");
        }
        this.damage = damage;
    }

    /** Elemento atual do boss*/
    public Element getElement() {
        return element;
    }

    /** Dano do contra-ataque */
    public int getDamage() {
        return damage;
    }

    /** Passa o boss para o elemento seguinte da rotação. */
    public void changeElement() {
        element = element.next();
    }

    @Override
    public String getName() {
        return "Boss";
    }

    @Override
    public String describeStatus() {
        return "Boss (" + element + "): " + getLife() + " / " + getLifeMax() + " de vida";
    }

    @Override
    public String describeHit(int damage) {
        return "O boss sofreu " + damage + " de dano.";
    }
}

