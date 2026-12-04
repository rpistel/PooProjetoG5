package model;

import java.util.Objects;

public class Boss extends Combatant {
    private Element element;
    private final int damage;

    public Boss(int maxLife, Element element, int damage) {
        super(maxLife);
        this.element = Objects.requireNonNull(element, "Boss element cannot be null");
        if (damage <= 0) {
            throw new IllegalArgumentException("Boss damage must be positive");
        }
        this.damage = damage;
    }

    public Element getElement() {
        return element;
    }

    public int getDamage() {
        return damage;
    }

    public void changeElement() {
        element = element.next();
    }
}
