package model;

public class AttackCard extends Card {
    /**
     * Cria uma carta de ataque.
     *
     * @param element elemento da carta
     * @param value   valor da carta, de 1 a 6
     */
    public AttackCard(Element element, int value) {
        super(element, value);
    }

    @Override
    public int baseDamage() {
        return getValue();
    }
}
